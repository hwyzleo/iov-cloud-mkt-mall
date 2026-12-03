package net.hwyz.iov.cloud.mkt.mall.service.application.service;

import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallContentStatusCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallRecommendSlotCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallPageView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallRecommendSlotView;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ContentStatus;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ProductStatus;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallPage;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProduct;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProductImage;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallRecommendSlot;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallProductRepository;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallRecommendSlotRepository;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.config.MallProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 推荐位应用服务单元测试（MKT-MALL-DSN-CR-002 §1.2 / §2 / US-009）。
 *
 * @author hwyz_leo
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("推荐位应用服务")
class MallRecommendSlotAppServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-03T10:00:00Z");

    @Mock
    private MallRecommendSlotRepository recommendSlotRepository;

    @Mock
    private MallProductRepository productRepository;

    private MallRecommendSlotAppService recommendSlotAppService;

    @BeforeEach
    void setUp() {
        recommendSlotAppService = new MallRecommendSlotAppService(recommendSlotRepository,
                productRepository, new MallProperties(), Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    @DisplayName("手机端推荐位仅返回启用且在售商品并带商品摘要")
    void 手机端推荐位() {
        MallRecommendSlot first = slot("ms_1", "mp_1", 1);
        MallRecommendSlot second = slot("ms_2", "mp_2", 2);
        when(recommendSlotRepository.searchEnabledOnSale(0, 10))
                .thenReturn(MallPage.<MallRecommendSlot>builder()
                        .items(List.of(first, second)).total(2).page(0).size(10).build());
        when(productRepository.findByIds(List.of("mp_1", "mp_2"))).thenReturn(List.of(
                product("mp_1", 100L, ProductStatus.ON_SALE),
                product("mp_2", 200L, ProductStatus.ON_SALE)));
        when(productRepository.findImagesByProductIds(List.of("mp_1", "mp_2")))
                .thenReturn(Map.of("mp_1", List.of(image("https://assets.example/a.jpg")),
                        "mp_2", List.of(image("https://assets.example/b.jpg"))));

        MallPageView<MallRecommendSlotView> page = recommendSlotAppService.mobileList(0, 10);

        assertEquals(2, page.getTotal());
        assertEquals("ms_1", page.getItems().get(0).getSlotId());
        assertEquals("https://assets.example/a.jpg", page.getItems().get(0).getProduct().getCoverUrl());
    }

    @Test
    @DisplayName("推荐位状态参数非法返回 106001")
    void 状态非法() {
        MallException exception = assertThrows(MallException.class,
                () -> recommendSlotAppService.adminSearch("OFF", 0, 10));
        assertEquals(MallErrorCode.MALL_INVALID_ARGUMENT.getCode(), exception.getErrorCode().getCode());
    }

    @Test
    @DisplayName("分页大小超过上限返回 106001")
    void 分页上限() {
        MallException exception = assertThrows(MallException.class,
                () -> recommendSlotAppService.adminSearch(null, 0, 51));
        assertEquals(MallErrorCode.MALL_INVALID_ARGUMENT.getCode(), exception.getErrorCode().getCode());
    }

    @Test
    @DisplayName("下架商品不可加入推荐位")
    void 下架商品拒绝推荐() {
        when(productRepository.findById("mp_1"))
                .thenReturn(Optional.of(product("mp_1", 100L, ProductStatus.OFF_SALE)));

        MallException exception = assertThrows(MallException.class,
                () -> recommendSlotAppService.create(MallRecommendSlotCmd.builder()
                        .productId("mp_1").sortNo(1).status("ENABLED").operator("admin").build()));
        assertEquals(MallErrorCode.MALL_INVALID_ARGUMENT.getCode(), exception.getErrorCode().getCode());
        verify(recommendSlotRepository, never()).insert(any());
    }

    @Test
    @DisplayName("同一商品仅一个推荐位")
    void 商品重复推荐() {
        when(productRepository.findById("mp_1"))
                .thenReturn(Optional.of(product("mp_1", 100L, ProductStatus.ON_SALE)));
        when(recommendSlotRepository.findByProductId("mp_1"))
                .thenReturn(Optional.of(slot("ms_1", "mp_1", 1)));

        MallException exception = assertThrows(MallException.class,
                () -> recommendSlotAppService.create(MallRecommendSlotCmd.builder()
                        .productId("mp_1").sortNo(2).status("ENABLED").operator("admin").build()));
        assertEquals(MallErrorCode.MALL_INVALID_ARGUMENT.getCode(), exception.getErrorCode().getCode());
    }

    @Test
    @DisplayName("新增推荐位写入排序与启停")
    void 新增推荐位() {
        when(productRepository.findById("mp_1"))
                .thenReturn(Optional.of(product("mp_1", 100L, ProductStatus.ON_SALE)));
        when(recommendSlotRepository.findByProductId("mp_1")).thenReturn(Optional.empty());
        when(productRepository.findByIds(any())).thenReturn(List.of(product("mp_1", 100L, ProductStatus.ON_SALE)));
        when(productRepository.findImagesByProductIds(any())).thenReturn(Map.of());

        MallRecommendSlotView view = recommendSlotAppService.create(MallRecommendSlotCmd.builder()
                .productId("mp_1").sortNo(5).status("ENABLED").operator("admin").build());

        assertEquals(5, view.getSortNo());
        assertEquals("ENABLED", view.getStatus());
        assertEquals("mp_1", view.getProduct().getProductId());
        verify(recommendSlotRepository).insert(any(MallRecommendSlot.class));
    }

    @Test
    @DisplayName("推荐位不存在返回 106002")
    void 推荐位不存在() {
        when(recommendSlotRepository.findById("ms_missing")).thenReturn(Optional.empty());
        MallException exception = assertThrows(MallException.class,
                () -> recommendSlotAppService.changeStatus("ms_missing",
                        MallContentStatusCmd.builder().status("DISABLED").operator("admin").build()));
        assertEquals(MallErrorCode.MALL_CONTENT_NOT_FOUND.getCode(), exception.getErrorCode().getCode());
    }

    @Test
    @DisplayName("推荐位启停写入状态")
    void 启停() {
        when(recommendSlotRepository.findById("ms_1"))
                .thenReturn(Optional.of(slot("ms_1", "mp_1", 1)));
        when(recommendSlotRepository.update(any())).thenReturn(1);
        when(productRepository.findByIds(any())).thenReturn(List.of(product("mp_1", 100L, ProductStatus.ON_SALE)));
        when(productRepository.findImagesByProductIds(any())).thenReturn(Map.of());

        MallRecommendSlotView view = recommendSlotAppService.changeStatus("ms_1",
                MallContentStatusCmd.builder().status("DISABLED").operator("admin").build());

        assertEquals("DISABLED", view.getStatus());
        verify(recommendSlotRepository).update(any(MallRecommendSlot.class));
    }

    private MallRecommendSlot slot(String slotId, String productId, int sortNo) {
        return MallRecommendSlot.builder()
                .slotId(slotId).productId(productId).sortNo(sortNo)
                .status(ContentStatus.ENABLED).build();
    }

    private MallProduct product(String productId, long price, ProductStatus status) {
        return MallProduct.builder()
                .productId(productId).title("商品" + productId).price(price).status(status).build();
    }

    private MallProductImage image(String url) {
        return MallProductImage.builder().url(url).sortNo(1).width(800).height(600)
                .mime("image/jpeg").size(1000L).build();
    }
}
