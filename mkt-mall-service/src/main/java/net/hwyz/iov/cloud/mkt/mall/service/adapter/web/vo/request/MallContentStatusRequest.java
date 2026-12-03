package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 启停状态请求（类目 / 推荐位）。
 *
 * @author hwyz_leo
 */
@Data
public class MallContentStatusRequest {

    @NotBlank(message = "状态不能为空")
    @Size(max = 16, message = "状态长度不得超过 16")
    private String status;
}
