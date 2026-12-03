package net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import lombok.RequiredArgsConstructor;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ContentStatus;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallChannel;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallChannelRepository;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.converter.MallConverter;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.mapper.MallChannelMapper;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.po.MallChannelPo;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 商城频道仓储实现。
 *
 * @author hwyz_leo
 */
@Repository
@RequiredArgsConstructor
public class MallChannelRepositoryImpl implements MallChannelRepository {

    private final MallChannelMapper channelMapper;

    @Override
    public List<MallChannel> findAll() {
        return channelMapper.selectList(new QueryWrapper<MallChannelPo>()
                        .orderByAsc("sort_no").orderByAsc("channel_code")).stream()
                .map(MallConverter::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<MallChannel> findEnabled() {
        return channelMapper.selectList(new QueryWrapper<MallChannelPo>()
                        .eq("status", ContentStatus.ENABLED.name())
                        .orderByAsc("sort_no").orderByAsc("channel_code")).stream()
                .map(MallConverter::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<MallChannel> findByCode(String channelCode) {
        return Optional.ofNullable(channelMapper.selectOne(new QueryWrapper<MallChannelPo>()
                        .eq("channel_code", channelCode)))
                .map(MallConverter::toDomain);
    }

    @Override
    public void insert(MallChannel channel) {
        channelMapper.insert(MallConverter.fromDomain(channel));
    }

    @Override
    public int update(MallChannel channel) {
        UpdateWrapper<MallChannelPo> wrapper = new UpdateWrapper<>();
        wrapper.eq("channel_code", channel.getChannelCode())
                .set("name", channel.getName())
                .set("sort_no", channel.getSortNo())
                .set("status", channel.getStatus() == null ? null : channel.getStatus().name())
                .set("modify_by", channel.getModifyBy())
                .set("modify_time", channel.getModifyTime());
        return channelMapper.update(null, wrapper);
    }
}
