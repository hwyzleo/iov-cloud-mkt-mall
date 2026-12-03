package net.hwyz.iov.cloud.mkt.mall.service.domain.service;

import net.hwyz.iov.cloud.mkt.mall.service.common.enums.BannerTargetType;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
import net.hwyz.iov.cloud.mkt.mall.service.common.util.MallJson;
import org.springframework.util.StringUtils;

import java.net.URI;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 商城素材与跳转目标白名单校验器。
 * <p>
 * MKT-MALL-DSN-CR-001 §3 / §7：图片仅允许平台 EDD-OSS 域名；
 * H5 仅允许配置的 origin；NATIVE 仅允许配置的路由编码与参数键。
 *
 * @author hwyz_leo
 */
public class MallMediaValidator {

    private static final Set<String> ALLOWED_IMAGE_TYPES =
            Set.of("image/jpeg", "image/png", "image/webp");

    private static final int MAX_TARGET_PARAMS_BYTES = 2048;

    private final Set<String> allowedImageHosts;

    private final Set<String> allowedH5Origins;

    private final Set<String> nativeRouteCodes;

    private final Set<String> nativeParamKeys;

    private final long imageMaxSizeBytes;

    public MallMediaValidator(Set<String> allowedImageHosts, Set<String> allowedH5Origins,
                              Set<String> nativeRouteCodes, Set<String> nativeParamKeys,
                              long imageMaxSizeBytes) {
        this.allowedImageHosts = new HashSet<>(allowedImageHosts);
        this.allowedH5Origins = new HashSet<>(allowedH5Origins);
        this.nativeRouteCodes = new HashSet<>(nativeRouteCodes);
        this.nativeParamKeys = new HashSet<>(nativeParamKeys);
        this.imageMaxSizeBytes = imageMaxSizeBytes;
    }

    /**
     * 校验图片 URL 与元数据
     *
     * @param url    图片 URL
     * @param width  宽
     * @param height 高
     * @param mime   MIME
     * @param size   字节数
     * @param field  字段名
     */
    public void validateImage(String url, Integer width, Integer height, String mime, Long size, String field) {
        if (!isAllowedImageUrl(url)) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                    field + " 必须是白名单域名的 HTTPS 图片地址");
        }
        if (width == null || width <= 0 || height == null || height <= 0) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, field + " 宽高必须为正整数");
        }
        String normalizedMime = mime == null ? "" : mime.trim().toLowerCase(Locale.ROOT);
        if (!ALLOWED_IMAGE_TYPES.contains(normalizedMime)) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                    field + " 仅允许 JPEG / PNG / WebP");
        }
        if (size == null || size <= 0 || size > imageMaxSizeBytes) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                    field + " 大小必须在 1 字节到 " + imageMaxSizeBytes + " 字节之间");
        }
    }

    /**
     * 校验跳转目标
     *
     * @param type      跳转类型
     * @param refId     目标业务标识（PRODUCT/TOPIC）
     * @param url       H5 地址
     * @param routeCode NATIVE 路由编码
     * @param params    NATIVE 参数 JSON
     */
    public void validateTarget(BannerTargetType type, String refId, String url, String routeCode, String params) {
        if (type == null) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, "跳转类型不能为空");
        }
        switch (type) {
            case PRODUCT, TOPIC -> {
                if (!StringUtils.hasText(refId)) {
                    throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                            "商品/专题跳转必须指定 targetRefId");
                }
            }
            case H5 -> {
                if (!isAllowedH5Url(url)) {
                    throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                            "H5 跳转必须是白名单 origin 的 HTTPS 地址");
                }
            }
            case NATIVE -> {
                if (!StringUtils.hasText(routeCode) || !nativeRouteCodes.contains(routeCode.trim())) {
                    throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                            "NATIVE 路由编码不在白名单内");
                }
                validateNativeParams(params);
            }
            default -> throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, "跳转类型不支持");
        }
    }

    /**
     * 是否为白名单域名的绝对 HTTPS 图片地址
     *
     * @param url 地址
     * @return 是否允许
     */
    public boolean isAllowedImageUrl(String url) {
        URI uri = absoluteHttpsUri(url);
        if (uri == null) {
            return false;
        }
        String host = uri.getHost().toLowerCase(Locale.ROOT);
        String hostWithPort = uri.getPort() > 0 ? host + ":" + uri.getPort() : host;
        return allowedImageHosts.contains(host) || allowedImageHosts.contains(hostWithPort);
    }

    /**
     * 是否为白名单 origin 的绝对 HTTPS 地址
     *
     * @param url 地址
     * @return 是否允许
     */
    public boolean isAllowedH5Url(String url) {
        URI uri = absoluteHttpsUri(url);
        if (uri == null) {
            return false;
        }
        String origin = buildOrigin(uri);
        return allowedH5Origins.contains(origin);
    }

    private void validateNativeParams(String params) {
        Map<String, String> values = MallJson.readStringMap(params, "targetParams");
        for (String key : values.keySet()) {
            if (!nativeParamKeys.contains(key)) {
                throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                        "NATIVE 参数键不在白名单内: " + key);
            }
        }
        if (params != null && params.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > MAX_TARGET_PARAMS_BYTES) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, "targetParams 超过 2048 字节");
        }
    }

    private URI absoluteHttpsUri(String url) {
        if (!StringUtils.hasText(url)) {
            return null;
        }
        String trimmed = url.trim();
        if (trimmed.startsWith("//")) {
            return null;
        }
        for (int index = 0; index < trimmed.length(); index++) {
            char current = trimmed.charAt(index);
            if (Character.isWhitespace(current) || Character.isISOControl(current) || current == '\\') {
                return null;
            }
        }
        try {
            URI uri = URI.create(trimmed);
            boolean allowed = uri.isAbsolute()
                    && "https".equalsIgnoreCase(uri.getScheme())
                    && StringUtils.hasText(uri.getHost());
            return allowed ? uri : null;
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    private String buildOrigin(URI uri) {
        String scheme = uri.getScheme().toLowerCase(Locale.ROOT);
        String host = uri.getHost().toLowerCase(Locale.ROOT);
        return uri.getPort() > 0 ? scheme + "://" + host + ":" + uri.getPort() : scheme + "://" + host;
    }
}
