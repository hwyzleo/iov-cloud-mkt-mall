package net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 轮播图跳转目标命令。
 *
 * @author hwyz_leo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MallTargetCommand {

    private String type;

    private String refId;

    private String url;

    private String routeCode;

    private String params;
}
