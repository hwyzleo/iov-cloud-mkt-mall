package net.hwyz.iov.cloud.mkt.mall.service.application.dto.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 商品摘要视图（列表/专题内商品）。
 *
 * @author hwyz_leo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MallProductSummaryView {

    private String productId;

    private String title;

    private String summary;

    private Long price;

    private Long originalPrice;

    private String coverUrl;

    private String status;

    private Integer sortNo;

    private Integer lockVersion;
}
