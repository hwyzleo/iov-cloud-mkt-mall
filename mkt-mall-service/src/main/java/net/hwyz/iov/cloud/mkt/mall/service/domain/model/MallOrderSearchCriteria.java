package net.hwyz.iov.cloud.mkt.mall.service.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.OrderStatus;

/**
 * 管理端订单检索条件。
 *
 * @author hwyz_leo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MallOrderSearchCriteria {

    private OrderStatus status;

    private String orderNo;

    private int page;

    private int size;
}
