package net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProductCategory;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallProductCategoryRepository;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.converter.MallConverter;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.mapper.MallProductCategoryMapper;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.po.MallProductCategoryPo;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 商品类目归属仓储实现。
 *
 * @author hwyz_leo
 */
@Repository
@RequiredArgsConstructor
public class MallProductCategoryRepositoryImpl implements MallProductCategoryRepository {

    private final MallProductCategoryMapper productCategoryMapper;

    @Override
    public Optional<MallProductCategory> findByProductId(String productId) {
        return Optional.ofNullable(productCategoryMapper.selectOne(new QueryWrapper<MallProductCategoryPo>()
                        .eq("product_id", productId)))
                .map(MallConverter::toDomain);
    }

    @Override
    public Map<String, MallProductCategory> findByProductIds(Collection<String> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            return Map.of();
        }
        Map<String, MallProductCategory> result = new LinkedHashMap<>();
        for (MallProductCategoryPo po : productCategoryMapper.selectList(
                new QueryWrapper<MallProductCategoryPo>().in("product_id", productIds))) {
            result.put(po.getProductId(), MallConverter.toDomain(po));
        }
        return result;
    }

    @Override
    public void replace(String productId, String categoryId, String operator, Instant now) {
        productCategoryMapper.delete(new QueryWrapper<MallProductCategoryPo>()
                .eq("product_id", productId));
        MallProductCategory entity = MallProductCategory.builder()
                .productId(productId)
                .categoryId(categoryId)
                .createBy(operator)
                .createTime(now)
                .modifyBy(operator)
                .modifyTime(now)
                .build();
        productCategoryMapper.insert(MallConverter.fromDomain(entity));
    }
}
