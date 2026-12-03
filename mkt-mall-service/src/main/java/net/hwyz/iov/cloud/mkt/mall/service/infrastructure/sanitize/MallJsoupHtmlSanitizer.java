package net.hwyz.iov.cloud.mkt.mall.service.infrastructure.sanitize;

import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
import net.hwyz.iov.cloud.mkt.mall.service.common.util.HexSha256;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallHtmlPolicy;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.SanitizedHtml;
import net.hwyz.iov.cloud.mkt.mall.service.domain.port.MallHtmlSanitizer;
import net.hwyz.iov.cloud.mkt.mall.service.domain.service.MallMediaValidator;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Attribute;
import org.jsoup.nodes.Comment;
import org.jsoup.nodes.DataNode;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Entities;
import org.jsoup.nodes.Node;
import org.jsoup.safety.Safelist;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * 基于 jsoup 解析器与允许列表的商品详情富文本清洗实现。
 * <p>
 * 危险节点连同载荷整体移除；不在允许列表中的普通格式标签降级为可见文本；
 * 属性默认全部禁止，链接仅允许绝对 HTTPS href，图片仅允许白名单域名的 HTTPS src；
 * 先校验 UTF-8 与输入大小，再解析清洗与确定性序列化，最后校验输出大小与非空。
 *
 * @author hwyz_leo
 */
public class MallJsoupHtmlSanitizer implements MallHtmlSanitizer {

    private static final String REPLACEMENT_CHARACTER = "\uFFFD";

    private static final Set<String> DANGEROUS_TAGS;

    static {
        Set<String> tags = new LinkedHashSet<>();
        Collections.addAll(tags,
                "script", "style", "iframe", "frame", "frameset", "object", "embed", "applet",
                "form", "input", "button", "textarea", "select", "option", "optgroup", "label",
                "picture", "source", "video", "audio", "track", "map", "area", "canvas",
                "svg", "math", "link", "meta", "base", "template", "noscript", "title", "head",
                "marquee", "plaintext", "xml", "dialog", "slot", "portal", "fencedframe");
        DANGEROUS_TAGS = Collections.unmodifiableSet(tags);
    }

    private final MallHtmlPolicy policy;

    private final MallMediaValidator mediaValidator;

    private final Safelist safelist;

    public MallJsoupHtmlSanitizer(MallHtmlPolicy policy, MallMediaValidator mediaValidator) {
        this.policy = policy;
        this.mediaValidator = mediaValidator;
        this.safelist = buildSafelist(policy);
    }

    @Override
    public SanitizedHtml sanitize(String rawHtml) {
        String normalizedInput = validateAndNormalize(rawHtml);
        Document document = Jsoup.parseBodyFragment(normalizedInput);
        document.outputSettings(new Document.OutputSettings()
                .prettyPrint(false)
                .escapeMode(Entities.EscapeMode.base)
                .charset(StandardCharsets.UTF_8));
        cleanChildren(document.body());

        String body = document.body().html();
        if (body.trim().isEmpty()) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, "清洗后商品详情没有有效内容");
        }
        if (byteLength(body) > policy.getMaxOutputBytes()) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                    "清洗后商品详情超过上限 " + policy.getMaxOutputBytes() + " 字节");
        }
        return SanitizedHtml.builder()
                .body(body)
                .contentHash(HexSha256.hash(body))
                .sanitizerVersion(policy.sanitizerVersion())
                .build();
    }

    private String validateAndNormalize(String rawHtml) {
        if (rawHtml == null) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, "商品详情不能为空");
        }
        if (rawHtml.indexOf(REPLACEMENT_CHARACTER) >= 0) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, "商品详情不是合法 UTF-8 文本");
        }
        String normalized = rawHtml.replace("\r\n", "\n").replace('\r', '\n');
        if (normalized.trim().isEmpty()) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, "商品详情不能为空");
        }
        if (byteLength(normalized) > policy.getMaxInputBytes()) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                    "商品详情超过上限 " + policy.getMaxInputBytes() + " 字节");
        }
        return normalized;
    }

    private void cleanChildren(Element parent) {
        for (Node child : new ArrayList<>(parent.childNodes())) {
            if (child instanceof Comment || child instanceof DataNode) {
                child.remove();
                continue;
            }
            if (!(child instanceof Element element)) {
                continue;
            }
            String tagName = element.tagName().toLowerCase(Locale.ROOT);
            if (DANGEROUS_TAGS.contains(tagName)) {
                element.remove();
                continue;
            }
            if (!policy.isAllowedTag(tagName)) {
                cleanChildren(element);
                element.unwrap();
                continue;
            }
            cleanAttributes(tagName, element);
            cleanChildren(element);
        }
    }

    private void cleanAttributes(String tagName, Element element) {
        List<Attribute> attributes = new ArrayList<>(element.attributes().asList());
        for (Attribute attribute : attributes) {
            if (!safelist.isSafeAttribute(tagName, element, attribute)) {
                element.removeAttr(attribute.getKey());
            }
        }
        if (MallHtmlPolicy.LINK_TAG.equals(tagName) && element.hasAttr(MallHtmlPolicy.LINK_HREF_ATTRIBUTE)) {
            String href = element.attr(MallHtmlPolicy.LINK_HREF_ATTRIBUTE).trim();
            if (!isAbsoluteHttps(href)) {
                element.removeAttr(MallHtmlPolicy.LINK_HREF_ATTRIBUTE);
            }
        }
        if (MallHtmlPolicy.IMAGE_TAG.equals(tagName)) {
            String src = element.attr(MallHtmlPolicy.IMAGE_SRC_ATTRIBUTE).trim();
            if (!mediaValidator.isAllowedImageUrl(src)) {
                throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                        "商品详情图片地址必须命中服务端图片白名单");
            }
        }
    }

    private boolean isAbsoluteHttps(String href) {
        if (href.isEmpty() || href.startsWith("//")) {
            return false;
        }
        for (int index = 0; index < href.length(); index++) {
            char current = href.charAt(index);
            if (Character.isWhitespace(current) || Character.isISOControl(current) || current == '\\') {
                return false;
            }
        }
        try {
            URI uri = URI.create(href);
            return uri.isAbsolute()
                    && MallHtmlPolicy.LINK_ALLOWED_PROTOCOL.equalsIgnoreCase(uri.getScheme())
                    && uri.getHost() != null
                    && !uri.getHost().isEmpty();
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    private int byteLength(String value) {
        return value.getBytes(StandardCharsets.UTF_8).length;
    }

    private static Safelist buildSafelist(MallHtmlPolicy policy) {
        Safelist allow = new Safelist();
        for (String tag : policy.allowedTags()) {
            if (MallHtmlPolicy.LINK_TAG.equals(tag)) {
                allow.addTags(tag)
                        .addAttributes(tag, MallHtmlPolicy.LINK_HREF_ATTRIBUTE,
                                MallHtmlPolicy.LINK_TITLE_ATTRIBUTE)
                        .addProtocols(tag, MallHtmlPolicy.LINK_HREF_ATTRIBUTE,
                                MallHtmlPolicy.LINK_ALLOWED_PROTOCOL);
            } else if (MallHtmlPolicy.IMAGE_TAG.equals(tag)) {
                allow.addTags(tag)
                        .addAttributes(tag, MallHtmlPolicy.IMAGE_SRC_ATTRIBUTE, "alt", "width", "height")
                        .addProtocols(tag, MallHtmlPolicy.IMAGE_SRC_ATTRIBUTE,
                                MallHtmlPolicy.LINK_ALLOWED_PROTOCOL);
            } else {
                allow.addTags(tag);
            }
        }
        return allow;
    }
}
