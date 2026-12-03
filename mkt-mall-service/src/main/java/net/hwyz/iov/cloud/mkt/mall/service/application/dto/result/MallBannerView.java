package net.hwyz.iov.cloud.mkt.mall.service.application.dto.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * 广告轮播图视图。
 *
 * @author hwyz_leo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MallBannerView {

    private String bannerId;

    private String title;

    private MallImageView image;

    private MallTargetView target;

    private Integer sortNo;

    private String status;

    private Instant startAt;

    private Instant endAt;

    private Instant createdAt;

    private Instant updatedAt;
}
