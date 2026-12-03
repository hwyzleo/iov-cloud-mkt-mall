package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.controller.mpt;

import lombok.RequiredArgsConstructor;
import net.hwyz.iov.cloud.framework.common.bean.ApiResponse;
import net.hwyz.iov.cloud.framework.security.annotation.RequiresPermissions;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallMetadataView;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallMetadataAppService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商城管理元数据（白名单与约束）。
 *
 * @author hwyz_leo
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mpt/mall/v1")
public class MptMallMetadataController {

    private final MallMetadataAppService metadataAppService;

    /**
     * 管理端商城元数据
     *
     * @return 元数据视图
     */
    @RequiresPermissions("mkt:mall:query")
    @GetMapping("/mall-metadata")
    public ApiResponse<MallMetadataView> metadata() {
        return ApiResponse.ok(metadataAppService.metadata());
    }
}
