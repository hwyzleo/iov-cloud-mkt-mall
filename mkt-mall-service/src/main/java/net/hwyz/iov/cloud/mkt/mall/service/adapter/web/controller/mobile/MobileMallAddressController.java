package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.controller.mobile;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.hwyz.iov.cloud.framework.common.bean.ApiResponse;
import net.hwyz.iov.cloud.framework.web.context.SecurityContextHolder;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.assembler.MallWebAssembler;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request.MallAddressRequest;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallAddressDeleteView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallAddressView;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallAddressAppService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 商城手机端收货地址 API（要求登录，复用 CIAM 身份）。
 * <p>
 * MKT-MALL-DSN-CR-002 §3：越权统一返回地址不存在（不泄露他人地址）；
 * 手机号响应统一脱敏。
 *
 * @author hwyz_leo
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mobile/mall/v1/addresses")
public class MobileMallAddressController {

    private final MallAddressAppService addressAppService;

    /**
     * 地址列表（默认在前，手机号脱敏）
     *
     * @return 地址列表
     */
    @GetMapping
    public ApiResponse<List<MallAddressView>> list() {
        return ApiResponse.ok(addressAppService.list(SecurityContextHolder.getUserId()));
    }

    /**
     * 新增地址（首条自动设为默认）
     *
     * @param request 新增请求
     * @return 地址视图
     */
    @PostMapping
    public ApiResponse<MallAddressView> create(@RequestBody @Valid MallAddressRequest request) {
        return ApiResponse.ok(addressAppService.create(SecurityContextHolder.getUserId(),
                MallWebAssembler.toCmd(null, SecurityContextHolder.getUserId(), request,
                        SecurityContextHolder.getUserId())));
    }

    /**
     * 修改地址（校验归属当前用户）
     *
     * @param addressId 地址标识
     * @param request   修改请求
     * @return 地址视图
     */
    @PutMapping("/{addressId}")
    public ApiResponse<MallAddressView> update(@PathVariable("addressId") String addressId,
                                               @RequestBody @Valid MallAddressRequest request) {
        return ApiResponse.ok(addressAppService.update(SecurityContextHolder.getUserId(), addressId,
                MallWebAssembler.toCmd(addressId, SecurityContextHolder.getUserId(), request,
                        SecurityContextHolder.getUserId())));
    }

    /**
     * 删除地址（删除默认后按规则重设默认）
     *
     * @param addressId 地址标识
     * @return 删除结果（是否仍存在默认地址）
     */
    @DeleteMapping("/{addressId}")
    public ApiResponse<MallAddressDeleteView> delete(@PathVariable("addressId") String addressId) {
        boolean hasDefault = addressAppService.delete(SecurityContextHolder.getUserId(), addressId);
        return ApiResponse.ok(MallAddressDeleteView.builder()
                .addressId(addressId)
                .hasDefault(hasDefault)
                .build());
    }

    /**
     * 设默认地址（取消原默认）
     *
     * @param addressId 地址标识
     * @return 地址视图
     */
    @PostMapping("/{addressId}/default")
    public ApiResponse<MallAddressView> setDefault(@PathVariable("addressId") String addressId) {
        return ApiResponse.ok(addressAppService.setDefault(SecurityContextHolder.getUserId(), addressId));
    }
}
