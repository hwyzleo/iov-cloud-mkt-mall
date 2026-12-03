package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 商品新增/修改请求。
 *
 * @author hwyz_leo
 */
@Data
public class MallProductRequest {

    @NotBlank(message = "商品标题不能为空")
    private String title;

    private String summary;

    @NotNull(message = "销售价不能为空")
    @Min(value = 0, message = "销售价不能为负数")
    private Long price;

    @Min(value = 0, message = "原价不能为负数")
    private Long originalPrice;

    private String status;

    private Integer sortNo;

    @NotEmpty(message = "商品至少需要 1 张图片")
    private List<@Valid MallImageRequest> images;

    @NotNull(message = "商品详情不能为空")
    @Valid
    private MallProductDetailRequest detail;

    private Integer lockVersion;
}
