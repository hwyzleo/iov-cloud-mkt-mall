package net.hwyz.iov.cloud.mkt.mall.service.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.CartItemStatus;

import java.time.Instant;

/**
 * 购物车条目（user_id 为 CIAM 账号标识）。
 *
 * @author hwyz_leo
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class MallCartItem {

    private Long id;

    private String cartItemId;

    private String userId;

    private String productId;

    private Integer quantity;

    private CartItemStatus status;

    private String createBy;

    private Instant createTime;

    private String modifyBy;

    private Instant modifyTime;
}
