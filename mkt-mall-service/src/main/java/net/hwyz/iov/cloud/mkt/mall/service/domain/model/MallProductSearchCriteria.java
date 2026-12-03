package net.hwyz.iov.cloud.mkt.mall.service.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ProductStatus;

/**
 * 管理端商品检索条件。
 *
 * @author hwyz_leo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MallProductSearchCriteria {

    private ProductStatus status;

    private String keyword;

    private int page;

    private int size;
}
