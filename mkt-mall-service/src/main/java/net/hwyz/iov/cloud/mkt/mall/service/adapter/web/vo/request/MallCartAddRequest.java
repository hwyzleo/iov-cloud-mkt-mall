package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 加购请求。
 *
 * @author hwyz_leo
 */
@Data
public class MallCartAddRequest {

    @NotBlank(message = "商品标识不能为空")
    private String productId;

    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量必须为正整数")
    private Integer quantity;
}
