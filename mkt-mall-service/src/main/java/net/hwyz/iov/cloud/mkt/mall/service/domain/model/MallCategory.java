package net.hwyz.iov.cloud.mkt.mall.service.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ContentStatus;

import java.time.Instant;

/**
 * 商城类目（两级树；商品归属唯一末级类目）。
 * <p>
 * MKT-MALL-DSN-CR-002 §1.1：parent_id = '0' 表示一级类目；
 * 停用/下架类目及其子类目不向手机端返回。
 *
 * @author hwyz_leo
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class MallCategory {

    /**
     * 一级类目的父标识
     */
    public static final String ROOT_PARENT_ID = "0";

    /**
     * 一级类目层级
     */
    public static final int LEVEL_ONE = 1;

    /**
     * 二级类目层级
     */
    public static final int LEVEL_TWO = 2;

    private Long id;

    private String categoryId;

    private String categoryCode;

    private String name;

    private String parentId;

    private Integer level;

    private Integer sortNo;

    private ContentStatus status;

    private String createBy;

    private Instant createTime;

    private String modifyBy;

    private Instant modifyTime;

    /**
     * 是否为一级类目
     *
     * @return 是否一级
     */
    public boolean levelOne() {
        return level != null && level == LEVEL_ONE;
    }

    /**
     * 是否已启用
     *
     * @return 是否启用
     */
    public boolean enabled() {
        return status == ContentStatus.ENABLED;
    }

    /**
     * 按字段修改并写入审计
     *
     * @param newName   类目名称
     * @param newSortNo 排序
     * @param newStatus 启停状态
     * @param operator  操作人
     * @param now       服务端时间
     * @return 修改后的类目
     */
    public MallCategory updated(String newName, Integer newSortNo, ContentStatus newStatus,
                                String operator, Instant now) {
        return toBuilder()
                .name(newName)
                .sortNo(newSortNo)
                .status(newStatus)
                .modifyBy(operator)
                .modifyTime(now)
                .build();
    }
}
