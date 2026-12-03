package net.hwyz.iov.cloud.mkt.mall.service.domain.port;

import net.hwyz.iov.cloud.mkt.mall.service.domain.model.SanitizedHtml;

/**
 * 商品详情富文本清洗端口。
 *
 * @author hwyz_leo
 */
public interface MallHtmlSanitizer {

    /**
     * 清洗并校验富文本
     *
     * @param rawHtml 原始 HTML
     * @return 清洗结果
     */
    SanitizedHtml sanitize(String rawHtml);
}
