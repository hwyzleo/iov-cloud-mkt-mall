package net.hwyz.iov.cloud.mkt.mall.service.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.hwyz.iov.cloud.mkt.mall.service.application.assembler.MallViewAssembler;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallImageCommand;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallProductCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallPageView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallProductSummaryView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallProductView;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.MallProductSort;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ProductStatus;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
import net.hwyz.iov.cloud.mkt.mall.service.common.util.MallGuard;
import net.hwyz.iov.cloud.mkt.mall.service.common.util.MallIdGenerator;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallPage;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProduct;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProductDetail;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProductImage;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProductSearchCriteria;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.SanitizedHtml;
import net.hwyz.iov.cloud.mkt.mall.service.domain.port.MallHtmlSanitizer;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallProductRepository;
import net.hwyz.iov.cloud.mkt.mall.service.domain.service.MallMediaValidator;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.config.MallProperties;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * 商城商品应用服务。
 *
 * @author hwyz_leo
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallProductAppService {

    private static final String CONTENT_TYPE = "text/html; charset=utf-8";

    private final MallProductRepository productRepository;
    private final MallCategoryAppService categoryAppService;
    private final MallMediaValidator mediaValidator;
    private final MallHtmlSanitizer htmlSanitizer;
    private final MallProperties properties;
    private final Clock mallClock;

    /**
     * 管理端商品分页
     *
     * @param status  上下架状态（可选）
     * @param keyword 标题/摘要关键字（可选）
     * @param page    页码（从 0 开始）
     * @param size    页大小
     * @return 商品摘要分页
     */
    public MallPageView<MallProductSummaryView> search(String status, String keyword, Integer page, Integer size) {
        int[] normalized = MallGuard.requirePage(page, size,
                properties.getPageSizeDefault(), properties.getPageSizeMax());
        MallProductSearchCriteria criteria = MallProductSearchCriteria.builder()
                .status(parseOptionalStatus(status))
                .keyword(MallGuard.optionalText(keyword, "关键字", 128))
                .page(normalized[0])
                .size(normalized[1])
                .build();
        MallPage<MallProduct> result = productRepository.search(criteria);
        attachImages(result.getItems());
        return MallPageView.of(result.getItems(), result.getTotal(), result.getPage(), result.getSize(),
                MallViewAssembler::toProductSummaryView);
    }

    /**
     * 手机端商品列表（仅 ON_SALE，物理分页）
     * <p>
     * MKT-MALL-DSN-CR-002 §2：categoryCode 指向一级类目时包含其已启用子类目；
     * sort 支持默认 sort_no / price_asc / price_desc；空结果返回明确空列表。
     *
     * @param categoryCode 类目编码（可选）
     * @param keyword      标题/摘要关键字（可选）
     * @param sort         排序方式（可选）
     * @param page         页码（从 0 开始）
     * @param size         页大小
     * @return 商品摘要分页
     */
    public MallPageView<MallProductSummaryView> mobileSearch(String categoryCode, String keyword, String sort,
                                                             Integer page, Integer size) {
        int[] normalized = MallGuard.requirePage(page, size,
                properties.getPageSizeDefault(), properties.getPageSizeMax());
        List<String> categoryIds = categoryAppService.resolveMobileCategoryIds(categoryCode);
        MallPage<MallProduct> result = productRepository.searchOnSale(categoryIds,
                MallGuard.optionalText(keyword, "关键字", 128), parseSort(sort),
                normalized[0], normalized[1]);
        attachImages(result.getItems());
        return MallPageView.of(result.getItems(), result.getTotal(), result.getPage(), result.getSize(),
                MallViewAssembler::toProductSummaryView);
    }

    /**
     * 管理端商品详情
     *
     * @param productId 商品标识
     * @return 商品详情
     */
    public MallProductView get(String productId) {
        String id = MallGuard.requireText(productId, "商品标识", 64);
        MallProduct product = productRepository.findById(id)
                .orElseThrow(() -> new MallException(MallErrorCode.MALL_CONTENT_NOT_FOUND,
                        "商品不存在: " + id));
        attachDetail(product);
        return MallViewAssembler.toProductView(product);
    }

    /**
     * 手机端商品详情（仅已上架）
     *
     * @param productId 商品标识
     * @return 商品详情
     */
    public MallProductView mobileGet(String productId) {
        String id = MallGuard.requireText(productId, "商品标识", 64);
        MallProduct product = productRepository.findById(id)
                .filter(MallProduct::onSale)
                .orElseThrow(() -> new MallException(MallErrorCode.MALL_CONTENT_NOT_FOUND,
                        "商品不存在或已下架: " + id));
        attachDetail(product);
        return MallViewAssembler.toProductView(product);
    }

    /**
     * 新增商品（含多图与清洗后的富文本详情）
     *
     * @param cmd 命令
     * @return 商品详情
     */
    @Transactional(rollbackFor = Exception.class)
    public MallProductView create(MallProductCmd cmd) {
        String operator = MallGuard.requireOperator(cmd.getOperator());
        Instant now = Instant.now(mallClock);
        String productId = MallIdGenerator.productId();
        MallProduct product = build(productId, 0, cmd, ProductStatus.OFF_SALE, operator, now);
        List<MallProductImage> images = buildImages(productId, cmd.getImages());
        MallProductDetail detail = buildDetail(productId, cmd.getDetailBody(), operator, now);
        productRepository.insert(product);
        productRepository.replaceImages(productId, images, operator, now);
        productRepository.insertDetail(detail);
        product.setImages(images);
        product.setDetail(detail);
        log.info("商城商品创建成功: productId={}, images={}, operator={}",
                productId, images.size(), operator);
        return MallViewAssembler.toProductView(product);
    }

    /**
     * 修改商品（乐观锁；全量替换多图与详情）
     *
     * @param productId 商品标识
     * @param cmd       命令
     * @return 商品详情
     */
    @Transactional(rollbackFor = Exception.class)
    public MallProductView update(String productId, MallProductCmd cmd) {
        String operator = MallGuard.requireOperator(cmd.getOperator());
        String id = MallGuard.requireText(productId, "商品标识", 64);
        MallProduct existing = productRepository.findById(id)
                .orElseThrow(() -> new MallException(MallErrorCode.MALL_CONTENT_NOT_FOUND,
                        "商品不存在: " + id));
        int expectedLockVersion = MallGuard.requireLockVersion(cmd.getLockVersion());
        if (existing.getLockVersion() != expectedLockVersion) {
            throw new MallException(MallErrorCode.MALL_VERSION_CONFLICT,
                    "商品已被修改，请基于最新版本重试");
        }
        Instant now = Instant.now(mallClock);
        MallProduct product = build(id, expectedLockVersion + 1, cmd, existing.getStatus(), operator, now)
                .toBuilder()
                .createBy(existing.getCreateBy())
                .createTime(existing.getCreateTime())
                .build();
        List<MallProductImage> images = buildImages(id, cmd.getImages());
        MallProductDetail detail = buildDetail(id, cmd.getDetailBody(), operator, now);
        if (productRepository.update(product, expectedLockVersion) == 0) {
            throw new MallException(MallErrorCode.MALL_VERSION_CONFLICT,
                    "商品已被并发修改，请重试");
        }
        productRepository.replaceImages(id, images, operator, now);
        if (productRepository.updateDetail(detail) == 0) {
            productRepository.insertDetail(detail);
        }
        product.setImages(images);
        product.setDetail(detail);
        log.info("商城商品修改成功: productId={}, lockVersion={}, operator={}",
                id, product.getLockVersion(), operator);
        return MallViewAssembler.toProductView(product);
    }

    private MallProduct build(String productId, int lockVersion, MallProductCmd cmd,
                              ProductStatus defaultStatus, String operator, Instant now) {
        String title = MallGuard.requireText(cmd.getTitle(), "商品标题", 255);
        Long price = MallGuard.requireAmount(cmd.getPrice(), "销售价", false);
        Long originalPrice = MallGuard.requireAmount(cmd.getOriginalPrice(), "原价", true);
        ProductStatus status = cmd.getStatus() == null ? defaultStatus : parseOptionalStatus(cmd.getStatus());
        int sortNo = MallGuard.nonNegative(cmd.getSortNo(), "排序", 0);
        return MallProduct.builder()
                .productId(productId)
                .title(title)
                .summary(MallGuard.optionalText(cmd.getSummary(), "商品摘要", 1024))
                .price(price)
                .originalPrice(originalPrice)
                .status(status == null ? ProductStatus.OFF_SALE : status)
                .sortNo(sortNo)
                .lockVersion(lockVersion)
                .createBy(operator)
                .createTime(now)
                .modifyBy(operator)
                .modifyTime(now)
                .build();
    }

    private List<MallProductImage> buildImages(String productId, List<MallImageCommand> commands) {
        if (commands == null || commands.isEmpty()) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, "商品至少需要 1 张图片");
        }
        if (commands.size() > properties.getMaxProductImages()) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                    "商品图片不得超过 " + properties.getMaxProductImages() + " 张");
        }
        List<MallProductImage> images = new ArrayList<>();
        int sortNo = 1;
        for (MallImageCommand command : commands) {
            if (command == null) {
                throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, "商品图片不能为空");
            }
            mediaValidator.validateImage(command.getUrl(), command.getWidth(), command.getHeight(),
                    command.getMime(), command.getSize(), "商品图片");
            images.add(MallProductImage.builder()
                    .productId(productId)
                    .sortNo(sortNo++)
                    .url(command.getUrl().trim())
                    .width(command.getWidth())
                    .height(command.getHeight())
                    .mime(command.getMime().trim().toLowerCase(Locale.ROOT))
                    .size(command.getSize())
                    .build());
        }
        return images;
    }

    private MallProductDetail buildDetail(String productId, String detailBody, String operator, Instant now) {
        SanitizedHtml sanitized = htmlSanitizer.sanitize(detailBody);
        return MallProductDetail.builder()
                .productId(productId)
                .contentType(CONTENT_TYPE)
                .body(sanitized.getBody())
                .contentHash(sanitized.getContentHash())
                .createBy(operator)
                .createTime(now)
                .modifyBy(operator)
                .modifyTime(now)
                .build();
    }

    private ProductStatus parseOptionalStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            return null;
        }
        try {
            return ProductStatus.valueOf(status.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                    "商品状态仅允许 ON_SALE / OFF_SALE");
        }
    }

    private MallProductSort parseSort(String sort) {
        if (sort == null || sort.trim().isEmpty()) {
            return MallProductSort.SORT_NO;
        }
        return switch (sort.trim().toLowerCase(Locale.ROOT)) {
            case "sort_no", "default" -> MallProductSort.SORT_NO;
            case "price_asc" -> MallProductSort.PRICE_ASC;
            case "price_desc" -> MallProductSort.PRICE_DESC;
            default -> throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                    "排序仅允许 sort_no / price_asc / price_desc");
        };
    }

    private void attachImages(List<MallProduct> products) {
        if (products.isEmpty()) {
            return;
        }
        List<String> ids = products.stream().map(MallProduct::getProductId).collect(Collectors.toList());
        var images = productRepository.findImagesByProductIds(ids);
        products.forEach(product -> product.setImages(
                images.getOrDefault(product.getProductId(), List.of())));
    }

    private void attachDetail(MallProduct product) {
        product.setImages(productRepository.findImages(product.getProductId()));
        product.setDetail(productRepository.findDetail(product.getProductId()).orElse(null));
    }
}
