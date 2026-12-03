package net.hwyz.iov.cloud.mkt.mall.service.application.service;

import lombok.RequiredArgsConstructor;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallBannerView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallChannelView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallProductView;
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
