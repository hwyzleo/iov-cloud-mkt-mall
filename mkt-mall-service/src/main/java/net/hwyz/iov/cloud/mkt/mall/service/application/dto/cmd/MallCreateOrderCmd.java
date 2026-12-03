package net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 下单命令（勾选购物车条目）。
 *
 * @author hwyz_leo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MallCreateOrderCmd {

    private String userId;

    private List<String> itemIds;

    /**
     * 收货地址标识（可选；携带时校验归属并写入订单快照）
     */
    private String addressId;
}
