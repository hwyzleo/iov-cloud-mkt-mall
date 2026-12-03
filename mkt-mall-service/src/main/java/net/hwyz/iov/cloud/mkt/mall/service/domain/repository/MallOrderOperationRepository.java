package net.hwyz.iov.cloud.mkt.mall.service.domain.repository;

import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallOrderOperation;

/**
 * 订单状态变更留痕仓储。
 *
 * @author hwyz_leo
 */
public interface MallOrderOperationRepository {

    /**
     * 新增留痕
     *
     * @param operation 留痕
     */
    void insert(MallOrderOperation operation);
}
