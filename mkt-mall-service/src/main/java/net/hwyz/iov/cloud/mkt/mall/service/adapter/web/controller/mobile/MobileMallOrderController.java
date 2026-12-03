package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.controller.mobile;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.hwyz.iov.cloud.framework.common.bean.ApiResponse;
import net.hwyz.iov.cloud.framework.web.context.SecurityContextHolder;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request.MallCreateOrderRequest;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallCreateOrderCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallOrderView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallPageView;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallOrderAppService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商城手机端订单 API（要求登录，复用 CIAM 身份）。
 *
 * @author hwyz_leo
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mobile/mall/v1/orders")
public class MobileMallOrderController {

    private final MallOrderAppService orderAppService;

    /**
     * 由勾选购物车条目下单
     *
     * @param request 下单请求
     * @return 订单详情
     */
    @PostMapping
    public ApiResponse<MallOrderView> create(@RequestBody @Valid MallCreateOrderRequest request) {
        return ApiResponse.ok(orderAppService.create(SecurityContextHolder.getUserId(),
                MallCreateOrderCmd.builder()
                        .userId(SecurityContextHolder.getUserId())
                        .itemIds(request.getItemIds())
                        .addressId(request.getAddressId())
                        .build()));
    }

    /**
     * 模拟支付
     *
     * @param orderId 订单标识
     * @return 订单详情
     */
    @PostMapping("/{orderId}/action/pay")
    public ApiResponse<MallOrderView> pay(@PathVariable("orderId") String orderId) {
        return ApiResponse.ok(orderAppService.pay(SecurityContextHolder.getUserId(), orderId));
    }

    /**
     * 取消待支付订单
     *
     * @param orderId 订单标识
     * @return 订单详情
     */
    @PostMapping("/{orderId}/action/cancel")
    public ApiResponse<MallOrderView> cancel(@PathVariable("orderId") String orderId) {
        return ApiResponse.ok(orderAppService.cancel(SecurityContextHolder.getUserId(), orderId));
    }

    /**
     * 我的订单分页（物理分页）
     *
     * @param page 页码（从 0 开始）
     * @param size 页大小
     * @return 订单分页
     */
    @GetMapping
    public ApiResponse<MallPageView<MallOrderView>> list(
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size) {
        return ApiResponse.ok(orderAppService.list(SecurityContextHolder.getUserId(), page, size));
    }

    /**
     * 我的订单详情
     *
     * @param orderId 订单标识
     * @return 订单详情
     */
    @GetMapping("/{orderId}")
    public ApiResponse<MallOrderView> get(@PathVariable("orderId") String orderId) {
        return ApiResponse.ok(orderAppService.get(SecurityContextHolder.getUserId(), orderId));
    }
}
