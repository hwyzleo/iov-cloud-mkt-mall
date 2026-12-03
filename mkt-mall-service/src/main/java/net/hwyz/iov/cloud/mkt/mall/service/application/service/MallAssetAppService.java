package net.hwyz.iov.cloud.mkt.mall.service.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.hwyz.iov.cloud.edd.oss.api.service.ImageService;
import net.hwyz.iov.cloud.edd.oss.api.vo.request.GenerateImageUploadRequest;
import net.hwyz.iov.cloud.edd.oss.api.vo.response.ImageObjectResponse;
import net.hwyz.iov.cloud.edd.oss.api.vo.response.ImageUploadResponse;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallAssetCmd;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
import net.hwyz.iov.cloud.mkt.mall.service.common.util.MallGuard;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 商城素材上传应用服务。
 * <p>
 * MKT-MALL-DSN-CR-001 §7：商城不新建对象存储，素材二进制复用 EDD-OSS；
 * 由商城服务作为调用方申请、完成上传，管理端只拿到预签名地址并直传 COS，
 * 商城最终保存 URL 与宽高/MIME/大小。
 *
 * @author hwyz_leo
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallAssetAppService {

    private static final Set<String> ALLOWED_CONTENT_TYPES =
            Set.of("image/jpeg", "image/png", "image/webp");

    private static final long MAX_SIZE_BYTES = 10L * 1024 * 1024;

    private final ImageService imageService;

    /**
     * 申请素材上传（调用方服务名为 mkt-mall）
     *
     * @param cmd 申请命令
     * @return 预签名上传参数
     */
    public Map<String, Object> generate(MallAssetCmd cmd) {
        String filename = MallGuard.requireText(cmd.getOriginalFilename(), "文件名", 255);
        String mime = cmd.getContentType() == null ? "" : cmd.getContentType().trim().toLowerCase(Locale.ROOT);
        if (!ALLOWED_CONTENT_TYPES.contains(mime)) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, "仅允许 JPEG / PNG / WebP 图片");
        }
        if (cmd.getSize() == null || cmd.getSize() <= 0 || cmd.getSize() > MAX_SIZE_BYTES) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                    "图片大小必须在 1 字节到 10MB 之间");
        }
        try {
            ImageUploadResponse upload = imageService.generateUpload(GenerateImageUploadRequest.builder()
                    .originalFilename(filename)
                    .contentType(mime)
                    .size(cmd.getSize())
                    .build());
            if (upload == null || !StringUtils.hasText(upload.getObjectId())
                    || !StringUtils.hasText(upload.getUploadUrl())) {
                throw new MallException(MallErrorCode.MALL_TEMPORARILY_UNAVAILABLE,
                        "素材服务未返回有效上传任务");
            }
            Map<String, Object> view = new LinkedHashMap<>();
            view.put("objectId", upload.getObjectId());
            view.put("objectKey", upload.getObjectKey());
            view.put("uploadUrl", upload.getUploadUrl());
            view.put("httpMethod", upload.getHttpMethod());
            view.put("contentType", upload.getContentType());
            view.put("expiresAt", upload.getExpiresAt());
            log.info("商城素材上传任务创建成功: objectId={}, contentType={}, size={}",
                    upload.getObjectId(), mime, cmd.getSize());
            return view;
        } catch (MallException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            log.error("商城素材上传任务创建失败: filename={}, contentType={}, size={}, message={}",
                    filename, mime, cmd.getSize(), exception.getMessage());
            throw new MallException(MallErrorCode.MALL_TEMPORARILY_UNAVAILABLE,
                    "素材服务暂不可用，请稍后重试", exception);
        }
    }

    /**
     * 完成素材上传确认
     *
     * @param objectId 上传任务标识
     * @return 已确认素材信息
     */
    public Map<String, Object> complete(String objectId) {
        String id = MallGuard.requireText(objectId, "上传任务标识", 64);
        try {
            ImageObjectResponse image = imageService.completeUpload(id);
            if (image == null || !StringUtils.hasText(image.getAccessUrl())) {
                throw new MallException(MallErrorCode.MALL_TEMPORARILY_UNAVAILABLE,
                        "素材服务未返回可访问地址");
            }
            Map<String, Object> view = new LinkedHashMap<>();
            view.put("objectId", image.getObjectId());
            view.put("objectKey", image.getObjectKey());
            view.put("accessUrl", image.getAccessUrl());
            view.put("contentType", image.getActualContentType());
            view.put("size", image.getActualSize());
            view.put("status", image.getStatus());
            log.info("商城素材上传确认成功: objectId={}, contentType={}, size={}",
                    image.getObjectId(), image.getActualContentType(), image.getActualSize());
            return view;
        } catch (MallException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            log.error("商城素材上传确认失败: objectId={}, message={}", id, exception.getMessage());
            throw new MallException(MallErrorCode.MALL_TEMPORARILY_UNAVAILABLE,
                    "素材上传确认失败，请重试", exception);
        }
    }
}
