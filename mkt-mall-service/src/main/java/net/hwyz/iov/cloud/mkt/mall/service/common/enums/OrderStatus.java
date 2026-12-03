package net.hwyz.iov.cloud.mkt.mall.service.common.enums;

/**
 * 订单状态。
 *
 * @author hwyz_leo
 */
public enum OrderStatus {

    /**
     * 待支付
     */
    PENDING_PAYMENT,

    /**
     * 已支付
     */
    PAID,

    /**
     * 已完成
     */
    FINISHED,

    /**
     * 已取消
     */
    CANCELLED
}
