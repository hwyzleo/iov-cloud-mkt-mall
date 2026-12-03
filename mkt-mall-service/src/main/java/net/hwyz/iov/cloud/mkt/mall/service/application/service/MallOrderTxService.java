package net.hwyz.iov.cloud.mkt.mall.service.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.OperationResult;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.OrderAction;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.OrderStatus;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
import net.hwyz.iov.cloud.mkt.mall.service.common.util.MallIdGenerator;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallCartItem;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallAddress;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallOrder;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallOrderItem;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallOrderOperation;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProduct;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallCartRepository;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallOrderOperationRepository;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallOrderRepository;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 下单事务服务。
 * <p>
 * MKT-MALL-DSN-CR-001 §5.1：校验商品上架、创建订单 + 明细、清空对应购物车条目，
 * 任一失败整体回滚；金额使用下单时商品价格快照。
 *
 * @author hwyz_leo
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallOrderTxService {

    private final MallCartRepository cartRepository;
    private final MallProductRepository productRepository;
    private final MallOrderRepository orderRepository;
    private final MallOrderOperationRepository operationRepository;

    /**
     * 由勾选购物车条目创建订单（单次事务）
     *
     * @param userId   CIAM 账号标识
     * @param orderNo  已生成的订单号
     * @param itemIds  勾选的购物车条目标识
     * @param operator 操作人
     * @param now      服务端时间
     * @param address  收货地址（可选；下单时快照）
     * @return 已创建订单（含明细）
     */
    @Transactional(rollbackFor = Exception.class)
    public MallOrder create(String userId, String orderNo, Collection<String> itemIds,
                            String operator, Instant now, MallAddress address) {
        List<MallCartItem> cartItems = cartRepository.findByIdsAndUser(userId, itemIds);
        if (cartItems.size() != itemIds.size()) {
            throw new MallException(MallErrorCode.MALL_CART_ITEM_NOT_FOUND,
                    "勾选的购物车条目不存在或不属于当前用户");
        }
        Map<String, MallProduct> products = loadProducts(cartItems);
        String orderId = MallIdGenerator.orderId();
        List<MallOrderItem> orderItems = new ArrayList<>();
        long totalAmount = 0L;
        for (MallCartItem cartItem : cartItems) {
            MallProduct product = products.get(cartItem.getProductId());
            if (product == null || !product.onSale()) {
                throw new MallException(MallErrorCode.MALL_PRODUCT_OFF_SALE,
                        "商品已下架，无法下单: " + cartItem.getProductId());
            }
            long amount;
            try {
                amount = Math.multiplyExact(product.getPrice(), (long) cartItem.getQuantity());
                totalAmount = Math.addExact(totalAmount, amount);
            } catch (ArithmeticException exception) {
                throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, "订单金额超出允许范围", exception);
            }
            orderItems.add(MallOrderItem.builder()
                    .orderItemId(MallIdGenerator.orderItemId())
                    .orderId(orderId)
                    .productId(product.getProductId())
                    .title(product.getTitle())
                    .price(product.getPrice())
                    .quantity(cartItem.getQuantity())
                    .amount(amount)
                    .build());
        }
        MallOrder order = MallOrder.builder()
                .orderId(orderId)
                .orderNo(orderNo)
                .userId(userId)
                .totalAmount(totalAmount)
                .status(OrderStatus.PENDING_PAYMENT)
                .receiverName(address == null ? null : address.getReceiverName())
                .receiverPhone(address == null ? null : address.getPhone())
                .receiverAddress(address == null ? null : address.fullAddress())
                .addressSourceId(address == null ? null : address.getAddressId())
                .createBy(operator)
                .createTime(now)
                .modifyBy(operator)
                .modifyTime(now)
                .build();
        orderRepository.insert(order);
        orderRepository.insertItems(orderItems, operator, now);
        cartRepository.deleteByIds(userId, itemIds);
        operationRepository.insert(MallOrderOperation.builder()
                .operationId(MallIdGenerator.operationId())
                .orderId(orderId)
                .action(OrderAction.CREATE)
                .operator(operator)
                .operatedAt(now)
                .result(OperationResult.SUCCESS)
                .detail("items=" + orderItems.size())
                .build());
        log.info("订单创建成功: orderId={}, orderNo={}, userId={}, amount={}, items={}",
                orderId, orderNo, userId, totalAmount, orderItems.size());
        return order.toBuilder().items(orderItems).build();
    }

    private Map<String, MallProduct> loadProducts(List<MallCartItem> cartItems) {
        Set<String> productIds = new java.util.LinkedHashSet<>();
        for (MallCartItem cartItem : cartItems) {
            productIds.add(cartItem.getProductId());
        }
        Map<String, MallProduct> products = new LinkedHashMap<>();
        for (MallProduct product : productRepository.findByIds(productIds)) {
            products.put(product.getProductId(), product);
        }
        return products;
    }
}
