package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.Instant;

/**
 * 轮播图新增/修改请求。
 *
 * @author hwyz_leo
 */
@Data
public class MallBannerRequest {

    @NotBlank(message = "轮播图标题不能为空")
    private String title;

    @NotNull(message = "轮播图主图不能为空")
    @Valid
    private MallImageRequest image;

    @NotNull(message = "轮播图跳转目标不能为空")
    @Valid
    private MallTargetRequest target;

    private Integer sortNo;

    private String status;

    private Instant startAt;

    private Instant endAt;
}
