package net.hwyz.iov.cloud.mkt.mall.service.domain.model;

import net.hwyz.iov.cloud.mkt.mall.service.common.enums.OrderStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 订单状态机单元测试（MKT-MALL-DSN-CR-001 §5.2 / INV-002）。
 *
 * @author hwyz_leo
 */
@DisplayName("订单状态机")
class MallOrderStateMachineTest {

    private static final Instant NOW = Instant.parse("2026-12-03T10:00:00Z");

    @Test
    @DisplayName("仅允许待支付→已支付/已取消、已支付→已完成")
    void 合法迁移() {
        assertTrue(MallOrder.isTransitionAllowed(OrderStatus.PENDING_PAYMENT, OrderStatus.PAID));
        assertTrue(MallOrder.isTransitionAllowed(OrderStatus.PENDING_PAYMENT, OrderStatus.CANCELLED));
        assertTrue(MallOrder.isTransitionAllowed(OrderStatus.PAID, OrderStatus.FINISHED));

        assertFalse(MallOrder.isTransitionAllowed(OrderStatus.PAID, OrderStatus.CANCELLED));
        assertFalse(MallOrder.isTransitionAllowed(OrderStatus.PAID, OrderStatus.PENDING_PAYMENT));
        assertFalse(MallOrder.isTransitionAllowed(OrderStatus.FINISHED, OrderStatus.PAID));
        assertFalse(MallOrder.isTransitionAllowed(OrderStatus.CANCELLED, OrderStatus.PAID));
        assertFalse(MallOrder.isTransitionAllowed(OrderStatus.PENDING_PAYMENT, OrderStatus.FINISHED));
        assertFalse(MallOrder.isTransitionAllowed(null, OrderStatus.PAID));
    }

    @Test
    @DisplayName("迁移写入对应时间戳且不回写其他时间")
    void 迁移时间戳() {
        MallOrder order = order(OrderStatus.PENDING_PAYMENT);

        MallOrder paid = order.transitionTo(OrderStatus.PAID, "u1", NOW);
        assertEquals(OrderStatus.PAID, paid.getStatus());
        assertNotNull(paid.getPaidAt());
        assertNull(paid.getFinishedAt());
        assertNull(paid.getCancelledAt());

        MallOrder finished = paid.transitionTo(OrderStatus.FINISHED, "u1", NOW.plusSeconds(60));
        assertEquals(OrderStatus.FINISHED, finished.getStatus());
        assertNotNull(finished.getFinishedAt());
        assertNotNull(finished.getPaidAt());
    }

    @Test
    @DisplayName("取消写入取消时间")
    void 取消时间戳() {
        MallOrder cancelled = order(OrderStatus.PENDING_PAYMENT)
                .transitionTo(OrderStatus.CANCELLED, "u1", NOW);
        assertEquals(OrderStatus.CANCELLED, cancelled.getStatus());
        assertNotNull(cancelled.getCancelledAt());
    }

    @Test
    @DisplayName("非法迁移拒绝")
    void 非法迁移() {
        assertThrows(IllegalStateException.class,
                () -> order(OrderStatus.PAID).transitionTo(OrderStatus.CANCELLED, "u1", NOW));
    }

    private MallOrder order(OrderStatus status) {
        return MallOrder.builder()
                .orderId("mo_1")
                .orderNo("MO20261203100000123456")
                .userId("u1")
                .totalAmount(100L)
                .status(status)
                .build();
    }
}
