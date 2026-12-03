package net.hwyz.iov.cloud.mkt.mall.service.application.service;

import lombok.RequiredArgsConstructor;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallMetadataView;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.OrderStatus;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ProductStatus;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.config.MallProperties;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 管理端商城元数据（白名单与约束）应用服务。
 *
 * @author hwyz_leo
 */
@Service
@RequiredArgsConstructor
public class MallMetadataAppService {

    private final MallProperties properties;

    /**
     * 管理端元数据
     *
     * @return 元数据视图
     */
    public MallMetadataView metadata() {
        return MallMetadataView.builder()
                .allowedImageHosts(List.copyOf(properties.getAllowedImageHosts()))
                .allowedH5Origins(List.copyOf(properties.getAllowedH5Origins()))
                .nativeRouteCodes(List.copyOf(properties.getNativeRouteCodes()))
                .nativeParamKeys(List.copyOf(properties.getNativeParamKeys()))
                .maxProductImages(properties.getMaxProductImages())
                .htmlMaxInputBytes(properties.getHtmlMaxInputBytes())
                .orderStatuses(Arrays.stream(OrderStatus.values()).map(Enum::name).toList())
                .productStatuses(Arrays.stream(ProductStatus.values()).map(Enum::name).toList())
                .build();
    }
}
