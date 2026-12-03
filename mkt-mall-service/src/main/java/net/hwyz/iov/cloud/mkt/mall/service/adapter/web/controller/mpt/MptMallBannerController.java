package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.controller.mpt;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.hwyz.iov.cloud.framework.common.bean.ApiResponse;
import net.hwyz.iov.cloud.framework.security.annotation.RequiresPermissions;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.assembler.MallWebAssembler;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.support.OperatorResolver;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request.MallBannerRequest;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallBannerView;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallBannerAppService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 商城广告轮播图管理。
 *
 * @author hwyz_leo
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mpt/mall/v1/banners")
public class MptMallBannerController {

    private final MallBannerAppService bannerAppService;

    /**
     * 查询全部轮播图
     *
     * @return 轮播图列表
     */
    @RequiresPermissions("mkt:mall:query")
    @GetMapping
    public ApiResponse<List<MallBannerView>> list() {
        return ApiResponse.ok(bannerAppService.list());
    }

    /**
     * 新增轮播图
     *
     * @param request 新增请求
     * @return 轮播图视图
     */
    @RequiresPermissions("mkt:mall:add")
    @PostMapping
    public ApiResponse<MallBannerView> create(@RequestBody @Valid MallBannerRequest request) {
        return ApiResponse.ok(bannerAppService.create(
                MallWebAssembler.toCmd(null, request, OperatorResolver.currentOperator())));
    }

    /**
     * 修改轮播图
     *
     * @param bannerId 轮播图标识
     * @param request  修改请求
     * @return 轮播图视图
     */
    @RequiresPermissions("mkt:mall:edit")
    @PutMapping("/{bannerId}")
    public ApiResponse<MallBannerView> update(@PathVariable("bannerId") String bannerId,
                                              @RequestBody @Valid MallBannerRequest request) {
        return ApiResponse.ok(bannerAppService.update(bannerId,
                MallWebAssembler.toCmd(bannerId, request, OperatorResolver.currentOperator())));
    }
}
