package net.hwyz.iov.cloud.mkt.mall.service.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * 商品类目归属（商品 → 唯一末级类目）。
 * <p>
 * MKT-MALL-DSN-CR-002 §1.1 / §1.3：product_id 唯一，category_id 引用 mall_category。
 *
 * @author hwyz_leo
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class MallProductCategory {

    private Long id;

    private String productId;

    private String categoryId;

    private String createBy;

    private Instant createTime;

    private String modifyBy;

    private Instant modifyTime;
}
