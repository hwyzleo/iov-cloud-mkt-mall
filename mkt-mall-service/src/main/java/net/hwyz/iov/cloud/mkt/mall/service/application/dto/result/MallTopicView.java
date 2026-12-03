package net.hwyz.iov.cloud.mkt.mall.service.application.dto.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

/**
 * 专题视图（管理端，含条目）。
 *
 * @author hwyz_leo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MallTopicView {

    private String topicId;

    private String name;

    private String summary;

    private MallImageView image;

    private Integer sortNo;

    private String status;

    private List<MallTopicItemView> items;

    private Instant createdAt;

    private Instant updatedAt;
}
