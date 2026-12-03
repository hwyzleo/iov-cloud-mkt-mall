package net.hwyz.iov.cloud.mkt.mall.service.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.OrderStatus;

import java.time.Instant;
import java.util.List;

/**
 * 商城订单。
 * <p>
 * MKT-MALL-DSN-CR-001 §5.2：合法迁移仅允许
 * 待支付 → 已支付/已取消；已支付 → 已完成，禁止回退或跳级。
 *
 * @author hwyz_leo
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class MallOrder {

    private Long id;

    private String orderId;

    private String orderNo;

    private String userId;

    private Long totalAmount;

    private OrderStatus status;

    private String receiverName;

    private String receiverPhone;

    private String receiverAddress;

    private String addressSourceId;

    private Instant paidAt;

    private Instant finishedAt;

    private Instant cancelledAt;

    private String createBy;

    private Instant createTime;

    private String modifyBy;

    private Instant modifyTime;

    private List<MallOrderItem> items;

    /**
     * 状态迁移是否合法
     *
     * @param from 当前状态
     * @param to   目标状态
     * @return 是否允许
     */
    public static boolean isTransitionAllowed(OrderStatus from, OrderStatus to) {
        if (from == null || to == null) {
            return false;
        }
        return switch (from) {
            case PENDING_PAYMENT -> to == OrderStatus.PAID || to == OrderStatus.CANCELLED;
            case PAID -> to == OrderStatus.FINISHED;
            case FINISHED, CANCELLED -> false;
        };
    }

    /**
     * 按目标状态迁移并写入对应时间戳
     *
     * @param target   目标状态
     * @param operator 操作人
     * @param now      服务端时间
     * @return 迁移后的订单
     */
    public MallOrder transitionTo(OrderStatus target, String operator, Instant now) {
        if (!isTransitionAllowed(status, target)) {
            throw new IllegalStateException("非法订单状态迁移: " + status + " -> " + target);
        }
        MallOrderBuilder builder = toBuilder()
                .status(target)
                .modifyBy(operator)
                .modifyTime(now);
        if (target == OrderStatus.PAID) {
            builder.paidAt(now);
        } else if (target == OrderStatus.FINISHED) {
            builder.finishedAt(now);
        } else if (target == OrderStatus.CANCELLED) {
            builder.cancelledAt(now);
        }
        return builder.build();
    }
}
