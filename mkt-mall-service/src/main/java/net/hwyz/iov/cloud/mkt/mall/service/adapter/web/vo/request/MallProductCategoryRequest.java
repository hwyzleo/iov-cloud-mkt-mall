package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 商品类目归属请求。
 *
 * @author hwyz_leo
 */
@Data
public class MallProductCategoryRequest {

    @NotBlank(message = "类目标识不能为空")
    @Size(max = 64, message = "类目标识长度不得超过 64")
    private String categoryId;
}
