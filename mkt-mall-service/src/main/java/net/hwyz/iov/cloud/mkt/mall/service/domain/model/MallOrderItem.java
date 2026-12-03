package net.hwyz.iov.cloud.mkt.mall.service.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 订单明细（下单时商品快照）。
 *
 * @author hwyz_leo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MallOrderItem {

    private String orderItemId;

    private String orderId;

    private String productId;

    private String title;

    private Long price;

    private Integer quantity;

    private Long amount;
}
