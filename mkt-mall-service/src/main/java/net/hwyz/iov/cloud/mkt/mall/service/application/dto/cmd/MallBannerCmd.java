package net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * 轮播图新增/修改命令。
 *
 * @author hwyz_leo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MallBannerCmd {

    private String bannerId;

    private String title;

    private MallImageCommand image;

    private MallTargetCommand target;

    private Integer sortNo;

    private String status;

    private Instant startAt;

    private Instant endAt;

    private String operator;
}
