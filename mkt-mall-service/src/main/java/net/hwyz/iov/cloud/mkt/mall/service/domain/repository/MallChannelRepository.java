package net.hwyz.iov.cloud.mkt.mall.service.domain.repository;

import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallChannel;

import java.util.List;
import java.util.Optional;

/**
 * 商城频道仓储。
 *
 * @author hwyz_leo
 */
public interface MallChannelRepository {

    /**
     * 全部频道（按排序与编码）
     *
     * @return 频道列表
     */
    List<MallChannel> findAll();

    /**
     * 已启用频道（按排序与编码）
     *
     * @return 频道列表
     */
    List<MallChannel> findEnabled();

    /**
     * 按编码查询
     *
     * @param channelCode 频道编码
     * @return 频道
     */
    Optional<MallChannel> findByCode(String channelCode);

    /**
     * 新增频道
     *
     * @param channel 频道
     */
    void insert(MallChannel channel);

    /**
     * 修改频道
     *
     * @param channel 频道
     * @return 影响行数
     */
    int update(MallChannel channel);
}
