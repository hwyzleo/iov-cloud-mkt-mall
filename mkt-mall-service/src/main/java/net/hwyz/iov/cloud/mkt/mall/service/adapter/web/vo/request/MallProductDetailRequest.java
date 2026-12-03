package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 商品富文本详情请求。
 *
 * @author hwyz_leo
 */
@Data
public class MallProductDetailRequest {

    @NotBlank(message = "商品详情不能为空")
    private String body;
}
