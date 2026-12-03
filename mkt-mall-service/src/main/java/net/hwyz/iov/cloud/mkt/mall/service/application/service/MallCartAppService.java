package net.hwyz.iov.cloud.mkt.mall.service.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.hwyz.iov.cloud.mkt.mall.service.application.assembler.MallViewAssembler;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallCartItemCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallCartView;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.CartItemStatus;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
import net.hwyz.iov.cloud.mkt.mall.service.common.util.MallGuard;
import net.hwyz.iov.cloud.mkt.mall.service.common.util.MallIdGenerator;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallCartItem;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProduct;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProductImage;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallCartRepository;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallProductRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 商城购物车应用服务。
 * <p>
 * MKT-MALL-DSN-CR-001 §4：仅登录用户可用；同商品同用户合并数量；
 * 商品下架后条目仍可展示，但下单时由订单服务校验并拒绝。
 *
 * @author hwyz_leo
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallCartAppService {

    private final MallCartRepository cartRepository;
    private final MallProductRepository productRepository;
    private final Clock mallClock;

    /**
     * 当前用户购物车
     *
     * @param accountId CIAM 账号标识
     * @return 购物车视图
     */
    public MallCartView get(String accountId) {
        String userId = MallGuard.requireAccountId(accountId);
        return view(userId);
    }

    /**
     * 加购（同商品累加数量）
     *
     * @param accountId CIAM 账号标识
     * @param cmd       加购命令
     * @return 最新购物车
     */
    @Transactional(rollbackFor = Exception.class)
    public MallCartView add(String accountId, MallCartItemCmd cmd) {
        String userId = MallGuard.requireAccountId(accountId);
        String productId = MallGuard.requireText(cmd.getProductId(), "商品标识", 64);
        int quantity = MallGuard.requirePositive(cmd.getQuantity(), "数量");
        productRepository.findById(productId)
                .orElseThrow(() -> new MallException(MallErrorCode.MALL_CONTENT_NOT_FOUND,
                        "商品不存在: " + productId));
        Instant now = Instant.now(mallClock);
        int updated = cartRepository.increaseQuantity(userId, productId, quantity, userId, now);
        if (updated == 0) {
            MallCartItem item = MallCartItem.builder()
                    .cartItemId(MallIdGenerator.cartItemId())
                    .userId(userId)
                    .productId(productId)
                    .quantity(quantity)
                    .status(CartItemStatus.NORMAL)
                    .createBy(userId)
                    .createTime(now)
                    .modifyBy(userId)
                    .modifyTime(now)
                    .build();
            try {
                cartRepository.insert(item);
            } catch (DuplicateKeyException exception) {
                cartRepository.increaseQuantity(userId, productId, quantity, userId, now);
            }
        }
        log.info("购物车加购成功: userId={}, productId={}, quantity={}", userId, productId, quantity);
        return view(userId);
    }

    /**
     * 修改数量（绝对数量，校验归属）
     *
     * @param accountId  CIAM 账号标识
     * @param cartItemId 条目标识
     * @param quantity   数量
     * @return 最新购物车
     */
    @Transactional(rollbackFor = Exception.class)
    public MallCartView updateQuantity(String accountId, String cartItemId, Integer quantity) {
        String userId = MallGuard.requireAccountId(accountId);
        String itemId = MallGuard.requireText(cartItemId, "购物车条目标识", 64);
        int normalizedQuantity = MallGuard.requirePositive(quantity, "数量");
        Instant now = Instant.now(mallClock);
        if (cartRepository.updateQuantity(itemId, userId, normalizedQuantity, userId, now) == 0) {
            throw new MallException(MallErrorCode.MALL_CART_ITEM_NOT_FOUND,
                    "购物车条目不存在: " + itemId);
        }
        log.info("购物车数量修改成功: userId={}, itemId={}, quantity={}",
                userId, itemId, normalizedQuantity);
        return view(userId);
    }

    /**
     * 移除条目（校验归属）
     *
     * @param accountId  CIAM 账号标识
     * @param cartItemId 条目标识
     * @return 最新购物车
     */
    @Transactional(rollbackFor = Exception.class)
    public MallCartView remove(String accountId, String cartItemId) {
        String userId = MallGuard.requireAccountId(accountId);
        String itemId = MallGuard.requireText(cartItemId, "购物车条目标识", 64);
        if (cartRepository.delete(itemId, userId) == 0) {
            throw new MallException(MallErrorCode.MALL_CART_ITEM_NOT_FOUND,
                    "购物车条目不存在: " + itemId);
        }
        log.info("购物车条目移除成功: userId={}, itemId={}", userId, itemId);
        return view(userId);
    }

    private MallCartView view(String userId) {
        List<MallCartItem> items = cartRepository.findByUser(userId);
        Map<String, MallProduct> products = new LinkedHashMap<>();
        if (!items.isEmpty()) {
            List<String> productIds = items.stream().map(MallCartItem::getProductId)
                    .distinct().collect(Collectors.toList());
            products = productRepository.findByIds(productIds).stream()
                    .collect(Collectors.toMap(MallProduct::getProductId, product -> product,
                            (left, right) -> left, LinkedHashMap::new));
            if (!products.isEmpty()) {
                Map<String, List<MallProductImage>> images =
                        productRepository.findImagesByProductIds(products.keySet());
                products.values().forEach(product -> product.setImages(
                        images.getOrDefault(product.getProductId(), List.of())));
            }
        }
        return MallViewAssembler.toCartView(items, products);
    }
}
