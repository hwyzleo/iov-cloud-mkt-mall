package net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import lombok.RequiredArgsConstructor;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ContentStatus;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallTopic;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallTopicItem;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallTopicRepository;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.converter.MallConverter;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.mapper.MallTopicItemMapper;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.mapper.MallTopicMapper;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.po.MallTopicItemPo;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.po.MallTopicPo;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 商品专题仓储实现。
 *
 * @author hwyz_leo
 */
@Repository
@RequiredArgsConstructor
public class MallTopicRepositoryImpl implements MallTopicRepository {

    private final MallTopicMapper topicMapper;
    private final MallTopicItemMapper topicItemMapper;

    @Override
    public List<MallTopic> findAll() {
        return topicMapper.selectList(new QueryWrapper<MallTopicPo>()
                        .orderByAsc("sort_no").orderByAsc("topic_id")).stream()
                .map(MallConverter::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<MallTopic> findEnabled() {
        return topicMapper.selectList(new QueryWrapper<MallTopicPo>()
                        .eq("status", ContentStatus.ENABLED.name())
                        .orderByAsc("sort_no").orderByAsc("topic_id")).stream()
                .map(MallConverter::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<MallTopic> findById(String topicId) {
        return Optional.ofNullable(topicMapper.selectOne(new QueryWrapper<MallTopicPo>()
                        .eq("topic_id", topicId)))
                .map(MallConverter::toDomain);
    }

    @Override
    public List<MallTopicItem> findItems(String topicId) {
        return topicItemMapper.selectList(new QueryWrapper<MallTopicItemPo>()
                        .eq("topic_id", topicId)
                        .orderByAsc("sort_no")).stream()
                .map(MallConverter::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void insert(MallTopic topic) {
        topicMapper.insert(MallConverter.fromDomain(topic));
    }

    @Override
    public int update(MallTopic topic) {
        UpdateWrapper<MallTopicPo> wrapper = new UpdateWrapper<>();
        wrapper.eq("topic_id", topic.getTopicId())
                .set("name", topic.getName())
                .set("summary", topic.getSummary())
                .set("image_url", topic.getImageUrl())
                .set("image_width", topic.getImageWidth())
                .set("image_height", topic.getImageHeight())
                .set("image_mime", topic.getImageMime())
                .set("image_size", topic.getImageSize())
                .set("sort_no", topic.getSortNo())
                .set("status", topic.getStatus() == null ? null : topic.getStatus().name())
                .set("modify_by", topic.getModifyBy())
                .set("modify_time", topic.getModifyTime());
        return topicMapper.update(null, wrapper);
    }

    @Override
    public void deleteItems(String topicId) {
        topicItemMapper.delete(new QueryWrapper<MallTopicItemPo>().eq("topic_id", topicId));
    }

    @Override
    public void insertItems(List<MallTopicItem> items, String operator, Instant now) {
        for (MallTopicItem item : items) {
            topicItemMapper.insert(MallConverter.fromDomain(item, operator, now));
        }
    }
}
