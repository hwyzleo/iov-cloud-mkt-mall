package net.hwyz.iov.cloud.mkt.mall.service.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * 商城收货地址（与登录用户绑定；手机号存原文，接口响应脱敏）。
 * <p>
 * MKT-MALL-DSN-CR-002 §3：省/市/区由 App 自行输入，商城不做行政区划校验；
 * 同一用户仅一条默认地址（数据库生成列唯一索引兜底）。
 *
 * @author hwyz_leo
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class MallAddress {

    private Long id;

    private String addressId;

    private String userId;

    private String receiverName;

    private String phone;

    private String province;

    private String city;

    private String district;

    private String detailAddress;

    private String tag;

    private Boolean isDefault;

    private String createBy;

    private Instant createTime;

    private String modifyBy;

    private Instant modifyTime;

    /**
     * 是否默认地址
     *
     * @return 是否默认
     */
    public boolean defaultAddress() {
        return Boolean.TRUE.equals(isDefault);
    }

    /**
     * 省市区 + 详细地址拼接快照
     *
     * @return 地址快照文本
     */
    public String fullAddress() {
        StringBuilder builder = new StringBuilder();
        appendSegment(builder, province);
        appendSegment(builder, city);
        appendSegment(builder, district);
        appendSegment(builder, detailAddress);
        return builder.toString();
    }

    private void appendSegment(StringBuilder builder, String segment) {
        if (segment == null || segment.isBlank()) {
            return;
        }
        builder.append(segment.trim());
    }
}
