package net.hwyz.iov.cloud.mkt.mall.service.domain.repository;

import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallOrder;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallOrderItem;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallOrderSearchCriteria;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallPage;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.OrderStatus;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 商城订单仓储。
 *
 * @author hwyz_leo
 */
public interface MallOrderRepository {

    /**
     * 新增订单
     *
     * @param order 订单
     */
    void insert(MallOrder order);

    /**
     * 批量新增订单明细
     *
     * @param items    明细
     * @param operator 操作人
     * @param now      服务端时间
     */
    void insertItems(List<MallOrderItem> items, String operator, Instant now);

    /**
     * 按订单标识查询
     *
     * @param orderId 订单标识
     * @return 订单
     */
    Optional<MallOrder> findById(String orderId);

    /**
     * 按订单标识与用户查询
     *
     * @param orderId 订单标识
     * @param userId  用户标识
     * @return 订单
     */
    Optional<MallOrder> findByIdAndUser(String orderId, String userId);

    /**
     * 订单明细
     *
     * @param orderId 订单标识
     * @return 明细列表
     */
    List<MallOrderItem> findItems(String orderId);

    /**
     * 批量查询订单明细
     *
     * @param orderIds 订单标识集合
     * @return 订单标识 → 明细列表
     */
    Map<String, List<MallOrderItem>> findItemsByOrderIds(Collection<String> orderIds);

    /**
     * 用户订单分页（按创建时间倒序）
     *
     * @param userId 用户标识
     * @param page   页码（从 0 开始）
     * @param size   页大小
     * @return 分页结果
     */
    MallPage<MallOrder> searchByUser(String userId, int page, int size);

    /**
     * 管理端订单分页（按创建时间倒序）
     *
     * @param criteria 检索条件
     * @return 分页结果
     */
    MallPage<MallOrder> search(MallOrderSearchCriteria criteria);

    /**
     * 订单号是否已存在
     *
     * @param orderNo 订单号
     * @return 是否存在
     */
    boolean existsByOrderNo(String orderNo);

    /**
     * 条件状态迁移（仅当当前状态匹配时更新）
     *
     * @param orderId    订单标识
     * @param from       期望当前状态
     * @param target     目标状态
     * @param paidAt     支付时间（可为空）
     * @param finishedAt 完成时间（可为空）
     * @param cancelledAt 取消时间（可为空）
     * @param operator   操作人
     * @param now        服务端时间
     * @return 影响行数
     */
    int transition(String orderId, OrderStatus from, OrderStatus target, Instant paidAt,
                   Instant finishedAt, Instant cancelledAt, String operator, Instant now);
}
