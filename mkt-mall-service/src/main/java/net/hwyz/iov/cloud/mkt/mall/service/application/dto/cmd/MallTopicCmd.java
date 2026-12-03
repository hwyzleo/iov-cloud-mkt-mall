package net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 专题新增/修改命令。
 *
 * @author hwyz_leo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MallTopicCmd {

    private String topicId;

    private String name;

    private String summary;

    private MallImageCommand image;

    private Integer sortNo;

    private String status;

    private List<MallTopicItemCmd> items;

    private String operator;
}
