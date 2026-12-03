package net.hwyz.iov.cloud.mkt.mall.service.common.util;

import org.springframework.util.StringUtils;

/**
 * 手机号脱敏。
 * <p>
 * MKT-MALL-DSN-CR-002 §3.1 / INV-007：手机号存储原文供履约，接口响应统一脱敏；
 * 日志与操作留痕不记录手机号原文。
 *
 * @author hwyz_leo
 */
public final class MallPhoneMask {

    private static final String MASK = "****";

    private MallPhoneMask() {
    }

    /**
     * 脱敏手机号（保留前 3 后 4；超短号码整体遮蔽）
     *
     * @param phone 手机号原文
     * @return 脱敏手机号；空值返回 null
     */
    public static String mask(String phone) {
        if (!StringUtils.hasText(phone)) {
            return null;
        }
        String value = phone.trim();
        int length = value.length();
        if (length <= 4) {
            return MASK;
        }
        if (length < 7) {
            return value.charAt(0) + MASK + value.substring(length - 2);
        }
        return value.substring(0, 3) + MASK + value.substring(length - 4);
    }
}
