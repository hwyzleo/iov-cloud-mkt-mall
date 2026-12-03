package net.hwyz.iov.cloud.mkt.mall.service.infrastructure.sanitize;

import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallHtmlPolicy;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.SanitizedHtml;
import net.hwyz.iov.cloud.mkt.mall.service.domain.service.MallMediaValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 商品详情富文本清洗单元测试。
 *
 * @author hwyz_leo
 */
@DisplayName("商品详情富文本清洗")
class MallJsoupHtmlSanitizerTest {

    private static final String HOST = "openiov-1471221926.cos.ap-guangzhou.myqcloud.com";

    private MallJsoupHtmlSanitizer sanitizer;

    @BeforeEach
    void setUp() {
        MallMediaValidator validator = new MallMediaValidator(Set.of(HOST), Set.of(),
                Set.of(), Set.of(), 1024L);
        sanitizer = new MallJsoupHtmlSanitizer(new MallHtmlPolicy(2048, 2048), validator);
    }

    @Test
    @DisplayName("脚本与事件属性被移除，格式标签保留")
    void 清洗危险内容() {
        SanitizedHtml sanitized = sanitizer.sanitize("<p onclick=\"x()\">你好<strong>世界</strong>"
                + "<script>alert(1)</script></p>");
        assertFalse(sanitized.getBody().contains("script"));
        assertFalse(sanitized.getBody().contains("onclick"));
        assertTrue(sanitized.getBody().contains("<strong>世界</strong>"));
        assertEquals(64, sanitized.getContentHash().length());
    }

    @Test
    @DisplayName("白名单图片保留，非白名单图片拒绝")
    void 图片白名单() {
        SanitizedHtml sanitized = sanitizer.sanitize("<p>图<img src=\"https://" + HOST
                + "/a.jpg\" alt=\"a\"></p>");
        assertTrue(sanitized.getBody().contains("https://" + HOST + "/a.jpg"));
        assertThrows(MallException.class, () -> sanitizer.sanitize(
                "<p><img src=\"https://evil.example.com/a.jpg\"></p>"));
    }

    @Test
    @DisplayName("非 HTTPS 链接被剥离")
    void 链接协议() {
        SanitizedHtml sanitized = sanitizer.sanitize("<a href=\"javascript:alert(1)\">x</a>");
        assertFalse(sanitized.getBody().contains("javascript"));
    }

    @Test
    @DisplayName("空正文与超限拒绝")
    void 边界() {
        assertThrows(MallException.class, () -> sanitizer.sanitize("   "));
        MallJsoupHtmlSanitizer small = new MallJsoupHtmlSanitizer(
                new MallHtmlPolicy(8, 8),
                new MallMediaValidator(Set.of(HOST), Set.of(), Set.of(), Set.of(), 1024L));
        assertThrows(MallException.class, () -> small.sanitize("<p>0123456789</p>"));
    }
}
