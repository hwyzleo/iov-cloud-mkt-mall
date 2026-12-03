package net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import lombok.RequiredArgsConstructor;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallCartItem;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallCartRepository;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.converter.MallConverter;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.mapper.MallCartItemMapper;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.po.MallCartItemPo;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 商城购物车仓储实现。
 *
 * @author hwyz_leo
 */
@Repository
@RequiredArgsConstructor
public class MallCartRepositoryImpl implements MallCartRepository {

    private final MallCartItemMapper cartItemMapper;

    @Override
    public List<MallCartItem> findByUser(String userId) {
        return cartItemMapper.selectList(new QueryWrapper<MallCartItemPo>()
                        .eq("user_id", userId)
                        .orderByAsc("create_time").orderByAsc("id")).stream()
                .map(MallConverter::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<MallCartItem> findByIdAndUser(String cartItemId, String userId) {
        return Optional.ofNullable(cartItemMapper.selectOne(new QueryWrapper<MallCartItemPo>()
                        .eq("cart_item_id", cartItemId)
                        .eq("user_id", userId)))
                .map(MallConverter::toDomain);
    }

    @Override
    public Optional<MallCartItem> findByUserAndProduct(String userId, String productId) {
        return Optional.ofNullable(cartItemMapper.selectOne(new QueryWrapper<MallCartItemPo>()
                        .eq("user_id", userId)
                        .eq("product_id", productId)))
                .map(MallConverter::toDomain);
    }

    @Override
    public List<MallCartItem> findByIdsAndUser(String userId, Collection<String> cartItemIds) {
        if (cartItemIds == null || cartItemIds.isEmpty()) {
            return List.of();
        }
        return cartItemMapper.selectList(new QueryWrapper<MallCartItemPo>()
                        .eq("user_id", userId)
                        .in("cart_item_id", cartItemIds)).stream()
                .map(MallConverter::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void insert(MallCartItem item) {
        cartItemMapper.insert(MallConverter.fromDomain(item));
    }

    @Override
    public int increaseQuantity(String userId, String productId, int quantity, String operator, Instant now) {
        UpdateWrapper<MallCartItemPo> wrapper = new UpdateWrapper<>();
        wrapper.eq("user_id", userId)
                .eq("product_id", productId)
                .setSql("quantity = quantity + " + quantity)
                .set("modify_by", operator)
                .set("modify_time", now);
        return cartItemMapper.update(null, wrapper);
    }

    @Override
    public int updateQuantity(String cartItemId, String userId, int quantity, String operator, Instant now) {
        UpdateWrapper<MallCartItemPo> wrapper = new UpdateWrapper<>();
        wrapper.eq("cart_item_id", cartItemId)
                .eq("user_id", userId)
                .set("quantity", quantity)
                .set("modify_by", operator)
                .set("modify_time", now);
        return cartItemMapper.update(null, wrapper);
    }

    @Override
    public int delete(String cartItemId, String userId) {
        return cartItemMapper.delete(new QueryWrapper<MallCartItemPo>()
                .eq("cart_item_id", cartItemId)
                .eq("user_id", userId));
    }

    @Override
    public int deleteByIds(String userId, Collection<String> cartItemIds) {
        if (cartItemIds == null || cartItemIds.isEmpty()) {
            return 0;
        }
        return cartItemMapper.delete(new QueryWrapper<MallCartItemPo>()
                .eq("user_id", userId)
                .in("cart_item_id", cartItemIds));
    }
}
