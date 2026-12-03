package net.hwyz.iov.cloud.mkt.mall.service.application.dto.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

/**
 * 类目视图（两级树）。
 *
 * @author hwyz_leo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MallCategoryView {

    private String categoryId;

    private String categoryCode;

    private String name;

    private String parentId;

    private Integer level;

    private Integer sortNo;

    private String status;

    private Instant createdAt;

    private Instant updatedAt;

    private List<MallCategoryView> children;
}
