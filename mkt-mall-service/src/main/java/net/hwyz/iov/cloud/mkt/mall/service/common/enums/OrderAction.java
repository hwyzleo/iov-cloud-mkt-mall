package net.hwyz.iov.cloud.mkt.mall.service.common.enums;

/**
 * 订单操作动作（留痕）。
 *
 * @author hwyz_leo
 */
public enum OrderAction {

    /**
     * 创建订单
     */
    CREATE,

    /**
     * 模拟支付
     */
    PAY,

    /**
     * 取消
     */
    CANCEL,

    /**
     * 完成
     */
    FINISH
}
