package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 下单请求（勾选购物车条目）。
 *
 * @author hwyz_leo
 */
@Data
public class MallCreateOrderRequest {

    @NotEmpty(message = "请选择要结算的购物车条目")
    private List<@NotBlank(message = "购物车条目标识不能为空") String> itemIds;
}
