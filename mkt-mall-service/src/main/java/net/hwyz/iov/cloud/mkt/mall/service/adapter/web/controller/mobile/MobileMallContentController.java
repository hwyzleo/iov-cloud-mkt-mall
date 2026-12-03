package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.controller.mobile;

import lombok.RequiredArgsConstructor;
import net.hwyz.iov.cloud.framework.common.bean.ApiResponse;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallBannerView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallCategoryView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallChannelView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallPageView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallProductSummaryView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallProductView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallRecommendSlotView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallTopicDetailView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallTopicView;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallMobileQueryAppService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 商城手机端内容只读 API。
 * <p>
 * MKT-MALL-DSN-CR-001 §6：经 EDD-SGW 鉴权限流；商品读取不要求登录；
 * 仅返回已启用/已上架且在有效时间内的内容。
 *
 * @author hwyz_leo
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mobile/mall/v1")
public class MobileMallContentController {

    private final MallMobileQueryAppService mobileQueryAppService;

    /**
     * 已启用类目树（两级）
     *
     * @return 类目树
     */
    @GetMapping("/categories")
    public ApiResponse<List<MallCategoryView>> categories() {
        return ApiResponse.ok(mobileQueryAppService.categories());
    }

    /**
     * 在售商品列表（物理分页）
     *
     * @param categoryCode 类目编码（可选）
     * @param keyword      标题/摘要关键字（可选）
     * @param sort         排序方式（可选；默认 sort_no，支持 price_asc / price_desc）
     * @param page         页码（从 0 开始）
     * @param size         页大小
     * @return 商品摘要分页
     */
    @GetMapping("/products")
    public ApiResponse<MallPageView<MallProductSummaryView>> products(
            @RequestParam(value = "categoryCode", required = false) String categoryCode,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "sort", required = false) String sort,
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size) {
        return ApiResponse.ok(mobileQueryAppService.products(categoryCode, keyword, sort, page, size));
    }

    /**
     * 推荐位商品（仅启用且商品在售，按推荐位排序分页）
     *
     * @param page 页码（从 0 开始）
     * @param size 页大小
     * @return 推荐位分页
     */
    @GetMapping("/recommend/products")
    public ApiResponse<MallPageView<MallRecommendSlotView>> recommendProducts(
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size) {
        return ApiResponse.ok(mobileQueryAppService.recommendProducts(page, size));
    }

    /**
     * 已启用频道（按排序）
     *
     * @return 频道列表
     */
    @GetMapping("/channels")
    public ApiResponse<List<MallChannelView>> channels() {
        return ApiResponse.ok(mobileQueryAppService.channels());
    }

    /**
     * 有效广告轮播图（按排序）
     *
     * @return 轮播图列表
     */
    @GetMapping("/banners")
    public ApiResponse<List<MallBannerView>> banners() {
        return ApiResponse.ok(mobileQueryAppService.banners());
    }

    /**
     * 已启用专题（按排序）
     *
     * @return 专题列表
     */
    @GetMapping("/topics")
    public ApiResponse<List<MallTopicView>> topics() {
        return ApiResponse.ok(mobileQueryAppService.topics());
    }

    /**
     * 专题详情（仅已上架商品，人工顺序）
     *
     * @param topicId 专题标识
     * @return 专题详情
     */
    @GetMapping("/topics/{topicId}")
    public ApiResponse<MallTopicDetailView> topicDetail(@PathVariable("topicId") String topicId) {
        return ApiResponse.ok(mobileQueryAppService.topicDetail(topicId));
    }

    /**
     * 商品详情（仅已上架）
     *
     * @param productId 商品标识
     * @return 商品详情
     */
    @GetMapping("/products/{productId}")
    public ApiResponse<MallProductView> productDetail(@PathVariable("productId") String productId) {
        return ApiResponse.ok(mobileQueryAppService.productDetail(productId));
    }
}
