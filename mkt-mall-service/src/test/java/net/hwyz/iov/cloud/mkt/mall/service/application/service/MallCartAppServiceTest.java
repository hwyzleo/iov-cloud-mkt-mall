package net.hwyz.iov.cloud.mkt.mall.service.application.service;

import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallCartItemCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallCartView;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.CartItemStatus;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ProductStatus;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallCartItem;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProduct;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallCartRepository;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 购物车应用服务单元测试（MKT-MALL-DSN-CR-001 §4 / US-003）。
 *
 * @author hwyz_leo
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("购物车应用服务")
class MallCartAppServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-03T10:00:00Z");

    @Mock
    private MallCartRepository cartRepository;

    @Mock
    private MallProductRepository productRepository;

    private MallCartAppService cartAppService;

    @BeforeEach
    void setUp() {
        cartAppService = new MallCartAppService(cartRepository, productRepository,
                Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    @DisplayName("未登录拒绝访问购物车")
    void 未登录() {
        MallException exception = assertThrows(MallException.class, () -> cartAppService.get(null));
        assertEquals(MallErrorCode.MALL_UNAUTHENTICATED.getCode(), exception.getErrorCode().getCode());
    }

    @Test
    @DisplayName("加购同商品累加数量并返回最新购物车")
    void 加购累加() {
        when(productRepository.findById("mp_1")).thenReturn(Optional.of(product()));
        when(cartRepository.increaseQuantity(eq("u1"), eq("mp_1"), eq(2), anyString(), any()))
                .thenReturn(1);
        when(cartRepository.findByUser("u1")).thenReturn(List.of(cartItem()));
        when(productRepository.findByIds(any())).thenReturn(List.of(product()));
        when(productRepository.findImagesByProductIds(any())).thenReturn(Map.of());

        MallCartView view = cartAppService.add("u1", MallCartItemCmd.builder()
                .productId("mp_1").quantity(2).build());

        assertEquals(1, view.getItems().size());
        assertEquals(2, view.getTotalQuantity());
        assertEquals(200L, view.getTotalAmount());
        verify(cartRepository).increaseQuantity(eq("u1"), eq("mp_1"), eq(2), anyString(), any());
    }

    @Test
    @DisplayName("首次加购插入新条目")
    void 首次加购() {
        when(productRepository.findById("mp_1")).thenReturn(Optional.of(product()));
        when(cartRepository.increaseQuantity(anyString(), anyString(), anyInt(), anyString(), any()))
                .thenReturn(0);
        when(cartRepository.findByUser("u1")).thenReturn(List.of(cartItem()));
        when(productRepository.findByIds(any())).thenReturn(List.of(product()));
        when(productRepository.findImagesByProductIds(any())).thenReturn(Map.of());

        cartAppService.add("u1", MallCartItemCmd.builder().productId("mp_1").quantity(1).build());

        verify(cartRepository).insert(any(MallCartItem.class));
    }

    @Test
    @DisplayName("并发首次加购唯一键冲突后转为累加")
    void 并发加购() {
        when(productRepository.findById("mp_1")).thenReturn(Optional.of(product()));
        when(cartRepository.increaseQuantity(anyString(), anyString(), anyInt(), anyString(), any()))
                .thenReturn(0, 1);
        doThrow(new DuplicateKeyException("dup")).when(cartRepository).insert(any(MallCartItem.class));
        when(cartRepository.findByUser("u1")).thenReturn(List.of(cartItem()));
        when(productRepository.findByIds(any())).thenReturn(List.of(product()));
        when(productRepository.findImagesByProductIds(any())).thenReturn(Map.of());

        cartAppService.add("u1", MallCartItemCmd.builder().productId("mp_1").quantity(1).build());

        verify(cartRepository, times(2))
                .increaseQuantity(anyString(), anyString(), anyInt(), anyString(), any());
    }

    @Test
    @DisplayName("商品不存在拒绝加购")
    void 商品不存在() {
        when(productRepository.findById("mp_x")).thenReturn(Optional.empty());
        MallException exception = assertThrows(MallException.class, () -> cartAppService.add("u1",
                MallCartItemCmd.builder().productId("mp_x").quantity(1).build()));
        assertEquals(MallErrorCode.MALL_CONTENT_NOT_FOUND.getCode(), exception.getErrorCode().getCode());
    }

    @Test
    @DisplayName("修改/移除他人或不存在的条目返回 404")
    void 非本人条目() {
        when(cartRepository.updateQuantity(anyString(), anyString(), anyInt(), anyString(), any()))
                .thenReturn(0);
        when(cartRepository.delete(anyString(), anyString())).thenReturn(0);

        MallException update = assertThrows(MallException.class,
                () -> cartAppService.updateQuantity("u1", "mci_x", 2));
        assertEquals(MallErrorCode.MALL_CART_ITEM_NOT_FOUND.getCode(), update.getErrorCode().getCode());
        MallException remove = assertThrows(MallException.class,
                () -> cartAppService.remove("u1", "mci_x"));
        assertEquals(MallErrorCode.MALL_CART_ITEM_NOT_FOUND.getCode(), remove.getErrorCode().getCode());
    }

    private MallProduct product() {
        return MallProduct.builder()
                .productId("mp_1")
                .title("商品")
                .price(100L)
                .originalPrice(120L)
                .status(ProductStatus.ON_SALE)
                .sortNo(0)
                .lockVersion(0)
                .build();
    }

    private MallCartItem cartItem() {
        return MallCartItem.builder()
                .cartItemId("mci_1")
                .userId("u1")
                .productId("mp_1")
                .quantity(2)
                .status(CartItemStatus.NORMAL)
                .createTime(NOW)
                .modifyTime(NOW)
                .build();
    }
}
