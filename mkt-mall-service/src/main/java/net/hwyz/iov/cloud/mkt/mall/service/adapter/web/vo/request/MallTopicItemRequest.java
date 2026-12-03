package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 专题条目请求。
 *
 * @author hwyz_leo
 */
@Data
public class MallTopicItemRequest {

    @NotBlank(message = "商品标识不能为空")
    private String productId;

    @NotNull(message = "条目排序不能为空")
    private Integer sortNo;
}
