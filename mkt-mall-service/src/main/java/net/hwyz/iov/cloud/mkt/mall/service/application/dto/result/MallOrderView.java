package net.hwyz.iov.cloud.mkt.mall.service.application.dto.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

/**
 * 订单视图。
 *
 * @author hwyz_leo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MallOrderView {

    private String orderId;

    private String orderNo;

    private String userId;

    private String status;

    private Long totalAmount;

    private String receiverName;

    /**
     * 收货手机号（脱敏展示）
     */
    private String receiverPhone;

    private String receiverAddress;

    private String addressSourceId;

    private Instant createdAt;

    private Instant paidAt;

    private Instant finishedAt;

    private Instant cancelledAt;

    private List<MallOrderItemView> items;
}
