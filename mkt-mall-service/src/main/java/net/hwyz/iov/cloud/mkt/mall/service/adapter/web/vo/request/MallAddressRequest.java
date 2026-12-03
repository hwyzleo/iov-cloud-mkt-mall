package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 收货地址维护请求（手机端）。
 *
 * @author hwyz_leo
 */
@Data
public class MallAddressRequest {

    @NotBlank(message = "收货人不能为空")
    @Size(max = 64, message = "收货人长度不得超过 64")
    private String receiverName;

    @NotBlank(message = "手机号不能为空")
    @Size(max = 32, message = "手机号长度不得超过 32")
    private String phone;

    @NotBlank(message = "省不能为空")
    @Size(max = 64, message = "省长度不得超过 64")
    private String province;

    @NotBlank(message = "市不能为空")
    @Size(max = 64, message = "市长度不得超过 64")
    private String city;

    @NotBlank(message = "区/县不能为空")
    @Size(max = 64, message = "区/县长度不得超过 64")
    private String district;

    @NotBlank(message = "详细地址不能为空")
    @Size(max = 255, message = "详细地址长度不得超过 255")
    private String detailAddress;

    @Size(max = 16, message = "地址标签长度不得超过 16")
    private String tag;

    /**
     * 是否设为默认（首条地址自动默认）
     */
    private Boolean isDefault;
}
