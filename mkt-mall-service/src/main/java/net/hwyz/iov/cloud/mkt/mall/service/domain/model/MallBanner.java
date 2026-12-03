package net.hwyz.iov.cloud.mkt.mall.service.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.BannerTargetType;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ContentStatus;

import java.time.Instant;

/**
 * 商城广告轮播图。
 *
 * @author hwyz_leo
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class MallBanner {

    private Long id;

    private String bannerId;

    private String title;

    private String imageUrl;

    private Integer imageWidth;

    private Integer imageHeight;

    private String imageMime;

    private Long imageSize;

    private BannerTargetType targetType;

    private String targetRefId;

    private String targetUrl;

    private String targetRouteCode;

    private String targetParams;

    private Integer sortNo;

    private ContentStatus status;

    private Instant startAt;

    private Instant endAt;

    private String createBy;

    private Instant createTime;

    private String modifyBy;

    private Instant modifyTime;
}
