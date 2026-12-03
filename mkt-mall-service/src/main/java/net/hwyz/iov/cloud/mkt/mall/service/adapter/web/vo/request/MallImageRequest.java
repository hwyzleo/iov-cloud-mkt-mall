package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 图片元数据请求。
 *
 * @author hwyz_leo
 */
@Data
public class MallImageRequest {

    @NotBlank(message = "图片地址不能为空")
    private String url;

    @NotNull(message = "图片宽不能为空")
    private Integer width;

    @NotNull(message = "图片高不能为空")
    private Integer height;

    @NotBlank(message = "图片 MIME 不能为空")
    private String mime;

    @NotNull(message = "图片大小不能为空")
    private Long size;
}
