package net.hwyz.iov.cloud.mkt.mall.service.application.dto.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * 推荐位视图（含推荐商品摘要）。
 *
 * @author hwyz_leo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MallRecommendSlotView {

    private String slotId;

    private String productId;

    private Integer sortNo;

    private String status;

    private MallProductSummaryView product;

    private Instant createdAt;

    private Instant updatedAt;
}
