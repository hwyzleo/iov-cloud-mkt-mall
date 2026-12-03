package net.hwyz.iov.cloud.mkt.mall.service.infrastructure.config;

import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallHtmlPolicy;
import net.hwyz.iov.cloud.mkt.mall.service.domain.port.MallHtmlSanitizer;
import net.hwyz.iov.cloud.mkt.mall.service.domain.service.MallMediaValidator;
import net.hwyz.iov.cloud.mkt.mall.service.domain.service.MallOrderNumberGenerator;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.sanitize.MallJsoupHtmlSanitizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.util.HashSet;

/**
 * 商城域层对象装配。
 * <p>
 * 域层不依赖 Spring：清洗策略、白名单校验器与订单号生成器由本配置显式装配为 Bean；
 * 统一注入 UTC Clock，便于集成测试使用可控时钟验证订单号与时间字段。
 *
 * @author hwyz_leo
 */
@Configuration
public class MallDomainConfig {

    /**
     * 商品详情富文本清洗策略
     *
     * @param properties 商城配置
     * @return 允许列表策略
     */
    @Bean
    public MallHtmlPolicy mallHtmlPolicy(MallProperties properties) {
        return new MallHtmlPolicy(properties.getHtmlMaxInputBytes(), properties.getHtmlMaxOutputBytes());
    }

    /**
     * 图片、H5 与 NATIVE 白名单校验器
     *
     * @param properties 商城配置
     * @return 校验器
     */
    @Bean
    public MallMediaValidator mallMediaValidator(MallProperties properties) {
        return new MallMediaValidator(new HashSet<>(properties.getAllowedImageHosts()),
                new HashSet<>(properties.getAllowedH5Origins()),
                new HashSet<>(properties.getNativeRouteCodes()),
                new HashSet<>(properties.getNativeParamKeys()),
                properties.getImageMaxSizeBytes());
    }

    /**
     * 商品详情富文本清洗器
     *
     * @param policy         清洗策略
     * @param mediaValidator 白名单校验器
     * @return 清洗端口实现
     */
    @Bean
    public MallHtmlSanitizer mallHtmlSanitizer(MallHtmlPolicy policy, MallMediaValidator mediaValidator) {
        return new MallJsoupHtmlSanitizer(policy, mediaValidator);
    }

    /**
     * 订单号生成器
     *
     * @return 生成器
     */
    @Bean
    public MallOrderNumberGenerator mallOrderNumberGenerator() {
        return new MallOrderNumberGenerator();
    }

    /**
     * 业务时钟（全 UTC；集成测试可替换为固定时钟）
     *
     * @return UTC 时钟
     */
    @Bean
    public Clock mallClock() {
        return Clock.systemUTC();
    }
}
