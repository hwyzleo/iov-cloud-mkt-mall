package net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ContentStatus;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ProductStatus;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallPage;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallRecommendSlot;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallRecommendSlotRepository;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.converter.MallConverter;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.mapper.MallRecommendSlotMapper;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.po.MallRecommendSlotPo;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 商城推荐位仓储实现。
 *
 * @author hwyz_leo
 */
@Repository
@RequiredArgsConstructor
public class MallRecommendSlotRepositoryImpl implements MallRecommendSlotRepository {

    private final MallRecommendSlotMapper recommendSlotMapper;

    @Override
    public Optional<MallRecommendSlot> findById(String slotId) {
        return Optional.ofNullable(recommendSlotMapper.selectOne(new QueryWrapper<MallRecommendSlotPo>()
                        .eq("slot_id", slotId)))
                .map(MallConverter::toDomain);
    }

    @Override
    public Optional<MallRecommendSlot> findByProductId(String productId) {
        return Optional.ofNullable(recommendSlotMapper.selectOne(new QueryWrapper<MallRecommendSlotPo>()
                        .eq("product_id", productId)))
                .map(MallConverter::toDomain);
    }

    @Override
    public MallPage<MallRecommendSlot> search(ContentStatus status, int page, int size) {
        QueryWrapper<MallRecommendSlotPo> wrapper = new QueryWrapper<>();
        if (status != null) {
            wrapper.eq("status", status.name());
        }
        wrapper.orderByAsc("sort_no").orderByAsc("slot_id");
        return query(new Page<>(page, size), wrapper, page, size);
    }

    @Override
    public MallPage<MallRecommendSlot> searchEnabledOnSale(int page, int size) {
        QueryWrapper<MallRecommendSlotPo> wrapper = new QueryWrapper<>();
        wrapper.eq("status", ContentStatus.ENABLED.name())
                .apply("product_id IN (SELECT product_id FROM mall_product WHERE status = {0})",
                        ProductStatus.ON_SALE.name())
                .orderByAsc("sort_no").orderByAsc("slot_id");
        return query(new Page<>(page, size), wrapper, page, size);
    }

    @Override
    public void insert(MallRecommendSlot slot) {
        recommendSlotMapper.insert(MallConverter.fromDomain(slot));
    }

    @Override
    public int update(MallRecommendSlot slot) {
        UpdateWrapper<MallRecommendSlotPo> wrapper = new UpdateWrapper<>();
        wrapper.eq("slot_id", slot.getSlotId())
                .set("product_id", slot.getProductId())
                .set("sort_no", slot.getSortNo())
                .set("status", slot.getStatus() == null ? null : slot.getStatus().name())
                .set("modify_by", slot.getModifyBy())
                .set("modify_time", slot.getModifyTime());
        return recommendSlotMapper.update(null, wrapper);
    }

    private MallPage<MallRecommendSlot> query(Page<MallRecommendSlotPo> queryPage,
                                              QueryWrapper<MallRecommendSlotPo> wrapper,
                                              int page, int size) {
        Page<MallRecommendSlotPo> result = recommendSlotMapper.selectPage(queryPage, wrapper);
        List<MallRecommendSlot> items = result.getRecords().stream()
                .map(MallConverter::toDomain)
                .collect(Collectors.toList());
        return MallPage.<MallRecommendSlot>builder()
                .items(items)
                .total(result.getTotal())
                .page(page)
                .size(size)
                .build();
    }
}
