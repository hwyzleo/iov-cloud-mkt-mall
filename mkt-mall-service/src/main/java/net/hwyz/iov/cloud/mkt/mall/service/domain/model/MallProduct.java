package net.hwyz.iov.cloud.mkt.mall.service.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ProductStatus;

import java.time.Instant;
import java.util.List;

/**
 * 商城商品（单规格、无限库存；价格以分为单位）。
 *
 * @author hwyz_leo
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class MallProduct {

    private Long id;

    private String productId;

    private String title;

    private String summary;

    private Long price;

    private Long originalPrice;

    private ProductStatus status;

    private Integer sortNo;

    private Integer lockVersion;

    private String createBy;

    private Instant createTime;

    private String modifyBy;

    private Instant modifyTime;

    private List<MallProductImage> images;

    private MallProductDetail detail;

    /**
     * 是否已上架
     *
     * @return 是否可售
     */
    public boolean onSale() {
        return status == ProductStatus.ON_SALE;
    }

    /**
     * 首图 URL
     *
     * @return 首图 URL；无图返回 null
     */
    public String coverUrl() {
        if (images == null || images.isEmpty()) {
            return null;
        }
        return images.get(0).getUrl();
    }
}
