package net.hwyz.iov.cloud.mkt.mall.service.application.service;

import net.hwyz.iov.cloud.edd.oss.api.service.ImageService;
import net.hwyz.iov.cloud.edd.oss.api.vo.request.GenerateImageUploadRequest;
import net.hwyz.iov.cloud.edd.oss.api.vo.response.ImageObjectResponse;
import net.hwyz.iov.cloud.edd.oss.api.vo.response.ImageUploadResponse;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallAssetCmd;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 素材上传应用服务单元测试（复用 EDD-OSS，§7）。
 *
 * @author hwyz_leo
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("素材上传应用服务")
class MallAssetAppServiceTest {

    @Mock
    private ImageService imageService;

    private MallAssetAppService assetAppService;

    @BeforeEach
    void setUp() {
        assetAppService = new MallAssetAppService(imageService);
    }

    @Test
    @DisplayName("申请上传返回预签名参数")
    void 申请上传() {
        when(imageService.generateUpload(any(GenerateImageUploadRequest.class)))
                .thenReturn(ImageUploadResponse.builder()
                        .objectId("obj_1").objectKey("mall/obj_1.jpg").uploadUrl("https://cos.example/put")
                        .httpMethod("PUT").contentType("image/jpeg").build());

        Map<String, Object> view = assetAppService.generate(MallAssetCmd.builder()
                .originalFilename("a.jpg").contentType("image/jpeg").size(1000L).build());

        assertEquals("obj_1", view.get("objectId"));
        assertEquals("https://cos.example/put", view.get("uploadUrl"));
    }

    @Test
    @DisplayName("非图片 MIME 与超限大小拒绝")
    void 参数校验() {
        MallException mime = assertThrows(MallException.class, () -> assetAppService.generate(
                MallAssetCmd.builder().originalFilename("a.gif").contentType("image/gif").size(100L).build()));
        assertEquals(MallErrorCode.MALL_INVALID_ARGUMENT.getCode(), mime.getErrorCode().getCode());

        MallException size = assertThrows(MallException.class, () -> assetAppService.generate(
                MallAssetCmd.builder().originalFilename("a.jpg").contentType("image/jpeg")
                        .size(11L * 1024 * 1024).build()));
        assertEquals(MallErrorCode.MALL_INVALID_ARGUMENT.getCode(), size.getErrorCode().getCode());
    }

    @Test
    @DisplayName("OSS 异常映射为 503 语义")
    void 外部异常() {
        when(imageService.generateUpload(any(GenerateImageUploadRequest.class)))
                .thenThrow(new RuntimeException("down"));
        MallException exception = assertThrows(MallException.class, () -> assetAppService.generate(
                MallAssetCmd.builder().originalFilename("a.jpg").contentType("image/jpeg").size(100L).build()));
        assertEquals(MallErrorCode.MALL_TEMPORARILY_UNAVAILABLE.getCode(),
                exception.getErrorCode().getCode());
    }

    @Test
    @DisplayName("完成上传返回可访问地址")
    void 完成上传() {
        when(imageService.completeUpload("obj_1")).thenReturn(ImageObjectResponse.builder()
                .objectId("obj_1").accessUrl("https://assets.example/a.jpg")
                .actualContentType("image/jpeg").actualSize(1000L).status("CONFIRMED").build());

        Map<String, Object> view = assetAppService.complete("obj_1");
        assertEquals("https://assets.example/a.jpg", view.get("accessUrl"));
    }
}
