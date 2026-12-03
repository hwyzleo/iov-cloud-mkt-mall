package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 类目维护请求（新增/修改）。
 *
 * @author hwyz_leo
 */
@Data
public class MallCategoryRequest {

    /**
     * 类目编码（创建必填，修改时忽略；创建后不可变）
     */
    @Size(max = 32, message = "类目编码长度不得超过 32")
    private String categoryCode;

    @NotBlank(message = "类目名称不能为空")
    @Size(max = 64, message = "类目名称长度不得超过 64")
    private String name;

    /**
     * 父类目标识；为空或 '0' 表示一级类目（创建后不可变）
     */
    @Size(max = 64, message = "父类目标识长度不得超过 64")
    private String parentId;

    private Integer sortNo;

    @Size(max = 16, message = "类目状态长度不得超过 16")
    private String status;
}
