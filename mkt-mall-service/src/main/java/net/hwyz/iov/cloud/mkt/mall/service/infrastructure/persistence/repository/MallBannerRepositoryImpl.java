package net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import lombok.RequiredArgsConstructor;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ContentStatus;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallBanner;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallBannerRepository;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.converter.MallConverter;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.mapper.MallBannerMapper;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.po.MallBannerPo;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 商城广告轮播图仓储实现。
 *
 * @author hwyz_leo
 */
@Repository
@RequiredArgsConstructor
public class MallBannerRepositoryImpl implements MallBannerRepository {

    private final MallBannerMapper bannerMapper;

    @Override
    public List<MallBanner> findAll() {
        return bannerMapper.selectList(new QueryWrapper<MallBannerPo>()
                        .orderByAsc("sort_no").orderByAsc("banner_id")).stream()
                .map(MallConverter::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<MallBanner> findById(String bannerId) {
        return Optional.ofNullable(bannerMapper.selectOne(new QueryWrapper<MallBannerPo>()
                        .eq("banner_id", bannerId)))
                .map(MallConverter::toDomain);
    }

    @Override
    public List<MallBanner> findVisible(Instant now) {
        return bannerMapper.selectList(new QueryWrapper<MallBannerPo>()
                        .eq("status", ContentStatus.ENABLED.name())
                        .and(wrapper -> wrapper.isNull("start_at").or().le("start_at", now))
                        .and(wrapper -> wrapper.isNull("end_at").or().gt("end_at", now))
                        .orderByAsc("sort_no").orderByAsc("banner_id")).stream()
                .map(MallConverter::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void insert(MallBanner banner) {
        bannerMapper.insert(MallConverter.fromDomain(banner));
    }

    @Override
    public int update(MallBanner banner) {
        UpdateWrapper<MallBannerPo> wrapper = new UpdateWrapper<>();
        wrapper.eq("banner_id", banner.getBannerId())
                .set("title", banner.getTitle())
                .set("image_url", banner.getImageUrl())
                .set("image_width", banner.getImageWidth())
                .set("image_height", banner.getImageHeight())
                .set("image_mime", banner.getImageMime())
                .set("image_size", banner.getImageSize())
                .set("target_type", banner.getTargetType() == null ? null : banner.getTargetType().name())
                .set("target_ref_id", banner.getTargetRefId())
                .set("target_url", banner.getTargetUrl())
                .set("target_route_code", banner.getTargetRouteCode())
                .set("target_params", banner.getTargetParams())
                .set("sort_no", banner.getSortNo())
                .set("status", banner.getStatus() == null ? null : banner.getStatus().name())
                .set("start_at", banner.getStartAt())
                .set("end_at", banner.getEndAt())
                .set("modify_by", banner.getModifyBy())
                .set("modify_time", banner.getModifyTime());
        return bannerMapper.update(null, wrapper);
    }
}
