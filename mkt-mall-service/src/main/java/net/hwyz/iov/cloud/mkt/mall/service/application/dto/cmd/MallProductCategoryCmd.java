package net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 商品类目归属维护命令。
 *
 * @author hwyz_leo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MallProductCategoryCmd {

    private String productId;

    private String categoryId;

    private String operator;
}
