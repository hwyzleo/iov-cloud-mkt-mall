package net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 推荐位维护命令。
 *
 * @author hwyz_leo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MallRecommendSlotCmd {

    private String slotId;

    private String productId;

    private Integer sortNo;

    private String status;

    private String operator;
}
