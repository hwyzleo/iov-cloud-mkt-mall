package net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.repository;

import lombok.RequiredArgsConstructor;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallOrderOperation;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallOrderOperationRepository;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.converter.MallConverter;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.mapper.MallOrderOperationMapper;
import org.springframework.stereotype.Repository;

/**
 * 订单状态变更留痕仓储实现。
 *
 * @author hwyz_leo
 */
@Repository
@RequiredArgsConstructor
public class MallOrderOperationRepositoryImpl implements MallOrderOperationRepository {

    private final MallOrderOperationMapper operationMapper;

    @Override
    public void insert(MallOrderOperation operation) {
        operationMapper.insert(MallConverter.fromDomain(operation));
    }
}
