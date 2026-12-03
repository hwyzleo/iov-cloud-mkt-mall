package net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 类目维护命令。
 *
 * @author hwyz_leo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MallCategoryCmd {

    private String categoryId;

    private String categoryCode;

    private String name;

    /**
     * 父类目标识；'0' 或空表示一级类目（创建后不可变更）
     */
    private String parentId;

    private Integer sortNo;

    private String status;

    private String operator;
}
