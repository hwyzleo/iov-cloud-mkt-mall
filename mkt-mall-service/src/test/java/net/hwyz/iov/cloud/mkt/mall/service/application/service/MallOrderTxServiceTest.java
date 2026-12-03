package net.hwyz.iov.cloud.mkt.mall.service.application.service;

import net.hwyz.iov.cloud.mkt.mall.service.common.enums.CartItemStatus;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.OrderStatus;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ProductStatus;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallCartItem;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallOrder;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallOrderItem;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProduct;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallCartRepository;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallOrderOperationRepository;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallOrderRepository;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 下单事务服务单元测试（MKT-MALL-DSN-CR-001 §5.1 / US-004）。
 *
 * @author hwyz_leo
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("下单事务服务")
class MallOrderTxServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-03T10:00:00Z");

    @Mock
    private MallCartRepository cartRepository;

    @Mock
    private MallProductRepository productRepository;

    @Mock
    private MallOrderRepository orderRepository;

    @Mock
    private MallOrderOperationRepository operationRepository;

    private MallOrderTxService orderTxService;

    @BeforeEach
    void setUp() {
        orderTxService = new MallOrderTxService(cartRepository, productRepository,
                orderRepository, operationRepository);
    }

    @Test
    @DisplayName("按当前价格快照计算金额并清空勾选条目")
    void 创建订单() {
        when(cartRepository.findByIdsAndUser("u1", List.of("mci_1", "mci_2")))
                .thenReturn(List.of(cartItem("mci_1", "mp_1", 2), cartItem("mci_2", "mp_2", 1)));
        when(productRepository.findByIds(any())).thenReturn(List.of(
                product("mp_1", 100L, ProductStatus.ON_SALE),
                product("mp_2", 50L, ProductStatus.ON_SALE)));

        MallOrder order = orderTxService.create("u1", "MO20261203100000123456",
                List.of("mci_1", "mci_2"), "u1", NOW, null);

        assertEquals(OrderStatus.PENDING_PAYMENT, order.getStatus());
        assertEquals(250L, order.getTotalAmount());
        assertEquals(2, order.getItems().size());
        assertEquals(200L, order.getItems().get(0).getAmount());
        assertEquals(100L, order.getItems().get(0).getPrice());
        verify(orderRepository).insert(any(MallOrder.class));
        verify(orderRepository).insertItems(any(), anyString(), any());
        verify(cartRepository).deleteByIds("u1", List.of("mci_1", "mci_2"));
        verify(operationRepository).insert(any());
    }

    @Test
    @DisplayName("勾选条目不属于当前用户拒绝下单")
    void 条目不属于本人() {
        when(cartRepository.findByIdsAndUser("u1", List.of("mci_1")))
                .thenReturn(List.of());
        MallException exception = assertThrows(MallException.class,
                () -> orderTxService.create("u1", "MO1", List.of("mci_1"), "u1", NOW, null));
        assertEquals(MallErrorCode.MALL_CART_ITEM_NOT_FOUND.getCode(),
                exception.getErrorCode().getCode());
        verify(orderRepository, never()).insert(any(MallOrder.class));
    }

    @Test
    @DisplayName("商品下架拒绝下单且不创建订单")
    void 商品下架() {
        when(cartRepository.findByIdsAndUser("u1", List.of("mci_1")))
                .thenReturn(List.of(cartItem("mci_1", "mp_1", 1)));
        when(productRepository.findByIds(any())).thenReturn(List.of(
                product("mp_1", 100L, ProductStatus.OFF_SALE)));

        MallException exception = assertThrows(MallException.class,
                () -> orderTxService.create("u1", "MO1", List.of("mci_1"), "u1", NOW, null));
        assertEquals(MallErrorCode.MALL_PRODUCT_OFF_SALE.getCode(),
                exception.getErrorCode().getCode());
        verify(orderRepository, never()).insert(any(MallOrder.class));
        verify(cartRepository, never()).deleteByIds(anyString(), any());
    }

    @Test
    @DisplayName("订单明细为下单时商品标题与价格快照")
    void 快照() {
        when(cartRepository.findByIdsAndUser("u1", List.of("mci_1")))
                .thenReturn(List.of(cartItem("mci_1", "mp_1", 3)));
        when(productRepository.findByIds(any())).thenReturn(List.of(
                product("mp_1", 199L, ProductStatus.ON_SALE)));

        MallOrder order = orderTxService.create("u1", "MO1", List.of("mci_1"), "u1", NOW, null);
        ArgumentCaptor<List<MallOrderItem>> captor = ArgumentCaptor.forClass(List.class);
        verify(orderRepository).insertItems(captor.capture(), anyString(), any());
        assertEquals("商品mp_1", captor.getValue().get(0).getTitle());
        assertEquals(199L, captor.getValue().get(0).getPrice());
        assertEquals(597L, captor.getValue().get(0).getAmount());
        assertEquals(3, order.getItems().get(0).getQuantity());
    }

    private MallCartItem cartItem(String itemId, String productId, int quantity) {
        return MallCartItem.builder()
                .cartItemId(itemId).userId("u1").productId(productId)
                .quantity(quantity).status(CartItemStatus.NORMAL).build();
    }

    private MallProduct product(String productId, long price, ProductStatus status) {
        return MallProduct.builder()
                .productId(productId).title("商品" + productId)
                .price(price).status(status).build();
    }
}
