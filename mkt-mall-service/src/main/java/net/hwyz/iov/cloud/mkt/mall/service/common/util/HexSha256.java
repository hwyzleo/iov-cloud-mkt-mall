package net.hwyz.iov.cloud.mkt.mall.service.common.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * SHA-256 摘要工具（十六进制小写）。
 *
 * @author hwyz_leo
 */
public final class HexSha256 {

    private static final char[] HEX = "0123456789abcdef".toCharArray();

    private HexSha256() {
    }

    /**
     * 计算 UTF-8 文本的 SHA-256 摘要
     *
     * @param value 文本
     * @return 64 位十六进制摘要
     */
    public static String hash(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            char[] chars = new char[digest.length * 2];
            for (int index = 0; index < digest.length; index++) {
                int current = digest[index] & 0xFF;
                chars[index * 2] = HEX[current >>> 4];
                chars[index * 2 + 1] = HEX[current & 0x0F];
            }
            return new String(chars);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 不可用", exception);
        }
    }
}
