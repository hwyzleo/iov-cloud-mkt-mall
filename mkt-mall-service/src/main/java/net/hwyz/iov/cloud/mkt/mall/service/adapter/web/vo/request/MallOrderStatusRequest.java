package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 管理端订单状态修改请求。
 *
 * @author hwyz_leo
 */
@Data
public class MallOrderStatusRequest {

    @NotBlank(message = "订单状态不能为空")
    private String status;
}
