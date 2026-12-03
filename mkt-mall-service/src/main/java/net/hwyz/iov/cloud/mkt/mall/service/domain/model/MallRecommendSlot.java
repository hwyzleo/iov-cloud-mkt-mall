package net.hwyz.iov.cloud.mkt.mall.service.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ContentStatus;

import java.time.Instant;

/**
 * 商城推荐位（同一商品一个推荐位）。
 * <p>
 * MKT-MALL-DSN-CR-002 §1.2：手机端仅返回「启用且商品在售」的推荐商品，按 sort_no 分页。
 *
 * @author hwyz_leo
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class MallRecommendSlot {

    private Long id;

    private String slotId;

    private String productId;

    private Integer sortNo;

    private ContentStatus status;

    private String createBy;

    private Instant createTime;

    private String modifyBy;

    private Instant modifyTime;

    /**
     * 是否已启用
     *
     * @return 是否启用
     */
    public boolean enabled() {
        return status == ContentStatus.ENABLED;
    }
}
