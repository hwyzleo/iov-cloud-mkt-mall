package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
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

    /**
     * 收货地址标识（可选；携带时校验归属并写入订单快照）
     */
    @Size(max = 64, message = "地址标识长度不得超过 64")
    private String addressId;
}
