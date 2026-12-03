package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.controller.mpt;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.hwyz.iov.cloud.framework.common.bean.ApiResponse;
import net.hwyz.iov.cloud.framework.security.annotation.RequiresPermissions;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.assembler.MallWebAssembler;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.support.OperatorResolver;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request.MallContentStatusRequest;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request.MallRecommendSlotRequest;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallPageView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallRecommendSlotView;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallRecommendSlotAppService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商城推荐位管理。
 * <p>
 * MKT-MALL-DSN-CR-002 §5：推荐位维护、排序与启停；同一商品一个推荐位。
 *
 * @author hwyz_leo
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mpt/mall/v1/recommend-slots")
public class MptMallRecommendSlotController {

    private final MallRecommendSlotAppService recommendSlotAppService;

    /**
     * 推荐位分页
     *
     * @param status 启停状态（可选）
     * @param page   页码（从 0 开始）
     * @param size   页大小
     * @return 推荐位分页
     */
    @RequiresPermissions("mkt:mall:query")
    @GetMapping
    public ApiResponse<MallPageView<MallRecommendSlotView>> list(
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size) {
        return ApiResponse.ok(recommendSlotAppService.adminSearch(status, page, size));
    }

    /**
     * 新增推荐位
     *
     * @param request 新增请求
     * @return 推荐位视图
     */
    @RequiresPermissions("mkt:mall:add")
    @PostMapping
    public ApiResponse<MallRecommendSlotView> create(@RequestBody @Valid MallRecommendSlotRequest request) {
        return ApiResponse.ok(recommendSlotAppService.create(
                MallWebAssembler.toCmd(null, request, OperatorResolver.currentOperator())));
    }

    /**
     * 修改推荐位
     *
     * @param slotId  推荐位标识
     * @param request 修改请求
     * @return 推荐位视图
     */
    @RequiresPermissions("mkt:mall:edit")
    @PutMapping("/{slotId}")
    public ApiResponse<MallRecommendSlotView> update(@PathVariable("slotId") String slotId,
                                                     @RequestBody @Valid MallRecommendSlotRequest request) {
        return ApiResponse.ok(recommendSlotAppService.update(slotId,
                MallWebAssembler.toCmd(slotId, request, OperatorResolver.currentOperator())));
    }

    /**
     * 推荐位启停
     *
     * @param slotId  推荐位标识
     * @param request 状态请求
     * @return 推荐位视图
     */
    @RequiresPermissions("mkt:mall:edit")
    @PutMapping("/{slotId}/status")
    public ApiResponse<MallRecommendSlotView> changeStatus(@PathVariable("slotId") String slotId,
                                                           @RequestBody @Valid MallContentStatusRequest request) {
        return ApiResponse.ok(recommendSlotAppService.changeStatus(slotId,
                MallWebAssembler.toCmd(slotId, request.getStatus(), OperatorResolver.currentOperator())));
    }
}
