package net.hwyz.iov.cloud.mkt.mall.service.application.service;

import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallCreateOrderCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallOrderStatusCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallOrderView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallPageView;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.OrderStatus;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallOrder;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallOrderItem;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallPage;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallAddressRepository;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallOrderOperationRepository;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallOrderRepository;
import net.hwyz.iov.cloud.mkt.mall.service.domain.service.MallOrderNumberGenerator;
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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 订单应用服务单元测试（MKT-MALL-DSN-CR-001 §5 / US-004、US-005）。
 *
 * @author hwyz_leo
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("订单应用服务")
class MallOrderAppServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-03T10:00:00Z");

    private static final String ORDER_NO = "MO20261203100000123456";

    @Mock
    private MallOrderRepository orderRepository;

    @Mock
    private MallOrderOperationRepository operationRepository;

    @Mock
    private MallAddressRepository addressRepository;

    @Mock
    private MallOrderNumberGenerator orderNumberGenerator;

    @Mock
    private MallOrderTxService orderTxService;

    private MallOrderAppService orderAppService;

    @BeforeEach
    void setUp() {
        MallProperties properties = new MallProperties();
        orderAppService = new MallOrderAppService(orderRepository, operationRepository, addressRepository,
                orderNumberGenerator, orderTxService, properties, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    @DisplayName("下单使用勾选条目并返回订单快照")
    void 下单() {
        when(orderNumberGenerator.generate(any())).thenReturn(ORDER_NO);
        when(orderRepository.existsByOrderNo(ORDER_NO)).thenReturn(false);
        when(orderTxService.create(eq("u1"), eq(ORDER_NO), any(), eq("u1"), any(), any()))
                .thenReturn(order(OrderStatus.PENDING_PAYMENT).toBuilder()
                        .items(List.of(orderItem())).build());

        MallOrderView view = orderAppService.create("u1", MallCreateOrderCmd.builder()
                .userId("u1").itemIds(List.of("mci_1")).build());

        assertEquals(ORDER_NO, view.getOrderNo());
        assertEquals(1, view.getItems().size());
        assertEquals(200L, view.getTotalAmount());
    }

    @Test
    @DisplayName("订单号连续冲突重试耗尽返回 503 语义")
    void 订单号耗尽() {
        when(orderNumberGenerator.generate(any())).thenReturn(ORDER_NO);
        when(orderRepository.existsByOrderNo(ORDER_NO)).thenReturn(true);

        MallException exception = assertThrows(MallException.class, () -> orderAppService.create("u1",
                MallCreateOrderCmd.builder().userId("u1").itemIds(List.of("mci_1")).build()));
        assertEquals(MallErrorCode.MALL_ORDER_NO_GENERATION_FAILED.getCode(),
                exception.getErrorCode().getCode());
        verify(orderTxService, never()).create(anyString(), anyString(), any(), anyString(), any(), any());
    }

    @Test
    @DisplayName("模拟支付仅待支付可执行")
    void 支付() {
        when(orderRepository.findByIdAndUser("mo_1", "u1"))
                .thenReturn(Optional.of(order(OrderStatus.PENDING_PAYMENT)));
        when(orderRepository.transition(eq("mo_1"), eq(OrderStatus.PENDING_PAYMENT), eq(OrderStatus.PAID),
                any(), any(), any(), eq("u1"), any())).thenReturn(1);
        when(orderRepository.findItems("mo_1")).thenReturn(List.of(orderItem()));

        MallOrderView view = orderAppService.pay("u1", "mo_1");
        assertEquals(OrderStatus.PAID.name(), view.getStatus());
        verify(operationRepository).insert(any());
    }

    @Test
    @DisplayName("非待支付订单支付冲突")
    void 支付冲突() {
        when(orderRepository.findByIdAndUser("mo_1", "u1"))
                .thenReturn(Optional.of(order(OrderStatus.PAID)));
        MallException exception = assertThrows(MallException.class,
                () -> orderAppService.pay("u1", "mo_1"));
        assertEquals(MallErrorCode.MALL_ORDER_STATE_CONFLICT.getCode(),
                exception.getErrorCode().getCode());
    }

    @Test
    @DisplayName("取消仅待支付可执行")
    void 取消() {
        when(orderRepository.findByIdAndUser("mo_1", "u1"))
                .thenReturn(Optional.of(order(OrderStatus.PENDING_PAYMENT)));
        when(orderRepository.transition(eq("mo_1"), eq(OrderStatus.PENDING_PAYMENT),
                eq(OrderStatus.CANCELLED), any(), any(), any(), eq("u1"), any())).thenReturn(1);
        when(orderRepository.findItems("mo_1")).thenReturn(List.of(orderItem()));

        MallOrderView view = orderAppService.cancel("u1", "mo_1");
        assertEquals(OrderStatus.CANCELLED.name(), view.getStatus());
    }

    @Test
    @DisplayName("订单不存在或非本人返回 404")
    void 订单不存在() {
        when(orderRepository.findByIdAndUser("mo_x", "u1")).thenReturn(Optional.empty());
        MallException exception = assertThrows(MallException.class,
                () -> orderAppService.get("u1", "mo_x"));
        assertEquals(MallErrorCode.MALL_ORDER_NOT_FOUND.getCode(),
                exception.getErrorCode().getCode());
    }

    @Test
    @DisplayName("我的订单分页保留总数与明细")
    void 订单分页() {
        when(orderRepository.searchByUser("u1", 0, 10)).thenReturn(MallPage.<MallOrder>builder()
                .items(List.of(order(OrderStatus.PENDING_PAYMENT)))
                .total(1)
                .page(0)
                .size(10)
                .build());
        when(orderRepository.findItemsByOrderIds(any())).thenReturn(Map.of("mo_1", List.of(orderItem())));

        MallPageView<MallOrderView> page = orderAppService.list("u1", 0, 10);
        assertEquals(1, page.getTotal());
        assertEquals(1, page.getItems().get(0).getItems().size());
    }

    @Test
    @DisplayName("管理端仅允许合法状态迁移")
    void 管理端状态迁移() {
        when(orderRepository.findById("mo_1")).thenReturn(
                Optional.of(order(OrderStatus.PAID)), Optional.of(order(OrderStatus.FINISHED)));
        when(orderRepository.transition(eq("mo_1"), eq(OrderStatus.PAID), eq(OrderStatus.FINISHED),
                any(), any(), any(), eq("admin"), any())).thenReturn(1);
        when(orderRepository.findItems("mo_1")).thenReturn(List.of(orderItem()));

        MallOrderView view = orderAppService.adminChangeStatus(MallOrderStatusCmd.builder()
                .orderId("mo_1").status("FINISHED").operator("admin").build());
        assertEquals(OrderStatus.FINISHED.name(), view.getStatus());
    }

    @Test
    @DisplayName("管理端拒绝跳级状态迁移")
    void 管理端拒绝跳级() {
        when(orderRepository.findById("mo_1")).thenReturn(Optional.of(order(OrderStatus.PENDING_PAYMENT)));
        MallException exception = assertThrows(MallException.class,
                () -> orderAppService.adminChangeStatus(MallOrderStatusCmd.builder()
                        .orderId("mo_1").status("FINISHED").operator("admin").build()));
        assertEquals(MallErrorCode.MALL_ORDER_STATE_CONFLICT.getCode(),
                exception.getErrorCode().getCode());
    }

    private MallOrder order(OrderStatus status) {
        return MallOrder.builder()
                .orderId("mo_1")
                .orderNo(ORDER_NO)
                .userId("u1")
                .totalAmount(200L)
                .status(status)
                .createTime(NOW)
                .modifyTime(NOW)
                .build();
    }

    private MallOrderItem orderItem() {
        return MallOrderItem.builder()
                .orderItemId("moi_1")
                .orderId("mo_1")
                .productId("mp_1")
                .title("商品")
                .price(100L)
                .quantity(2)
                .amount(200L)
                .build();
    }
}
