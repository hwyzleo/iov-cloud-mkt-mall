package net.hwyz.iov.cloud.mkt.mall.service.application.dto.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 管理端商城元数据视图（白名单与约束）。
 *
 * @author hwyz_leo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MallMetadataView {

    private List<String> allowedImageHosts;

    private List<String> allowedH5Origins;

    private List<String> nativeRouteCodes;

    private List<String> nativeParamKeys;

    private int maxProductImages;

    private int htmlMaxInputBytes;

    private List<String> orderStatuses;

    private List<String> productStatuses;
}
