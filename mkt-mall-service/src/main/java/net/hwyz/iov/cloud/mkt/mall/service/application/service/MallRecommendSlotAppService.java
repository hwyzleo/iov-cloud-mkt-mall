package net.hwyz.iov.cloud.mkt.mall.service.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.hwyz.iov.cloud.mkt.mall.service.application.assembler.MallViewAssembler;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallContentStatusCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallRecommendSlotCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallPageView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallRecommendSlotView;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ContentStatus;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
import net.hwyz.iov.cloud.mkt.mall.service.common.util.MallGuard;
import net.hwyz.iov.cloud.mkt.mall.service.common.util.MallIdGenerator;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallPage;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProduct;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProductImage;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallRecommendSlot;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallProductRepository;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallRecommendSlotRepository;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.config.MallProperties;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 商城推荐位应用服务。
 * <p>
 * MKT-MALL-DSN-CR-002 §1.2 / §2：同一商品一个推荐位；商品在售才可推荐；
 * 手机端仅返回「启用且商品在售」，按推荐位 sort_no 分页。
 *
 * @author hwyz_leo
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallRecommendSlotAppService {

    private final MallRecommendSlotRepository recommendSlotRepository;
    private final MallProductRepository productRepository;
    private final MallProperties properties;
    private final Clock mallClock;

    /**
     * 管理端推荐位分页
     *
     * @param status 启停状态（可选）
     * @param page   页码（从 0 开始）
     * @param size   页大小
     * @return 推荐位分页
     */
    public MallPageView<MallRecommendSlotView> adminSearch(String status, Integer page, Integer size) {
        int[] normalized = MallGuard.requirePage(page, size,
                properties.getPageSizeDefault(), properties.getPageSizeMax());
        MallPage<MallRecommendSlot> result = recommendSlotRepository.search(parseOptionalStatus(status),
                normalized[0], normalized[1]);
        return MallPageView.of(result.getItems(), result.getTotal(), result.getPage(), result.getSize(),
                this::attachProduct);
    }

    /**
     * 手机端推荐商品分页（仅启用且商品在售）
     *
     * @param page 页码（从 0 开始）
     * @param size 页大小
     * @return 推荐位分页
     */
    public MallPageView<MallRecommendSlotView> mobileList(Integer page, Integer size) {
        int[] normalized = MallGuard.requirePage(page, size,
                properties.getPageSizeDefault(), properties.getPageSizeMax());
        MallPage<MallRecommendSlot> result = recommendSlotRepository.searchEnabledOnSale(
                normalized[0], normalized[1]);
        Map<String, MallProduct> products = loadProducts(result.getItems());
        return MallPageView.of(result.getItems(), result.getTotal(), result.getPage(), result.getSize(),
                slot -> toView(slot, products.get(slot.getProductId())));
    }

    /**
     * 新增推荐位
     *
     * @param cmd 命令
     * @return 推荐位视图
     */
    @Transactional(rollbackFor = Exception.class)
    public MallRecommendSlotView create(MallRecommendSlotCmd cmd) {
        String operator = MallGuard.requireOperator(cmd.getOperator());
        MallProduct product = requireOnSaleProduct(cmd.getProductId());
        if (recommendSlotRepository.findByProductId(product.getProductId()).isPresent()) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                    "商品已在推荐位中: " + product.getProductId());
        }
        int sortNo = MallGuard.nonNegative(cmd.getSortNo(), "排序", 0);
        ContentStatus status = cmd.getStatus() == null ? ContentStatus.ENABLED : parseStatus(cmd.getStatus());
        Instant now = Instant.now(mallClock);
        MallRecommendSlot slot = MallRecommendSlot.builder()
                .slotId(MallIdGenerator.recommendSlotId())
                .productId(product.getProductId())
                .sortNo(sortNo)
                .status(status)
                .createBy(operator)
                .createTime(now)
                .modifyBy(operator)
                .modifyTime(now)
                .build();
        recommendSlotRepository.insert(slot);
        log.info("商城推荐位创建成功: slotId={}, productId={}, operator={}",
                slot.getSlotId(), product.getProductId(), operator);
        return toViewWithProduct(slot);
    }

    /**
     * 修改推荐位
     *
     * @param slotId 推荐位标识
     * @param cmd    命令
     * @return 推荐位视图
     */
    @Transactional(rollbackFor = Exception.class)
    public MallRecommendSlotView update(String slotId, MallRecommendSlotCmd cmd) {
        String operator = MallGuard.requireOperator(cmd.getOperator());
        String id = MallGuard.requireText(slotId, "推荐位标识", 64);
        MallRecommendSlot existing = requireSlot(id);
        MallProduct product = requireOnSaleProduct(cmd.getProductId());
        recommendSlotRepository.findByProductId(product.getProductId())
                .filter(other -> !other.getSlotId().equals(id))
                .ifPresent(other -> {
                    throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                            "商品已在其他推荐位中: " + product.getProductId());
                });
        Instant now = Instant.now(mallClock);
        MallRecommendSlot updated = existing.toBuilder()
                .productId(product.getProductId())
                .sortNo(MallGuard.nonNegative(cmd.getSortNo(), "排序", existing.getSortNo()))
                .status(cmd.getStatus() == null ? existing.getStatus() : parseStatus(cmd.getStatus()))
                .modifyBy(operator)
                .modifyTime(now)
                .build();
        if (recommendSlotRepository.update(updated) == 0) {
            throw new MallException(MallErrorCode.MALL_CONTENT_NOT_FOUND, "推荐位不存在: " + id);
        }
        log.info("商城推荐位修改成功: slotId={}, productId={}, operator={}",
                id, product.getProductId(), operator);
        return toView(updated, product);
    }

    /**
     * 推荐位启停
     *
     * @param slotId 推荐位标识
     * @param cmd    命令
     * @return 推荐位视图
     */
    @Transactional(rollbackFor = Exception.class)
    public MallRecommendSlotView changeStatus(String slotId, MallContentStatusCmd cmd) {
        String operator = MallGuard.requireOperator(cmd.getOperator());
        String id = MallGuard.requireText(slotId, "推荐位标识", 64);
        ContentStatus status = parseRequiredStatus(cmd.getStatus());
        MallRecommendSlot existing = requireSlot(id);
        Instant now = Instant.now(mallClock);
        MallRecommendSlot updated = existing.toBuilder()
                .status(status)
                .modifyBy(operator)
                .modifyTime(now)
                .build();
        if (recommendSlotRepository.update(updated) == 0) {
            throw new MallException(MallErrorCode.MALL_CONTENT_NOT_FOUND, "推荐位不存在: " + id);
        }
        log.info("商城推荐位状态修改成功: slotId={}, status={}, operator={}", id, status, operator);
        return toViewWithProduct(updated);
    }

    private MallRecommendSlot requireSlot(String slotId) {
        return recommendSlotRepository.findById(slotId)
                .orElseThrow(() -> new MallException(MallErrorCode.MALL_CONTENT_NOT_FOUND,
                        "推荐位不存在: " + slotId));
    }

    private MallProduct requireOnSaleProduct(String productId) {
        String id = MallGuard.requireText(productId, "商品标识", 64);
        MallProduct product = productRepository.findById(id)
                .orElseThrow(() -> new MallException(MallErrorCode.MALL_CONTENT_NOT_FOUND,
                        "商品不存在: " + id));
        if (!product.onSale()) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                    "商品未上架，无法加入推荐位: " + id);
        }
        return product;
    }

    private MallRecommendSlotView attachProduct(MallRecommendSlot slot) {
        return toViewWithProduct(slot);
    }

    private MallRecommendSlotView toViewWithProduct(MallRecommendSlot slot) {
        Map<String, MallProduct> products = loadProducts(List.of(slot));
        return toView(slot, products.get(slot.getProductId()));
    }

    private MallRecommendSlotView toView(MallRecommendSlot slot, MallProduct product) {
        return MallViewAssembler.toRecommendSlotView(slot, product);
    }

    private Map<String, MallProduct> loadProducts(List<MallRecommendSlot> slots) {
        Map<String, MallProduct> products = new LinkedHashMap<>();
        if (slots.isEmpty()) {
            return products;
        }
        List<String> productIds = slots.stream().map(MallRecommendSlot::getProductId)
                .distinct().collect(Collectors.toList());
        for (MallProduct product : productRepository.findByIds(productIds)) {
            products.put(product.getProductId(), product);
        }
        Map<String, List<MallProductImage>> images = productRepository.findImagesByProductIds(productIds);
        products.values().forEach(product -> product.setImages(
                images.getOrDefault(product.getProductId(), List.of())));
        return products;
    }

    private ContentStatus parseRequiredStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, "推荐位状态不能为空");
        }
        return parseStatus(status);
    }

    private ContentStatus parseOptionalStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            return null;
        }
        return parseStatus(status);
    }

    private ContentStatus parseStatus(String status) {
        try {
            return ContentStatus.valueOf(status.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                    "推荐位状态仅允许 ENABLED / DISABLED");
        }
    }
}
