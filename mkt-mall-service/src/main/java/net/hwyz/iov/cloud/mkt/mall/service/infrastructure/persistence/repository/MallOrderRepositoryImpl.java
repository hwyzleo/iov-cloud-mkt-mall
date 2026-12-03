package net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.OrderStatus;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallOrder;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallOrderItem;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallOrderSearchCriteria;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallPage;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallOrderRepository;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.converter.MallConverter;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.mapper.MallOrderItemMapper;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.mapper.MallOrderMapper;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.po.MallOrderItemPo;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.po.MallOrderPo;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 商城订单仓储实现。
 *
 * @author hwyz_leo
 */
@Repository
@RequiredArgsConstructor
public class MallOrderRepositoryImpl implements MallOrderRepository {

    private final MallOrderMapper orderMapper;
    private final MallOrderItemMapper orderItemMapper;

    @Override
    public void insert(MallOrder order) {
        orderMapper.insert(MallConverter.fromDomain(order));
    }

    @Override
    public void insertItems(List<MallOrderItem> items, String operator, Instant now) {
        for (MallOrderItem item : items) {
            orderItemMapper.insert(MallConverter.fromDomain(item, operator, now));
        }
    }

    @Override
    public Optional<MallOrder> findById(String orderId) {
        return Optional.ofNullable(orderMapper.selectOne(new QueryWrapper<MallOrderPo>()
                        .eq("order_id", orderId)))
                .map(MallConverter::toDomain);
    }

    @Override
    public Optional<MallOrder> findByIdAndUser(String orderId, String userId) {
        return Optional.ofNullable(orderMapper.selectOne(new QueryWrapper<MallOrderPo>()
                        .eq("order_id", orderId)
                        .eq("user_id", userId)))
                .map(MallConverter::toDomain);
    }

    @Override
    public List<MallOrderItem> findItems(String orderId) {
        return orderItemMapper.selectList(new QueryWrapper<MallOrderItemPo>()
                        .eq("order_id", orderId)
                        .orderByAsc("id")).stream()
                .map(MallConverter::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, List<MallOrderItem>> findItemsByOrderIds(Collection<String> orderIds) {
        if (orderIds == null || orderIds.isEmpty()) {
            return Map.of();
        }
        Map<String, List<MallOrderItem>> result = new LinkedHashMap<>();
        for (MallOrderItemPo po : orderItemMapper.selectList(new QueryWrapper<MallOrderItemPo>()
                .in("order_id", orderIds)
                .orderByAsc("id"))) {
            result.computeIfAbsent(po.getOrderId(), key -> new ArrayList<>())
                    .add(MallConverter.toDomain(po));
        }
        return result;
    }

    @Override
    public MallPage<MallOrder> searchByUser(String userId, int page, int size) {
        Page<MallOrderPo> queryPage = new Page<>(page, size);
        Page<MallOrderPo> result = orderMapper.selectPage(queryPage, new QueryWrapper<MallOrderPo>()
                .eq("user_id", userId)
                .orderByDesc("create_time").orderByDesc("id"));
        return toPage(result, page, size);
    }

    @Override
    public MallPage<MallOrder> search(MallOrderSearchCriteria criteria) {
        Page<MallOrderPo> queryPage = new Page<>(criteria.getPage(), criteria.getSize());
        QueryWrapper<MallOrderPo> wrapper = new QueryWrapper<>();
        if (criteria.getStatus() != null) {
            wrapper.eq("status", criteria.getStatus().name());
        }
        if (StringUtils.hasText(criteria.getOrderNo())) {
            wrapper.like("order_no", criteria.getOrderNo().trim());
        }
        wrapper.orderByDesc("create_time").orderByDesc("id");
        Page<MallOrderPo> result = orderMapper.selectPage(queryPage, wrapper);
        return toPage(result, criteria.getPage(), criteria.getSize());
    }

    @Override
    public boolean existsByOrderNo(String orderNo) {
        Long count = orderMapper.selectCount(new QueryWrapper<MallOrderPo>().eq("order_no", orderNo));
        return count != null && count > 0;
    }

    @Override
    public int transition(String orderId, OrderStatus from, OrderStatus target, Instant paidAt,
                          Instant finishedAt, Instant cancelledAt, String operator, Instant now) {
        UpdateWrapper<MallOrderPo> wrapper = new UpdateWrapper<>();
        wrapper.eq("order_id", orderId)
                .eq("status", from.name())
                .set("status", target.name())
                .set("modify_by", operator)
                .set("modify_time", now);
        if (paidAt != null) {
            wrapper.set("paid_at", paidAt);
        }
        if (finishedAt != null) {
            wrapper.set("finished_at", finishedAt);
        }
        if (cancelledAt != null) {
            wrapper.set("cancelled_at", cancelledAt);
        }
        return orderMapper.update(null, wrapper);
    }

    private MallPage<MallOrder> toPage(Page<MallOrderPo> result, int page, int size) {
        return MallPage.<MallOrder>builder()
                .items(result.getRecords().stream().map(MallConverter::toDomain).collect(Collectors.toList()))
                .total(result.getTotal())
                .page(page)
                .size(size)
                .build();
    }
}
