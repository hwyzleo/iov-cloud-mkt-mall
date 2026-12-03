package net.hwyz.iov.cloud.mkt.mall.service.common.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.hwyz.iov.cloud.framework.common.exception.ErrorCode;

/**
 * MKT-MALL 商城子域错误码（MALL 106000 错误码段）。
 * <p>
 * MKT-MALL-DSN-CR-001：数字码 106001～106010 与语义一一对应；
 * MKT-MALL-DSN-CR-002：新增 106011 类目不可见、106012 地址不存在、106013 地址状态冲突；
 * 认证/授权失败复用平台统一认证错误码，不在本枚举占号。
 *
 * @author hwyz_leo
 */
@Getter
@AllArgsConstructor
public enum MallErrorCode implements ErrorCode {

    /**
     * 参数、图片、富文本、跳转目标、分页或时间范围非法
     */
    MALL_INVALID_ARGUMENT("106001", "商城参数校验失败"),

    /**
     * 内容不存在或手机端不可见（频道/轮播/专题/商品）
     */
    MALL_CONTENT_NOT_FOUND("106002", "商城内容不存在或不可见"),

    /**
     * 购物车条目不存在或不属于当前用户
     */
    MALL_CART_ITEM_NOT_FOUND("106003", "购物车条目不存在"),

    /**
     * 订单不存在或不属于当前用户
     */
    MALL_ORDER_NOT_FOUND("106004", "订单不存在"),

    /**
     * 下单时商品已下架
     */
    MALL_PRODUCT_OFF_SALE("106005", "商品已下架，无法下单"),

    /**
     * 订单状态机不允许该迁移或已被并发修改
     */
    MALL_ORDER_STATE_CONFLICT("106006", "订单状态不允许该操作"),

    /**
     * 商品乐观锁冲突
     */
    MALL_VERSION_CONFLICT("106007", "商城内容版本冲突"),

    /**
     * 购物车/订单接口缺少登录身份
     */
    MALL_UNAUTHENTICATED("106008", "请先登录"),

    /**
     * 订单号生成重试耗尽
     */
    MALL_ORDER_NO_GENERATION_FAILED("106009", "订单号生成失败，请重试"),

    /**
     * 数据源或外部素材服务暂不可用，不返回部分数据
     */
    MALL_TEMPORARILY_UNAVAILABLE("106010", "商城服务暂不可用"),

    /**
     * 类目不存在、停用或下架不可见
     */
    MALL_CATEGORY_NOT_FOUND("106011", "类目不存在或不可见"),

    /**
     * 地址不存在或不属于当前用户（越权统一 404，不泄露他人地址）
     */
    MALL_ADDRESS_NOT_FOUND("106012", "收货地址不存在"),

    /**
     * 删除默认地址重设冲突、设默认目标状态非法等并发/状态冲突
     */
    MALL_ADDRESS_CONFLICT("106013", "收货地址状态冲突");

    private final String code;
    private final String message;
}
