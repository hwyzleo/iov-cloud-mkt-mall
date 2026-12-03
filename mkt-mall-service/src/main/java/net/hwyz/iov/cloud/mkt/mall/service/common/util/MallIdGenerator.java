package net.hwyz.iov.cloud.mkt.mall.service.common.util;

import cn.hutool.core.util.IdUtil;

/**
 * 商城业务标识生成器。
 * <p>
 * 标识由服务端生成，不使用客户端提交值作为权威标识；前缀与对象类型对应，便于排障与审计。
 *
 * @author hwyz_leo
 */
public final class MallIdGenerator {

    private static final int RANDOM_LENGTH = 20;

    private MallIdGenerator() {
    }

    /**
     * 轮播图标识（mb_）
     */
    public static String bannerId() {
        return "mb_" + IdUtil.nanoId(RANDOM_LENGTH);
    }

    /**
     * 专题标识（mt_）
     */
    public static String topicId() {
        return "mt_" + IdUtil.nanoId(RANDOM_LENGTH);
    }

    /**
     * 商品标识（mp_）
     */
    public static String productId() {
        return "mp_" + IdUtil.nanoId(RANDOM_LENGTH);
    }

    /**
     * 购物车条目标识（mci_）
     */
    public static String cartItemId() {
        return "mci_" + IdUtil.nanoId(RANDOM_LENGTH);
    }

    /**
     * 订单标识（mo_）
     */
    public static String orderId() {
        return "mo_" + IdUtil.nanoId(RANDOM_LENGTH);
    }

    /**
     * 订单明细标识（moi_）
     */
    public static String orderItemId() {
        return "moi_" + IdUtil.nanoId(RANDOM_LENGTH);
    }

    /**
     * 订单操作留痕标识（mop_）
     */
    public static String operationId() {
        return "mop_" + IdUtil.nanoId(RANDOM_LENGTH);
    }

    /**
     * 类目标识（mc_）
     */
    public static String categoryId() {
        return "mc_" + IdUtil.nanoId(RANDOM_LENGTH);
    }

    /**
     * 推荐位标识（ms_）
     */
    public static String recommendSlotId() {
        return "ms_" + IdUtil.nanoId(RANDOM_LENGTH);
    }

    /**
     * 收货地址标识（ma_）
     */
    public static String addressId() {
        return "ma_" + IdUtil.nanoId(RANDOM_LENGTH);
    }
}
