package net.hwyz.iov.cloud.mkt.mall.service.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ContentStatus;

import java.time.Instant;
import java.util.List;

/**
 * 商品专题。
 *
 * @author hwyz_leo
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class MallTopic {

    private Long id;

    private String topicId;

    private String name;

    private String summary;

    private String imageUrl;

    private Integer imageWidth;

    private Integer imageHeight;

    private String imageMime;

    private Long imageSize;

    private Integer sortNo;

    private ContentStatus status;

    private String createBy;

    private Instant createTime;

    private String modifyBy;

    private Instant modifyTime;

    private List<MallTopicItem> items;
}
