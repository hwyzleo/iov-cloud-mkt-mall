package net.hwyz.iov.cloud.mkt.mall.service.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.OrderAction;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.OperationResult;

import java.time.Instant;

/**
 * 订单状态变更留痕。
 *
 * @author hwyz_leo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MallOrderOperation {

    private String operationId;

    private String orderId;

    private OrderAction action;

    private String operator;

    private Instant operatedAt;

    private OperationResult result;

    private String detail;
}
