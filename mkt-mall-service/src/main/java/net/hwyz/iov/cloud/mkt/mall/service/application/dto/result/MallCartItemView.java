package net.hwyz.iov.cloud.mkt.mall.service.application.dto.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * 购物车条目视图。
 *
 * @author hwyz_leo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MallCartItemView {

    private String itemId;

    private String productId;

    private String title;

    private String coverUrl;

    private Long price;

    private Long originalPrice;

    private String productStatus;

    private Integer quantity;

    private Long amount;

    private Instant createdAt;

    private Instant updatedAt;
}
