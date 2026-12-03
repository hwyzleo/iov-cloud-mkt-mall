package net.hwyz.iov.cloud.mkt.mall.service.domain.repository;

import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallPage;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProduct;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProductDetail;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProductImage;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProductSearchCriteria;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.MallProductSort;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 商城商品仓储。
 *
 * @author hwyz_leo
 */
public interface MallProductRepository {

    /**
     * 按标识查询
     *
     * @param productId 商品标识
     * @return 商品
     */
    Optional<MallProduct> findById(String productId);

    /**
     * 批量查询
     *
     * @param productIds 商品标识集合
     * @return 商品列表
     */
    List<MallProduct> findByIds(Collection<String> productIds);

    /**
     * 批量查询已上架商品
     *
     * @param productIds 商品标识集合
     * @return 商品列表
     */
    List<MallProduct> findOnSaleByIds(Collection<String> productIds);

    /**
     * 管理端检索（物理分页）
     *
     * @param criteria 检索条件
     * @return 分页结果
     */
    MallPage<MallProduct> search(MallProductSearchCriteria criteria);

    /**
     * 手机端在售商品检索（物理分页）
     *
     * @param categoryIds 类目标识集合（null 表示不过滤；空集合返回空页）
     * @param keyword     标题/摘要关键字（可选）
     * @param sort        排序方式
     * @param page        页码（从 0 开始）
     * @param size        页大小
     * @return 分页结果
     */
    MallPage<MallProduct> searchOnSale(Collection<String> categoryIds, String keyword,
                                       MallProductSort sort, int page, int size);

    /**
     * 新增商品
     *
     * @param product 商品
     */
    void insert(MallProduct product);

    /**
     * 按乐观锁修改商品
     *
     * @param product             商品（新状态）
     * @param expectedLockVersion 期望乐观锁版本
     * @return 影响行数
     */
    int update(MallProduct product, int expectedLockVersion);

    /**
     * 替换商品图片
     *
     * @param productId 商品标识
     * @param images    图片
     * @param operator  操作人
     * @param now       服务端时间
     */
    void replaceImages(String productId, List<MallProductImage> images, String operator, Instant now);

    /**
     * 商品图片（按顺序）
     *
     * @param productId 商品标识
     * @return 图片列表
     */
    List<MallProductImage> findImages(String productId);

    /**
     * 批量查询商品图片
     *
     * @param productIds 商品标识集合
     * @return 商品标识 → 图片列表
     */
    Map<String, List<MallProductImage>> findImagesByProductIds(Collection<String> productIds);

    /**
     * 商品富文本详情
     *
     * @param productId 商品标识
     * @return 详情
     */
    Optional<MallProductDetail> findDetail(String productId);

    /**
     * 新增商品详情
     *
     * @param detail 详情
     */
    void insertDetail(MallProductDetail detail);

    /**
     * 修改商品详情
     *
     * @param detail 详情
     * @return 影响行数
     */
    int updateDetail(MallProductDetail detail);
}
