package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.controller.mobile;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.hwyz.iov.cloud.framework.common.bean.ApiResponse;
import net.hwyz.iov.cloud.framework.web.context.SecurityContextHolder;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request.MallCartAddRequest;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request.MallCartQuantityRequest;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallCartItemCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallCartView;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallCartAppService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商城手机端购物车 API（要求登录，复用 CIAM 身份）。
 *
 * @author hwyz_leo
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mobile/mall/v1/cart")
public class MobileMallCartController {

    private final MallCartAppService cartAppService;

    /**
     * 当前用户购物车
     *
     * @return 购物车视图
     */
    @GetMapping
    public ApiResponse<MallCartView> get() {
        return ApiResponse.ok(cartAppService.get(SecurityContextHolder.getUserId()));
    }

    /**
     * 加购（同商品累加数量）
     *
     * @param request 加购请求
     * @return 最新购物车
     */
    @PostMapping("/items")
    public ApiResponse<MallCartView> add(@RequestBody @Valid MallCartAddRequest request) {
        return ApiResponse.ok(cartAppService.add(SecurityContextHolder.getUserId(),
                MallCartItemCmd.builder()
                        .productId(request.getProductId())
                        .quantity(request.getQuantity())
                        .build()));
    }

    /**
     * 修改数量（绝对数量）
     *
     * @param itemId  条目标识
     * @param request 数量请求
     * @return 最新购物车
     */
    @PutMapping("/items/{itemId}")
    public ApiResponse<MallCartView> updateQuantity(@PathVariable("itemId") String itemId,
                                                    @RequestBody @Valid MallCartQuantityRequest request) {
        return ApiResponse.ok(cartAppService.updateQuantity(
                SecurityContextHolder.getUserId(), itemId, request.getQuantity()));
    }

    /**
     * 移除条目
     *
     * @param itemId 条目标识
     * @return 最新购物车
     */
    @DeleteMapping("/items/{itemId}")
    public ApiResponse<MallCartView> remove(@PathVariable("itemId") String itemId) {
        return ApiResponse.ok(cartAppService.remove(SecurityContextHolder.getUserId(), itemId));
    }
}
