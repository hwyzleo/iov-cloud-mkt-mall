package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.controller.mpt;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.hwyz.iov.cloud.framework.common.bean.ApiResponse;
import net.hwyz.iov.cloud.framework.security.annotation.RequiresPermissions;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.support.OperatorResolver;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request.MallOrderStatusRequest;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallOrderStatusCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallOrderView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallPageView;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallOrderAppService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商城订单管理。
 *
 * @author hwyz_leo
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mpt/mall/v1/orders")
public class MptMallOrderController {

    private final MallOrderAppService orderAppService;

    /**
     * 订单分页（物理分页）
     *
     * @param status  订单状态（可选）
     * @param orderNo 订单号（可选，模糊）
     * @param page    页码（从 0 开始）
     * @param size    页大小
     * @return 订单分页
     */
    @RequiresPermissions("mkt:mall:query")
    @GetMapping
    public ApiResponse<MallPageView<MallOrderView>> list(
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "orderNo", required = false) String orderNo,
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size) {
        return ApiResponse.ok(orderAppService.adminSearch(status, orderNo, page, size));
    }

    /**
     * 订单详情
     *
     * @param orderId 订单标识
     * @return 订单详情
     */
    @RequiresPermissions("mkt:mall:query")
    @GetMapping("/{orderId}")
    public ApiResponse<MallOrderView> get(@PathVariable("orderId") String orderId) {
        return ApiResponse.ok(orderAppService.adminGet(orderId));
    }

    /**
     * 修改订单状态（严格状态机）
     *
     * @param orderId 订单标识
     * @param request 状态请求
     * @return 订单详情
     */
    @RequiresPermissions("mkt:mall:edit")
    @PutMapping("/{orderId}/status")
    public ApiResponse<MallOrderView> updateStatus(@PathVariable("orderId") String orderId,
                                                   @RequestBody @Valid MallOrderStatusRequest request) {
        return ApiResponse.ok(orderAppService.adminChangeStatus(MallOrderStatusCmd.builder()
                .orderId(orderId)
                .status(request.getStatus())
                .operator(OperatorResolver.currentOperator())
                .build()));
    }
}
