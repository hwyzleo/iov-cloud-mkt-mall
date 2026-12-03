package net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.MallProductSort;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ProductStatus;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallPage;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProduct;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProductDetail;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProductImage;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProductSearchCriteria;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallProductRepository;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.converter.MallConverter;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.mapper.MallProductDetailMapper;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.mapper.MallProductImageMapper;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.mapper.MallProductMapper;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.po.MallProductDetailPo;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.po.MallProductImagePo;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.po.MallProductPo;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * 商城商品仓储实现。
 *
 * @author hwyz_leo
 */
@Repository
@RequiredArgsConstructor
public class MallProductRepositoryImpl implements MallProductRepository {

    private final MallProductMapper productMapper;
    private final MallProductImageMapper productImageMapper;
    private final MallProductDetailMapper productDetailMapper;

    @Override
    public Optional<MallProduct> findById(String productId) {
        return Optional.ofNullable(productMapper.selectOne(new QueryWrapper<MallProductPo>()
                        .eq("product_id", productId)))
                .map(MallConverter::toDomain);
    }

    @Override
    public List<MallProduct> findByIds(Collection<String> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            return List.of();
        }
        return productMapper.selectList(new QueryWrapper<MallProductPo>()
                        .in("product_id", productIds)).stream()
                .map(MallConverter::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<MallProduct> findOnSaleByIds(Collection<String> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            return List.of();
        }
        return productMapper.selectList(new QueryWrapper<MallProductPo>()
                        .in("product_id", productIds)
                        .eq("status", ProductStatus.ON_SALE.name())).stream()
                .map(MallConverter::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public MallPage<MallProduct> search(MallProductSearchCriteria criteria) {
        Page<MallProductPo> page = new Page<>(criteria.getPage(), criteria.getSize());
        QueryWrapper<MallProductPo> wrapper = new QueryWrapper<>();
        if (criteria.getStatus() != null) {
            wrapper.eq("status", criteria.getStatus().name());
        }
        if (StringUtils.hasText(criteria.getKeyword())) {
            String keyword = criteria.getKeyword().trim();
            wrapper.and(query -> query.like("title", keyword).or().like("summary", keyword));
        }
        wrapper.orderByAsc("sort_no").orderByAsc("product_id");
        Page<MallProductPo> result = productMapper.selectPage(page, wrapper);
        return MallPage.<MallProduct>builder()
                .items(result.getRecords().stream().map(MallConverter::toDomain).collect(Collectors.toList()))
                .total(result.getTotal())
                .page(criteria.getPage())
                .size(criteria.getSize())
                .build();
    }

    @Override
    public MallPage<MallProduct> searchOnSale(Collection<String> categoryIds, String keyword,
                                              MallProductSort sort, int page, int size) {
        if (categoryIds != null && categoryIds.isEmpty()) {
            return MallPage.<MallProduct>builder()
                    .items(List.of()).total(0).page(page).size(size).build();
        }
        QueryWrapper<MallProductPo> wrapper = new QueryWrapper<>();
        wrapper.eq("status", ProductStatus.ON_SALE.name());
        if (categoryIds != null) {
            String placeholders = IntStream.range(0, categoryIds.size())
                    .mapToObj(index -> "{" + index + "}")
                    .collect(Collectors.joining(","));
            wrapper.apply("product_id IN (SELECT product_id FROM mall_product_category"
                            + " WHERE category_id IN (" + placeholders + "))",
                    categoryIds.toArray());
        }
        if (StringUtils.hasText(keyword)) {
            String value = keyword.trim();
            wrapper.and(query -> query.like("title", value).or().like("summary", value));
        }
        switch (sort) {
            case PRICE_ASC -> wrapper.orderByAsc("price").orderByAsc("product_id");
            case PRICE_DESC -> wrapper.orderByDesc("price").orderByAsc("product_id");
            default -> wrapper.orderByAsc("sort_no").orderByAsc("product_id");
        }
        Page<MallProductPo> result = productMapper.selectPage(new Page<>(page, size), wrapper);
        return MallPage.<MallProduct>builder()
                .items(result.getRecords().stream().map(MallConverter::toDomain).collect(Collectors.toList()))
                .total(result.getTotal())
                .page(page)
                .size(size)
                .build();
    }

    @Override
    public void insert(MallProduct product) {
        productMapper.insert(MallConverter.fromDomain(product));
    }

    @Override
    public int update(MallProduct product, int expectedLockVersion) {
        UpdateWrapper<MallProductPo> wrapper = new UpdateWrapper<>();
        wrapper.eq("product_id", product.getProductId())
                .eq("lock_version", expectedLockVersion)
                .set("title", product.getTitle())
                .set("summary", product.getSummary())
                .set("price", product.getPrice())
                .set("original_price", product.getOriginalPrice())
                .set("status", product.getStatus() == null ? null : product.getStatus().name())
                .set("sort_no", product.getSortNo())
                .set("lock_version", product.getLockVersion())
                .set("modify_by", product.getModifyBy())
                .set("modify_time", product.getModifyTime());
        return productMapper.update(null, wrapper);
    }

    @Override
    public void replaceImages(String productId, List<MallProductImage> images, String operator, Instant now) {
        productImageMapper.delete(new QueryWrapper<MallProductImagePo>().eq("product_id", productId));
        for (MallProductImage image : images) {
            productImageMapper.insert(MallConverter.fromDomain(image, operator, now));
        }
    }

    @Override
    public List<MallProductImage> findImages(String productId) {
        return productImageMapper.selectList(new QueryWrapper<MallProductImagePo>()
                        .eq("product_id", productId)
                        .orderByAsc("sort_no")).stream()
                .map(MallConverter::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, List<MallProductImage>> findImagesByProductIds(Collection<String> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            return Map.of();
        }
        Map<String, List<MallProductImage>> result = new LinkedHashMap<>();
        for (MallProductImagePo po : productImageMapper.selectList(new QueryWrapper<MallProductImagePo>()
                .in("product_id", productIds)
                .orderByAsc("sort_no"))) {
            result.computeIfAbsent(po.getProductId(), key -> new java.util.ArrayList<>())
                    .add(MallConverter.toDomain(po));
        }
        return result;
    }

    @Override
    public Optional<MallProductDetail> findDetail(String productId) {
        return Optional.ofNullable(productDetailMapper.selectOne(new QueryWrapper<MallProductDetailPo>()
                        .eq("product_id", productId)))
                .map(MallConverter::toDomain);
    }

    @Override
    public void insertDetail(MallProductDetail detail) {
        productDetailMapper.insert(MallConverter.fromDomain(detail));
    }

    @Override
    public int updateDetail(MallProductDetail detail) {
        UpdateWrapper<MallProductDetailPo> wrapper = new UpdateWrapper<>();
        wrapper.eq("product_id", detail.getProductId())
                .set("content_type", detail.getContentType())
                .set("body", detail.getBody())
                .set("content_hash", detail.getContentHash())
                .set("modify_by", detail.getModifyBy())
                .set("modify_time", detail.getModifyTime());
        return productDetailMapper.update(null, wrapper);
    }
}
