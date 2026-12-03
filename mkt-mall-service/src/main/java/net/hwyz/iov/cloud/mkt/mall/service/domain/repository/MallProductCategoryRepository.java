package net.hwyz.iov.cloud.mkt.mall.service.domain.repository;

import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProductCategory;

import java.time.Instant;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;

/**
 * 商品类目归属仓储。
 *
 * @author hwyz_leo
 */
public interface MallProductCategoryRepository {

    /**
     * 商品当前类目归属
     *
     * @param productId 商品业务标识
     * @return 类目归属
     */
    Optional<MallProductCategory> findByProductId(String productId);

    /**
     * 批量查询商品类目归属
     *
     * @param productIds 商品业务标识集合
     * @return 商品标识 → 类目归属
     */
    Map<String, MallProductCategory> findByProductIds(Collection<String> productIds);

    /**
     * 替换商品类目归属（唯一末级类目）
     *
     * @param productId  商品业务标识
     * @param categoryId 类目标识
     * @param operator   操作人
     * @param now        服务端时间
     */
    void replace(String productId, String categoryId, String operator, Instant now);
}
