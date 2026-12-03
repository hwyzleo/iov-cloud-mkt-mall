package net.hwyz.iov.cloud.mkt.mall.service.application.dto.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

/**
 * 商品详情视图。
 *
 * @author hwyz_leo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MallProductView {

    private String productId;

    private String title;

    private String summary;

    private Long price;

    private Long originalPrice;

    private String status;

    private Integer sortNo;

    private Integer lockVersion;

    private List<MallImageView> images;

    private MallProductDetailView detail;

    private Instant createdAt;

    private Instant updatedAt;
}
