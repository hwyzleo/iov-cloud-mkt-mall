package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 轮播图跳转目标请求。
 *
 * @author hwyz_leo
 */
@Data
public class MallTargetRequest {

    @NotBlank(message = "跳转类型不能为空")
    private String type;

    private String refId;

    private String url;

    private String routeCode;

    private String params;
}
