package net.hwyz.iov.cloud.mkt.mall.service.domain.repository;

import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallBanner;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * 商城广告轮播图仓储。
 *
 * @author hwyz_leo
 */
public interface MallBannerRepository {

    /**
     * 全部轮播图（按排序）
     *
     * @return 轮播图列表
     */
    List<MallBanner> findAll();

    /**
     * 按标识查询
     *
     * @param bannerId 轮播图标识
     * @return 轮播图
     */
    Optional<MallBanner> findById(String bannerId);

    /**
     * 已启用且在有效时间内的轮播图
     *
     * @param now 服务端时间
     * @return 轮播图列表
     */
    List<MallBanner> findVisible(Instant now);

    /**
     * 新增
     *
     * @param banner 轮播图
     */
    void insert(MallBanner banner);

    /**
     * 修改
     *
     * @param banner 轮播图
     * @return 影响行数
     */
    int update(MallBanner banner);
}
