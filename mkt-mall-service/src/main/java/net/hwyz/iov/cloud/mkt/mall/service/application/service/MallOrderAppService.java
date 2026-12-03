package net.hwyz.iov.cloud.mkt.mall.service.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.hwyz.iov.cloud.mkt.mall.service.application.assembler.MallViewAssembler;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallCreateOrderCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallOrderStatusCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallOrderView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallPageView;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.OperationResult;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.OrderAction;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.OrderStatus;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
import net.hwyz.iov.cloud.mkt.mall.service.common.util.MallGuard;
import net.hwyz.iov.cloud.mkt.mall.service.common.util.MallIdGenerator;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallOrder;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallOrderItem;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallOrderOperation;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallOrderSearchCriteria;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallAddress;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallPage;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallAddressRepository;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallOrderOperationRepository;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallOrderRepository;
import net.hwyz.iov.cloud.mkt.mall.service.domain.service.MallOrderNumberGenerator;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.config.MallProperties;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 商城订单应用服务（下单、模拟支付、取消、完成、查询）。
 *
 * @author hwyz_leo
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallOrderAppService {

    private static final int ORDER_NO_MAX_ATTEMPTS = 5;

    private final MallOrderRepository orderRepository;
    private final MallOrderOperationRepository operationRepository;
    private final MallAddressRepository addressRepository;
    private final MallOrderNumberGenerator orderNumberGenerator;
    private final MallOrderTxService orderTxService;
    private final MallProperties properties;
    private final Clock mallClock;

    /**
     * 由勾选购物车条目下单
     *
     * @param accountId CIAM 账号标识
     * @param cmd       下单命令
     * @return 订单详情
     */
    public MallOrderView create(String accountId, MallCreateOrderCmd cmd) {
        String userId = MallGuard.requireAccountId(accountId);
        Set<String> itemIds = MallGuard.requireDistinctIds(cmd.getItemIds(), "购物车条目", 100);
        MallAddress address = resolveAddress(userId, cmd.getAddressId());
        Instant now = Instant.now(mallClock);
        for (int attempt = 1; attempt <= ORDER_NO_MAX_ATTEMPTS; attempt++) {
            String orderNo = orderNumberGenerator.generate(now);
            if (orderRepository.existsByOrderNo(orderNo)) {
                continue;
            }
            try {
                MallOrder order = orderTxService.create(userId, orderNo, itemIds, userId, now, address);
                return MallViewAssembler.toOrderView(order, order.getItems());
            } catch (DuplicateKeyException exception) {
                log.warn("订单号冲突，重试生成: attempt={}, orderNo={}", attempt, orderNo);
            }
        }
        throw new MallException(MallErrorCode.MALL_ORDER_NO_GENERATION_FAILED,
                "订单号生成重试 " + ORDER_NO_MAX_ATTEMPTS + " 次仍冲突");
    }

    /**
     * 模拟支付（仅待支付 → 已支付）
     *
     * @param accountId CIAM 账号标识
     * @param orderId   订单标识
     * @return 订单详情
     */
    @Transactional(rollbackFor = Exception.class)
    public MallOrderView pay(String accountId, String orderId) {
        String userId = MallGuard.requireAccountId(accountId);
        return transition(userId, orderId, OrderStatus.PAID, OrderAction.PAY);
    }

    /**
     * 取消（仅待支付 → 已取消）
     *
     * @param accountId CIAM 账号标识
     * @param orderId   订单标识
     * @return 订单详情
     */
    @Transactional(rollbackFor = Exception.class)
    public MallOrderView cancel(String accountId, String orderId) {
        String userId = MallGuard.requireAccountId(accountId);
        return transition(userId, orderId, OrderStatus.CANCELLED, OrderAction.CANCEL);
    }

    /**
     * 我的订单分页（物理分页，创建时间倒序）
     *
     * @param accountId CIAM 账号标识
     * @param page      页码（从 0 开始）
     * @param size      页大小
     * @return 订单分页
     */
    public MallPageView<MallOrderView> list(String accountId, Integer page, Integer size) {
        String userId = MallGuard.requireAccountId(accountId);
        int[] normalized = MallGuard.requirePage(page, size,
                properties.getPageSizeDefault(), properties.getPageSizeMax());
        MallPage<MallOrder> result = orderRepository.searchByUser(userId, normalized[0], normalized[1]);
        List<String> orderIds = result.getItems().stream().map(MallOrder::getOrderId).toList();
        Map<String, List<MallOrderItem>> items = orderRepository.findItemsByOrderIds(orderIds);
        return MallPageView.of(result.getItems(), result.getTotal(), result.getPage(), result.getSize(),
                order -> MallViewAssembler.toOrderView(order,
                        items.getOrDefault(order.getOrderId(), List.of())));
    }

    /**
     * 我的订单详情（仅本人）
     *
     * @param accountId CIAM 账号标识
     * @param orderId   订单标识
     * @return 订单详情
     */
    public MallOrderView get(String accountId, String orderId) {
        String userId = MallGuard.requireAccountId(accountId);
        String id = MallGuard.requireText(orderId, "订单标识", 64);
        MallOrder order = orderRepository.findByIdAndUser(id, userId)
                .orElseThrow(() -> new MallException(MallErrorCode.MALL_ORDER_NOT_FOUND,
                        "订单不存在: " + id));
        return MallViewAssembler.toOrderView(order, orderRepository.findItems(id));
    }

    /**
     * 管理端订单分页
     *
     * @param status  订单状态（可选）
     * @param orderNo 订单号（可选，模糊）
     * @param page    页码（从 0 开始）
     * @param size    页大小
     * @return 订单分页
     */
    public MallPageView<MallOrderView> adminSearch(String status, String orderNo, Integer page, Integer size) {
        int[] normalized = MallGuard.requirePage(page, size,
                properties.getPageSizeDefault(), properties.getPageSizeMax());
        MallOrderSearchCriteria criteria = MallOrderSearchCriteria.builder()
                .status(parseOptionalStatus(status))
                .orderNo(MallGuard.optionalText(orderNo, "订单号", 32))
                .page(normalized[0])
                .size(normalized[1])
                .build();
        MallPage<MallOrder> result = orderRepository.search(criteria);
        List<String> orderIds = result.getItems().stream().map(MallOrder::getOrderId).toList();
        Map<String, List<MallOrderItem>> items = orderRepository.findItemsByOrderIds(orderIds);
        return MallPageView.of(result.getItems(), result.getTotal(), result.getPage(), result.getSize(),
                order -> MallViewAssembler.toOrderView(order,
                        items.getOrDefault(order.getOrderId(), List.of())));
    }

    /**
     * 管理端订单详情
     *
     * @param orderId 订单标识
     * @return 订单详情
     */
    public MallOrderView adminGet(String orderId) {
        String id = MallGuard.requireText(orderId, "订单标识", 64);
        MallOrder order = orderRepository.findById(id)
                .orElseThrow(() -> new MallException(MallErrorCode.MALL_ORDER_NOT_FOUND,
                        "订单不存在: " + id));
        return MallViewAssembler.toOrderView(order, orderRepository.findItems(id));
    }

    /**
     * 管理端修改订单状态（严格状态机）
     *
     * @param cmd 命令
     * @return 订单详情
     */
    @Transactional(rollbackFor = Exception.class)
    public MallOrderView adminChangeStatus(MallOrderStatusCmd cmd) {
        String operator = MallGuard.requireOperator(cmd.getOperator());
        String id = MallGuard.requireText(cmd.getOrderId(), "订单标识", 64);
        OrderStatus target = parseRequiredStatus(cmd.getStatus());
        OrderAction action = actionOf(target);
        MallOrder order = orderRepository.findById(id)
                .orElseThrow(() -> new MallException(MallErrorCode.MALL_ORDER_NOT_FOUND,
                        "订单不存在: " + id));
        if (!MallOrder.isTransitionAllowed(order.getStatus(), target)) {
            throw new MallException(MallErrorCode.MALL_ORDER_STATE_CONFLICT,
                    "订单状态不允许从 " + order.getStatus() + " 变更为 " + target);
        }
        Instant now = Instant.now(mallClock);
        int updated = orderRepository.transition(id, order.getStatus(), target,
                target == OrderStatus.PAID ? now : null,
                target == OrderStatus.FINISHED ? now : null,
                target == OrderStatus.CANCELLED ? now : null, operator, now);
        if (updated == 0) {
            throw new MallException(MallErrorCode.MALL_ORDER_STATE_CONFLICT, "订单状态已被并发修改");
        }
        operationRepository.insert(MallOrderOperation.builder()
                .operationId(MallIdGenerator.operationId())
                .orderId(id)
                .action(action)
                .operator(operator)
                .operatedAt(now)
                .result(OperationResult.SUCCESS)
                .detail("from=" + order.getStatus() + ",to=" + target)
                .build());
        log.info("管理端订单状态修改成功: orderId={}, from={}, to={}, operator={}",
                id, order.getStatus(), target, operator);
        return adminGet(id);
    }

    private MallOrderView transition(String userId, String orderId, OrderStatus target, OrderAction action) {
        String id = MallGuard.requireText(orderId, "订单标识", 64);
        MallOrder order = orderRepository.findByIdAndUser(id, userId)
                .orElseThrow(() -> new MallException(MallErrorCode.MALL_ORDER_NOT_FOUND,
                        "订单不存在: " + id));
        if (!MallOrder.isTransitionAllowed(order.getStatus(), target)) {
            throw new MallException(MallErrorCode.MALL_ORDER_STATE_CONFLICT,
                    "订单状态不允许从 " + order.getStatus() + " 变更为 " + target);
        }
        Instant now = Instant.now(mallClock);
        int updated = orderRepository.transition(id, order.getStatus(), target,
                target == OrderStatus.PAID ? now : null,
                target == OrderStatus.FINISHED ? now : null,
                target == OrderStatus.CANCELLED ? now : null, userId, now);
        if (updated == 0) {
            throw new MallException(MallErrorCode.MALL_ORDER_STATE_CONFLICT, "订单状态已被并发修改");
        }
        operationRepository.insert(MallOrderOperation.builder()
                .operationId(MallIdGenerator.operationId())
                .orderId(id)
                .action(action)
                .operator(userId)
                .operatedAt(now)
                .result(OperationResult.SUCCESS)
                .detail("from=" + order.getStatus() + ",to=" + target)
                .build());
        log.info("订单状态迁移成功: orderId={}, from={}, to={}, userId={}",
                id, order.getStatus(), target, userId);
        return MallViewAssembler.toOrderView(
                order.transitionTo(target, userId, now), orderRepository.findItems(id));
    }

    /**
     * 解析并校验下单收货地址（可缺失；携带时必须归属当前用户）
     *
     * @param userId    CIAM 账号标识
     * @param addressId 地址标识（可选）
     * @return 地址；未携带返回 null
     */
    private MallAddress resolveAddress(String userId, String addressId) {
        String id = MallGuard.optionalText(addressId, "地址标识", 64);
        if (id == null) {
            return null;
        }
        return addressRepository.findByIdAndUser(id, userId)
                .orElseThrow(() -> new MallException(MallErrorCode.MALL_ADDRESS_NOT_FOUND,
                        "地址不存在: " + id));
    }

    private OrderAction actionOf(OrderStatus target) {
        return switch (target) {
            case PAID -> OrderAction.PAY;
            case CANCELLED -> OrderAction.CANCEL;
            case FINISHED -> OrderAction.FINISH;
            case PENDING_PAYMENT -> throw new MallException(MallErrorCode.MALL_ORDER_STATE_CONFLICT,
                    "不允许将订单改回待支付");
        };
    }

    private OrderStatus parseRequiredStatus(String status) {
        OrderStatus parsed = parseOptionalStatus(status);
        if (parsed == null) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, "订单状态不能为空");
        }
        return parsed;
    }

    private OrderStatus parseOptionalStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            return null;
        }
        try {
            return OrderStatus.valueOf(status.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                    "订单状态仅允许 PENDING_PAYMENT / PAID / FINISHED / CANCELLED");
        }
    }
}
