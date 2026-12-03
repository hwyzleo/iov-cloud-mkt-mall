package net.hwyz.iov.cloud.mkt.mall.service.domain.repository;

import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallCategory;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * 商城类目仓储。
 *
 * @author hwyz_leo
 */
public interface MallCategoryRepository {

    /**
     * 按类目标识查询
     *
     * @param categoryId 类目标识
     * @return 类目
     */
    Optional<MallCategory> findById(String categoryId);

    /**
     * 按类目编码查询
     *
     * @param categoryCode 类目编码
     * @return 类目
     */
    Optional<MallCategory> findByCode(String categoryCode);

    /**
     * 全部类目（一级在前，按排序与编码）
     *
     * @return 类目列表
     */
    List<MallCategory> findAll();

    /**
     * 已启用类目（按排序与编码）
     *
     * @return 类目列表
     */
    List<MallCategory> findEnabled();

    /**
     * 按父类目查询子类目（按排序与编码）
     *
     * @param parentIds 父类目标识集合
     * @return 类目列表
     */
    List<MallCategory> findByParentIds(Collection<String> parentIds);

    /**
     * 子类目数量
     *
     * @param categoryId 类目标识
     * @return 数量
     */
    long countChildren(String categoryId);

    /**
     * 新增类目
     *
     * @param category 类目
     */
    void insert(MallCategory category);

    /**
     * 修改类目（名称/排序/状态）
     *
     * @param category 类目
     * @return 影响行数
     */
    int update(MallCategory category);
}
