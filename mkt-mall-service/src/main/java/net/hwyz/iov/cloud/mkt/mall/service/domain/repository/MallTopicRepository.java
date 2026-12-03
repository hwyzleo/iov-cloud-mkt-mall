package net.hwyz.iov.cloud.mkt.mall.service.domain.repository;

import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallTopic;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallTopicItem;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * 商品专题仓储。
 *
 * @author hwyz_leo
 */
public interface MallTopicRepository {

    /**
     * 全部专题（按排序）
     *
     * @return 专题列表
     */
    List<MallTopic> findAll();

    /**
     * 已启用专题（按排序）
     *
     * @return 专题列表
     */
    List<MallTopic> findEnabled();

    /**
     * 按标识查询
     *
     * @param topicId 专题标识
     * @return 专题
     */
    Optional<MallTopic> findById(String topicId);

    /**
     * 专题条目（按人工顺序）
     *
     * @param topicId 专题标识
     * @return 条目列表
     */
    List<MallTopicItem> findItems(String topicId);

    /**
     * 新增专题
     *
     * @param topic 专题
     */
    void insert(MallTopic topic);

    /**
     * 修改专题
     *
     * @param topic 专题
     * @return 影响行数
     */
    int update(MallTopic topic);

    /**
     * 清空专题条目
     *
     * @param topicId 专题标识
     */
    void deleteItems(String topicId);

    /**
     * 新增专题条目
     *
     * @param items    条目
     * @param operator 操作人
     * @param now      服务端时间
     */
    void insertItems(List<MallTopicItem> items, String operator, Instant now);
}
