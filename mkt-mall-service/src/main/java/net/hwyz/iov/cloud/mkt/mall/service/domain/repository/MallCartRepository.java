package net.hwyz.iov.cloud.mkt.mall.service.domain.repository;

import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallCartItem;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * 商城购物车仓储。
 *
 * @author hwyz_leo
 */
public interface MallCartRepository {

    /**
     * 用户购物车条目（按创建时间）
     *
     * @param userId 用户标识
     * @return 条目列表
     */
    List<MallCartItem> findByUser(String userId);

    /**
     * 按条目与用户查询
     *
     * @param cartItemId 条目标识
     * @param userId     用户标识
     * @return 条目
     */
    Optional<MallCartItem> findByIdAndUser(String cartItemId, String userId);

    /**
     * 按用户与商品查询
     *
     * @param userId    用户标识
     * @param productId 商品标识
     * @return 条目
     */
    Optional<MallCartItem> findByUserAndProduct(String userId, String productId);

    /**
     * 批量按条目与用户查询
     *
     * @param userId      用户标识
     * @param cartItemIds 条目标识集合
     * @return 条目列表
     */
    List<MallCartItem> findByIdsAndUser(String userId, Collection<String> cartItemIds);

    /**
     * 新增条目
     *
     * @param item 条目
     */
    void insert(MallCartItem item);

    /**
     * 累加数量（同用户同商品）
     *
     * @param userId    用户标识
     * @param productId 商品标识
     * @param quantity  增量
     * @param operator  操作人
     * @param now       服务端时间
     * @return 影响行数
     */
    int increaseQuantity(String userId, String productId, int quantity, String operator, Instant now);

    /**
     * 修改数量（绝对数量，校验归属）
     *
     * @param cartItemId 条目标识
     * @param userId     用户标识
     * @param quantity   数量
     * @param operator   操作人
     * @param now        服务端时间
     * @return 影响行数
     */
    int updateQuantity(String cartItemId, String userId, int quantity, String operator, Instant now);

    /**
     * 删除条目（校验归属）
     *
     * @param cartItemId 条目标识
     * @param userId     用户标识
     * @return 影响行数
     */
    int delete(String cartItemId, String userId);

    /**
     * 批量删除条目（校验归属）
     *
     * @param userId      用户标识
     * @param cartItemIds 条目标识集合
     * @return 影响行数
     */
    int deleteByIds(String userId, Collection<String> cartItemIds);
}
