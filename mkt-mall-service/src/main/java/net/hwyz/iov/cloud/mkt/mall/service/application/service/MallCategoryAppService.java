package net.hwyz.iov.cloud.mkt.mall.service.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.hwyz.iov.cloud.mkt.mall.service.application.assembler.MallViewAssembler;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallCategoryCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallContentStatusCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallProductCategoryCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallCategoryView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallProductCategoryView;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ContentStatus;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
import net.hwyz.iov.cloud.mkt.mall.service.common.util.MallGuard;
import net.hwyz.iov.cloud.mkt.mall.service.common.util.MallIdGenerator;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallCategory;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProduct;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallCategoryRepository;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallProductCategoryRepository;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 商城类目应用服务（两级类目树与商品类目归属）。
 * <p>
 * MKT-MALL-DSN-CR-002 §1.1 / §2 / §5：停用类目及其子类目不向手机端返回；
 * 商品归属唯一末级类目，停用类目不可归属。
 *
 * @author hwyz_leo
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallCategoryAppService {

    private static final Pattern CATEGORY_CODE = Pattern.compile("^[A-Za-z0-9][A-Za-z0-9_-]{0,31}$");

    private final MallCategoryRepository categoryRepository;
    private final MallProductCategoryRepository productCategoryRepository;
    private final MallProductRepository productRepository;
    private final Clock mallClock;

    /**
     * 管理端类目树（含停用，一级在前）
     *
     * @return 类目树
     */
    public List<MallCategoryView> adminTree() {
        return buildTree(categoryRepository.findAll());
    }

    /**
     * 手机端已启用类目树（停用类目及其子类目不返回）
     *
     * @return 类目树
     */
    public List<MallCategoryView> mobileTree() {
        return buildTree(categoryRepository.findEnabled());
    }

    /**
     * 手机端类目编码解析（用于商品列表过滤，返回自身与已启用子类目）
     *
     * @param categoryCode 类目编码
     * @return 类目标识集合；编码为空返回 null 表示不过滤
     */
    public List<String> resolveMobileCategoryIds(String categoryCode) {
        String code = MallGuard.optionalText(categoryCode, "类目编码", 32);
        if (code == null) {
            return null;
        }
        MallCategory category = categoryRepository.findByCode(code)
                .filter(MallCategory::enabled)
                .orElseThrow(() -> new MallException(MallErrorCode.MALL_CATEGORY_NOT_FOUND,
                        "类目不存在或已停用: " + code));
        List<String> ids = new ArrayList<>();
        ids.add(category.getCategoryId());
        if (category.levelOne()) {
            categoryRepository.findByParentIds(List.of(category.getCategoryId())).stream()
                    .filter(MallCategory::enabled)
                    .map(MallCategory::getCategoryId)
                    .forEach(ids::add);
        }
        return ids;
    }

    /**
     * 新增类目（编码稳定；最多两级）
     *
     * @param cmd 命令
     * @return 类目视图
     */
    @Transactional(rollbackFor = Exception.class)
    public MallCategoryView create(MallCategoryCmd cmd) {
        String operator = MallGuard.requireOperator(cmd.getOperator());
        String code = MallGuard.requireText(cmd.getCategoryCode(), "类目编码", 32);
        if (!CATEGORY_CODE.matcher(code).matches()) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                    "类目编码仅允许字母开头，字母、数字、下划线与中划线");
        }
        if (categoryRepository.findByCode(code).isPresent()) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, "类目编码已存在: " + code);
        }
        String parentId = normalizeParentId(cmd.getParentId());
        int level = MallCategory.LEVEL_ONE;
        if (!MallCategory.ROOT_PARENT_ID.equals(parentId)) {
            MallCategory parent = categoryRepository.findById(parentId)
                    .orElseThrow(() -> new MallException(MallErrorCode.MALL_CATEGORY_NOT_FOUND,
                            "父类目不存在: " + parentId));
            if (!parent.levelOne()) {
                throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, "类目最多两级，不能在二级类目下新增");
            }
            level = MallCategory.LEVEL_TWO;
        }
        String name = MallGuard.requireText(cmd.getName(), "类目名称", 64);
        int sortNo = MallGuard.nonNegative(cmd.getSortNo(), "排序", 0);
        ContentStatus status = cmd.getStatus() == null ? ContentStatus.ENABLED : parseStatus(cmd.getStatus());
        Instant now = Instant.now(mallClock);
        MallCategory category = MallCategory.builder()
                .categoryId(MallIdGenerator.categoryId())
                .categoryCode(code)
                .name(name)
                .parentId(parentId)
                .level(level)
                .sortNo(sortNo)
                .status(status)
                .createBy(operator)
                .createTime(now)
                .modifyBy(operator)
                .modifyTime(now)
                .build();
        categoryRepository.insert(category);
        log.info("商城类目创建成功: categoryCode={}, level={}, operator={}", code, level, operator);
        return MallViewAssembler.toCategoryView(category, List.of());
    }

    /**
     * 修改类目（编码与父级不可变）
     *
     * @param categoryId 类目标识
     * @param cmd        命令
     * @return 类目视图
     */
    @Transactional(rollbackFor = Exception.class)
    public MallCategoryView update(String categoryId, MallCategoryCmd cmd) {
        String operator = MallGuard.requireOperator(cmd.getOperator());
        String id = MallGuard.requireText(categoryId, "类目标识", 64);
        MallCategory existing = requireCategory(id);
        String name = MallGuard.requireText(cmd.getName(), "类目名称", 64);
        int sortNo = MallGuard.nonNegative(cmd.getSortNo(), "排序", existing.getSortNo());
        ContentStatus status = cmd.getStatus() == null ? existing.getStatus() : parseStatus(cmd.getStatus());
        Instant now = Instant.now(mallClock);
        MallCategory updated = existing.updated(name, sortNo, status, operator, now);
        if (categoryRepository.update(updated) == 0) {
            throw new MallException(MallErrorCode.MALL_CATEGORY_NOT_FOUND, "类目不存在: " + id);
        }
        log.info("商城类目修改成功: categoryId={}, operator={}", id, operator);
        return MallViewAssembler.toCategoryView(updated, List.of());
    }

    /**
     * 类目启停
     *
     * @param categoryId 类目标识
     * @param cmd        命令
     * @return 类目视图
     */
    @Transactional(rollbackFor = Exception.class)
    public MallCategoryView changeStatus(String categoryId, MallContentStatusCmd cmd) {
        String operator = MallGuard.requireOperator(cmd.getOperator());
        String id = MallGuard.requireText(categoryId, "类目标识", 64);
        ContentStatus status = parseRequiredStatus(cmd.getStatus());
        MallCategory existing = requireCategory(id);
        Instant now = Instant.now(mallClock);
        MallCategory updated = existing.updated(existing.getName(), existing.getSortNo(), status, operator, now);
        if (categoryRepository.update(updated) == 0) {
            throw new MallException(MallErrorCode.MALL_CATEGORY_NOT_FOUND, "类目不存在: " + id);
        }
        log.info("商城类目状态修改成功: categoryId={}, status={}, operator={}", id, status, operator);
        return MallViewAssembler.toCategoryView(updated, List.of());
    }

    /**
     * 商品类目归属（编辑回显）
     *
     * @param productId 商品标识
     * @return 类目归属；未归属时 categoryId 为 null
     */
    public MallProductCategoryView productCategory(String productId) {
        String id = MallGuard.requireText(productId, "商品标识", 64);
        requireProduct(id);
        return productCategoryRepository.findByProductId(id)
                .flatMap(link -> categoryRepository.findById(link.getCategoryId()))
                .map(category -> MallViewAssembler.toProductCategoryView(id, category, parentOf(category)))
                .orElseGet(() -> MallProductCategoryView.builder().productId(id).build());
    }

    /**
     * 设置商品类目归属（唯一末级类目，停用类目不可归属）
     *
     * @param productId 商品标识
     * @param cmd       命令
     * @return 类目归属
     */
    @Transactional(rollbackFor = Exception.class)
    public MallProductCategoryView assignProductCategory(String productId, MallProductCategoryCmd cmd) {
        String operator = MallGuard.requireOperator(cmd.getOperator());
        String id = MallGuard.requireText(productId, "商品标识", 64);
        requireProduct(id);
        String categoryId = MallGuard.requireText(cmd.getCategoryId(), "类目标识", 64);
        MallCategory category = categoryRepository.findById(categoryId)
                .filter(MallCategory::enabled)
                .orElseThrow(() -> new MallException(MallErrorCode.MALL_CATEGORY_NOT_FOUND,
                        "类目不存在或已停用: " + categoryId));
        if (category.levelOne() && categoryRepository.countChildren(categoryId) > 0) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                    "商品只能归属末级类目，请选择二级类目");
        }
        Instant now = Instant.now(mallClock);
        productCategoryRepository.replace(id, categoryId, operator, now);
        log.info("商品类目归属修改成功: productId={}, categoryId={}, operator={}", id, categoryId, operator);
        return MallViewAssembler.toProductCategoryView(id, category, parentOf(category));
    }

    private MallCategory parentOf(MallCategory category) {
        if (category.levelOne()) {
            return null;
        }
        return categoryRepository.findById(category.getParentId()).orElse(null);
    }

    private MallCategory requireCategory(String categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new MallException(MallErrorCode.MALL_CATEGORY_NOT_FOUND,
                        "类目不存在: " + categoryId));
    }

    private MallProduct requireProduct(String productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new MallException(MallErrorCode.MALL_CONTENT_NOT_FOUND,
                        "商品不存在: " + productId));
    }

    private List<MallCategoryView> buildTree(List<MallCategory> categories) {
        Map<String, List<MallCategory>> childrenByParent = new LinkedHashMap<>();
        List<MallCategory> roots = new ArrayList<>();
        for (MallCategory category : categories) {
            if (MallCategory.ROOT_PARENT_ID.equals(category.getParentId()) || category.getParentId() == null) {
                roots.add(category);
            } else {
                childrenByParent.computeIfAbsent(category.getParentId(), key -> new ArrayList<>())
                        .add(category);
            }
        }
        return roots.stream()
                .sorted(this::compareCategory)
                .map(root -> MallViewAssembler.toCategoryView(root,
                        Optional.ofNullable(childrenByParent.get(root.getCategoryId()))
                                .orElse(List.of()).stream()
                                .sorted(this::compareCategory)
                                .map(child -> MallViewAssembler.toCategoryView(child, List.of()))
                                .collect(Collectors.toList())))
                .collect(Collectors.toList());
    }

    private int compareCategory(MallCategory left, MallCategory right) {
        int bySort = Integer.compare(sortOf(left), sortOf(right));
        return bySort != 0 ? bySort : String.valueOf(left.getCategoryCode())
                .compareTo(String.valueOf(right.getCategoryCode()));
    }

    private int sortOf(MallCategory category) {
        return category.getSortNo() == null ? 0 : category.getSortNo();
    }

    private String normalizeParentId(String parentId) {
        String trimmed = MallGuard.optionalText(parentId, "父类目标识", 64);
        return trimmed == null ? MallCategory.ROOT_PARENT_ID : trimmed;
    }

    private ContentStatus parseRequiredStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, "类目状态不能为空");
        }
        return parseStatus(status);
    }

    private ContentStatus parseStatus(String status) {
        try {
            return ContentStatus.valueOf(status.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                    "类目状态仅允许 ENABLED / DISABLED");
        }
    }
}
