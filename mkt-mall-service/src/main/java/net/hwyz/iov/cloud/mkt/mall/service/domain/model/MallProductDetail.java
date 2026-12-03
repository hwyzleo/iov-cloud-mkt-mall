package net.hwyz.iov.cloud.mkt.mall.service.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * 商品富文本详情（清洗后的安全 HTML）。
 *
 * @author hwyz_leo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MallProductDetail {

    private String productId;

    private String contentType;

    private String body;

    private String contentHash;

    private String createBy;

    private Instant createTime;

    private String modifyBy;

    private Instant modifyTime;
}
