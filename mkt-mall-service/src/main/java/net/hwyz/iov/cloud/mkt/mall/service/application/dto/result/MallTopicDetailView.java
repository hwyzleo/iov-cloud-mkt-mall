package net.hwyz.iov.cloud.mkt.mall.service.application.dto.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 专题详情视图（手机端，仅已上架商品）。
 *
 * @author hwyz_leo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MallTopicDetailView {

    private String topicId;

    private String name;

    private String summary;

    private MallImageView image;

    private Integer sortNo;

    private List<MallProductSummaryView> products;
}
