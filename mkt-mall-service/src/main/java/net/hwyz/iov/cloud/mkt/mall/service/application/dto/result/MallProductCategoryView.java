package net.hwyz.iov.cloud.mkt.mall.service.application.dto.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 商品类目归属视图（管理端编辑回显）。
 *
 * @author hwyz_leo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MallProductCategoryView {

    private String productId;

    private String categoryId;

    private String categoryCode;

    private String categoryName;

    private Integer level;

    /**
     * 类目路径（一级 / 二级）；未归属时为 null
     */
    private String categoryPath;
}
