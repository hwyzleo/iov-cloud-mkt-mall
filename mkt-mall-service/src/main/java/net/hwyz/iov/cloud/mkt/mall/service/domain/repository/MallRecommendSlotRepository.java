package net.hwyz.iov.cloud.mkt.mall.service.domain.repository;

import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ContentStatus;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallPage;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallRecommendSlot;

import java.util.Optional;

/**
 * 商城推荐位仓储。
 *
 * @author hwyz_leo
 */
public interface MallRecommendSlotRepository {

    /**
     * 按推荐位标识查询
     *
     * @param slotId 推荐位标识
     * @return 推荐位
     */
    Optional<MallRecommendSlot> findById(String slotId);

    /**
     * 按商品查询推荐位（同一商品仅一个推荐位）
     *
     * @param productId 商品业务标识
     * @return 推荐位
     */
    Optional<MallRecommendSlot> findByProductId(String productId);

    /**
     * 管理端分页（按推荐位排序）
     *
     * @param status 启停状态（可选）
     * @param page   页码（从 0 开始）
     * @param size   页大小
     * @return 分页结果
     */
    MallPage<MallRecommendSlot> search(ContentStatus status, int page, int size);

    /**
     * 手机端分页（仅启用且商品在售）
     *
     * @param page 页码（从 0 开始）
     * @param size 页大小
     * @return 分页结果
     */
    MallPage<MallRecommendSlot> searchEnabledOnSale(int page, int size);

    /**
     * 新增推荐位
     *
     * @param slot 推荐位
     */
    void insert(MallRecommendSlot slot);

    /**
     * 修改推荐位（商品/排序/状态）
     *
     * @param slot 推荐位
     * @return 影响行数
     */
    int update(MallRecommendSlot slot);
}
