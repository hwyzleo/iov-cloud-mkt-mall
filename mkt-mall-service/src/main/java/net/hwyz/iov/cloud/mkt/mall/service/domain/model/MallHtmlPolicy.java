package net.hwyz.iov.cloud.mkt.mall.service.domain.model;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 商品详情富文本清洗策略（允许列表）。
 * <p>
 * 与协议正文不同，商品详情允许携带图片；图片地址必须命中服务端白名单。
 *
 * @author hwyz_leo
 */
public class MallHtmlPolicy {

    public static final String LINK_TAG = "a";

    public static final String LINK_HREF_ATTRIBUTE = "href";

    public static final String LINK_TITLE_ATTRIBUTE = "title";

    public static final String IMAGE_TAG = "img";

    public static final String IMAGE_SRC_ATTRIBUTE = "src";

    public static final String LINK_ALLOWED_PROTOCOL = "https";

    private static final Set<String> ALLOWED_TAGS;

    static {
        Set<String> tags = new LinkedHashSet<>();
        tags.add("p");
        tags.add("br");
        tags.add("strong");
        tags.add("b");
        tags.add("em");
        tags.add("i");
        tags.add("u");
        tags.add("s");
        tags.add("ul");
        tags.add("ol");
        tags.add("li");
        tags.add("h1");
        tags.add("h2");
        tags.add("h3");
        tags.add("h4");
        tags.add("h5");
        tags.add("h6");
        tags.add("blockquote");
        tags.add("pre");
        tags.add("code");
        tags.add("hr");
        tags.add("span");
        tags.add("div");
        tags.add("a");
        tags.add("img");
        tags.add("table");
        tags.add("thead");
        tags.add("tbody");
        tags.add("tr");
        tags.add("th");
        tags.add("td");
        tags.add("caption");
        ALLOWED_TAGS = Set.copyOf(tags);
    }

    private final int maxInputBytes;

    private final int maxOutputBytes;

    public MallHtmlPolicy(int maxInputBytes, int maxOutputBytes) {
        this.maxInputBytes = maxInputBytes;
        this.maxOutputBytes = maxOutputBytes;
    }

    public int getMaxInputBytes() {
        return maxInputBytes;
    }

    public int getMaxOutputBytes() {
        return maxOutputBytes;
    }

    public Set<String> allowedTags() {
        return ALLOWED_TAGS;
    }

    public boolean isAllowedTag(String tagName) {
        return ALLOWED_TAGS.contains(tagName);
    }

    public String sanitizerVersion() {
        return "mall-html-1";
    }
}
