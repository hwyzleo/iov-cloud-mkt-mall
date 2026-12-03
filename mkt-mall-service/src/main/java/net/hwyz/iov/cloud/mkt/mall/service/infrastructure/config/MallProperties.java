package net.hwyz.iov.cloud.mkt.mall.service.infrastructure.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * 商城子域配置（白名单、富文本上限与分页参数）。
 * <p>
 * MKT-MALL-DSN-CR-001 §3 / §7：图片、H5 origin 与 NATIVE 路由均使用服务端白名单；
 * 白名单默认空表示“不允许任何外链”，由部署环境显式配置，避免安全默认被绕过。
 *
 * @author hwyz_leo
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "mall")
public class MallProperties {

    /**
     * 图片域名白名单（HTTPS host，可含端口）
     */
    private List<String> allowedImageHosts = new ArrayList<>();

    /**
     * H5 origin 白名单（https://host[:port]）
     */
    private List<String> allowedH5Origins = new ArrayList<>();

    /**
     * NATIVE 路由编码白名单
     */
    private List<String> nativeRouteCodes = new ArrayList<>();

    /**
     * NATIVE 受控参数键白名单
     */
    private List<String> nativeParamKeys = new ArrayList<>();

    /**
     * 富文本输入上限（字节）
     */
    private int htmlMaxInputBytes = 1024 * 1024;

    /**
     * 富文本输出上限（字节）
     */
    private int htmlMaxOutputBytes = 1024 * 1024;

    /**
     * 默认页大小
     */
    private int pageSizeDefault = 10;

    /**
     * 最大页大小
     */
    private int pageSizeMax = 50;

    /**
     * 商品图片张数上限
     */
    private int maxProductImages = 9;

    /**
     * 单张图片大小上限（字节）
     */
    private long imageMaxSizeBytes = 10L * 1024 * 1024;
}
