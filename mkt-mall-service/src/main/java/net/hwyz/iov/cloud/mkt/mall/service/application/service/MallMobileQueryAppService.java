package net.hwyz.iov.cloud.mkt.mall.service.application.service;

import lombok.RequiredArgsConstructor;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallBannerView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallCategoryView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallChannelView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallPageView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallProductSummaryView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallProductView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallRecommendSlotView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallTopicDetailView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallTopicView;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 手机端商城只读查询应用服务。
 * <p>
 * 商品读取不要求登录；仅返回已启用/已上架且在有效时间内的内容。
 *
 * @author hwyz_leo
 */
@Service
@RequiredArgsConstructor
public class MallMobileQueryAppService {

    private final MallChannelAppService channelAppService;
    private final MallBannerAppService bannerAppService;
    private final MallTopicAppService topicAppService;
    private final MallProductAppService productAppService;
    private final MallCategoryAppService categoryAppService;
    private final MallRecommendSlotAppService recommendSlotAppService;

    /**
     * 已启用类目树（停用类目及其子类目不返回）
     *
     * @return 类目树
     */
    public List<MallCategoryView> categories() {
        return categoryAppService.mobileTree();
    }

    /**
     * 在售商品列表（物理分页）
     *
     * @param categoryCode 类目编码（可选）
     * @param keyword      标题/摘要关键字（可选）
     * @param sort         排序方式（可选）
     * @param page         页码（从 0 开始）
     * @param size         页大小
     * @return 商品摘要分页
     */
    public MallPageView<MallProductSummaryView> products(String categoryCode, String keyword, String sort,
                                                         Integer page, Integer size) {
        return productAppService.mobileSearch(categoryCode, keyword, sort, page, size);
    }

    /**
     * 推荐位商品（仅启用且商品在售）
     *
     * @param page 页码（从 0 开始）
     * @param size 页大小
     * @return 推荐位分页
     */
    public MallPageView<MallRecommendSlotView> recommendProducts(Integer page, Integer size) {
        return recommendSlotAppService.mobileList(page, size);
    }

    /**
     * 已启用频道
     *
     * @return 频道列表
     */
    public List<MallChannelView> channels() {
        return channelAppService.mobileList();
    }

    /**
     * 有效广告轮播图
     *
     * @return 轮播图列表
     */
    public List<MallBannerView> banners() {
        return bannerAppService.mobileList();
    }

    /**
     * 已启用专题
     *
     * @return 专题列表
     */
    public List<MallTopicView> topics() {
        return topicAppService.mobileList();
    }

    /**
     * 专题详情（仅已上架商品）
     *
     * @param topicId 专题标识
     * @return 专题详情
     */
    public MallTopicDetailView topicDetail(String topicId) {
        return topicAppService.mobileDetail(topicId);
    }

    /**
     * 商品详情（仅已上架）
     *
     * @param productId 商品标识
     * @return 商品详情
     */
    public MallProductView productDetail(String productId) {
        return productAppService.mobileGet(productId);
    }
}
