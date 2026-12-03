package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 专题新增/修改请求。
 *
 * @author hwyz_leo
 */
@Data
public class MallTopicRequest {

    @NotBlank(message = "专题名称不能为空")
    private String name;

    private String summary;

    @NotNull(message = "专题图片不能为空")
    @Valid
    private MallImageRequest image;

    private Integer sortNo;

    private String status;

    private List<@Valid MallTopicItemRequest> items;
}
