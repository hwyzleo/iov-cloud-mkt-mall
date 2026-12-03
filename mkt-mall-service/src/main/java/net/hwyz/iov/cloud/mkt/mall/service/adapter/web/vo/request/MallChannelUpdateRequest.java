package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 频道修改请求（编码不可变）。
 *
 * @author hwyz_leo
 */
@Data
public class MallChannelUpdateRequest {

    @NotBlank(message = "频道名称不能为空")
    private String name;

    private Integer sortNo;

    private String status;
}
