package net.hwyz.iov.cloud.mkt.mall.service.application.service;

import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallImageCommand;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallProductCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallPageView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallProductSummaryView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallProductView;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ProductStatus;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallPage;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProduct;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProductSearchCriteria;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallProductRepository;
import net.hwyz.iov.cloud.mkt.mall.service.domain.service.MallMediaValidator;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.config.MallProperties;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.sanitize.MallJsoupHtmlSanitizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallHtmlPolicy;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 商品应用服务单元测试（MKT-MALL-DSN-CR-001 §3.2 / US-002、US-006）。
 *
 * @author hwyz_leo
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("商品应用服务")
class MallProductAppServiceTest {

    private static final String HOST = "openiov-1471221926.cos.ap-guangzhou.myqcloud.com";

    private static final Instant NOW = Instant.parse("2026-12-03T10:00:00Z");

    @Mock
    private MallProductRepository productRepository;

    @Mock
    private MallCategoryAppService categoryAppService;

    private MallProductAppService productAppService;

    @BeforeEach
    void setUp() {
        MallProperties properties = new MallProperties();
        MallMediaValidator validator = new MallMediaValidator(Set.of(HOST), Set.of(),
                Set.of(), Set.of(), 10L * 1024 * 1024);
        MallJsoupHtmlSanitizer sanitizer = new MallJsoupHtmlSanitizer(
                new MallHtmlPolicy(1024 * 1024, 1024 * 1024), validator);
        productAppService = new MallProductAppService(productRepository, categoryAppService,
                validator, sanitizer, properties, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    @DisplayName("新增商品保存图片与清洗后的富文本详情")
    void 新增商品() {
        MallProductView view = productAppService.create(cmd(1, "ON_SALE"));

        assertEquals(ProductStatus.ON_SALE.name(), view.getStatus());
        assertEquals(1, view.getImages().size());
        assertEquals(0, view.getLockVersion());
        assertEquals("<p>商品详情</p>", view.getDetail().getBody());
        verify(productRepository).insert(any(MallProduct.class));
        verify(productRepository).replaceImages(any(), any(), any(), any());
        verify(productRepository).insertDetail(any());
    }

    @Test
    @DisplayName("商品图片最多 9 张")
    void 图片上限() {
        MallException exception = assertThrows(MallException.class,
                () -> productAppService.create(cmd(10, "ON_SALE")));
        assertEquals(MallErrorCode.MALL_INVALID_ARGUMENT.getCode(),
                exception.getErrorCode().getCode());
    }

    @Test
    @DisplayName("非白名单图片拒绝")
    void 图片白名单() {
        MallProductCmd cmd = cmd(1, "ON_SALE");
        cmd.getImages().get(0).setUrl("https://evil.example.com/a.jpg");
        MallException exception = assertThrows(MallException.class,
                () -> productAppService.create(cmd));
        assertEquals(MallErrorCode.MALL_INVALID_ARGUMENT.getCode(),
                exception.getErrorCode().getCode());
    }

    @Test
    @DisplayName("修改商品乐观锁冲突")
    void 乐观锁冲突() {
        when(productRepository.findById("mp_1")).thenReturn(Optional.of(product(ProductStatus.ON_SALE, 2)));
        MallProductCmd cmd = cmd(1, "ON_SALE");
        cmd.setLockVersion(1);

        MallException exception = assertThrows(MallException.class,
                () -> productAppService.update("mp_1", cmd));
        assertEquals(MallErrorCode.MALL_VERSION_CONFLICT.getCode(),
                exception.getErrorCode().getCode());
    }

    @Test
    @DisplayName("修改商品递增乐观锁并替换图片")
    void 修改商品() {
        when(productRepository.findById("mp_1")).thenReturn(Optional.of(product(ProductStatus.ON_SALE, 1)));
        when(productRepository.update(any(MallProduct.class), eq(1))).thenReturn(1);
        when(productRepository.updateDetail(any())).thenReturn(1);
        MallProductCmd cmd = cmd(1, "OFF_SALE");
        cmd.setLockVersion(1);

        MallProductView view = productAppService.update("mp_1", cmd);

        assertEquals(2, view.getLockVersion());
        assertEquals(ProductStatus.OFF_SALE.name(), view.getStatus());
        verify(productRepository).replaceImages(eq("mp_1"), any(), any(), any());
    }

    @Test
    @DisplayName("修改商品未传状态时保留原状态")
    void 修改保留状态() {
        when(productRepository.findById("mp_1")).thenReturn(Optional.of(product(ProductStatus.ON_SALE, 0)));
        when(productRepository.update(any(MallProduct.class), eq(0))).thenReturn(1);
        when(productRepository.updateDetail(any())).thenReturn(1);
        MallProductCmd cmd = cmd(1, null);
        cmd.setLockVersion(0);

        MallProductView view = productAppService.update("mp_1", cmd);
        assertEquals(ProductStatus.ON_SALE.name(), view.getStatus());
    }

    @Test
    @DisplayName("手机端不返回已下架商品")
    void 下架不可见() {
        when(productRepository.findById("mp_1")).thenReturn(Optional.of(product(ProductStatus.OFF_SALE, 0)));
        MallException exception = assertThrows(MallException.class,
                () -> productAppService.mobileGet("mp_1"));
        assertEquals(MallErrorCode.MALL_CONTENT_NOT_FOUND.getCode(),
                exception.getErrorCode().getCode());
    }

    @Test
    @DisplayName("管理端分页返回首图与总数")
    void 管理端分页() {
        when(productRepository.search(any(MallProductSearchCriteria.class)))
                .thenReturn(MallPage.<MallProduct>builder()
                        .items(List.of(product(ProductStatus.ON_SALE, 0)))
                        .total(1).page(0).size(10).build());
        when(productRepository.findImagesByProductIds(any())).thenReturn(Map.of());

        MallPageView<MallProductSummaryView> page = productAppService.search(null, null, 0, 10);
        assertEquals(1, page.getTotal());
        assertEquals("mp_1", page.getItems().get(0).getProductId());
    }

    @Test
    @DisplayName("分页大小超限拒绝")
    void 分页超限() {
        MallException exception = assertThrows(MallException.class,
                () -> productAppService.search(null, null, 0, 51));
        assertEquals(MallErrorCode.MALL_INVALID_ARGUMENT.getCode(),
                exception.getErrorCode().getCode());
    }

    private MallProductCmd cmd(int imageCount, String status) {
        List<MallImageCommand> images = new ArrayList<>();
        for (int index = 0; index < imageCount; index++) {
            images.add(MallImageCommand.builder()
                    .url("https://" + HOST + "/" + index + ".jpg")
                    .width(800)
                    .height(600)
                    .mime("image/jpeg")
                    .size(1000L)
                    .build());
        }
        return MallProductCmd.builder()
                .title("商品")
                .summary("摘要")
                .price(100L)
                .originalPrice(120L)
                .status(status)
                .sortNo(0)
                .images(images)
                .detailBody("<p>商品详情</p>")
                .operator("admin")
                .build();
    }

    private MallProduct product(ProductStatus status, int lockVersion) {
        return MallProduct.builder()
                .productId("mp_1")
                .title("商品")
                .summary("摘要")
                .price(100L)
                .originalPrice(120L)
                .status(status)
                .sortNo(0)
                .lockVersion(lockVersion)
                .createTime(NOW)
                .modifyTime(NOW)
                .build();
    }
}
