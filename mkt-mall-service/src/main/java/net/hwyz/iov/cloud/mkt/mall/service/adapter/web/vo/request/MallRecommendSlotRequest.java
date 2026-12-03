package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 推荐位维护请求（新增/修改）。
 *
 * @author hwyz_leo
 */
@Data
public class MallRecommendSlotRequest {

    @NotBlank(message = "商品标识不能为空")
    @Size(max = 64, message = "商品标识长度不得超过 64")
    private String productId;

    private Integer sortNo;

    @Size(max = 16, message = "推荐位状态长度不得超过 16")
    private String status;
}
