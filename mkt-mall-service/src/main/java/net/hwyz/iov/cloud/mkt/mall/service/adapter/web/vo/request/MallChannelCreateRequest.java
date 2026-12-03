package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 频道新增请求。
 *
 * @author hwyz_leo
 */
@Data
public class MallChannelCreateRequest {

    @NotBlank(message = "频道编码不能为空")
    private String channelCode;

    @NotBlank(message = "频道名称不能为空")
    private String name;

    private Integer sortNo;

    private String status;
}
