package net.hwyz.iov.cloud.mkt.mall.service.common.enums;

/**
 * 手机端商品列表排序方式（MKT-MALL-DSN-CR-002 §2）。
 *
 * @author hwyz_leo
 */
public enum MallProductSort {

    /**
     * 默认：按商品 sort_no 升序
     */
    SORT_NO,

    /**
     * 价格升序
     */
    PRICE_ASC,

    /**
     * 价格降序
     */
    PRICE_DESC
}
