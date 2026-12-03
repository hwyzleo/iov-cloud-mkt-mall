package net.hwyz.iov.cloud.mkt.mall.service.domain.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 订单号生成器单元测试（MKT-MALL-DSN-CR-001 §8）。
 *
 * @author hwyz_leo
 */
@DisplayName("订单号生成器")
class MallOrderNumberGeneratorTest {

    private static final Pattern FORMAT = Pattern.compile("^MO\\d{14}\\d{6}$");

    @Test
    @DisplayName("格式为 MO + 14 位 UTC 时间戳 + 6 位随机数字")
    void 格式() {
        MallOrderNumberGenerator generator = new MallOrderNumberGenerator();
        String orderNo = generator.generate(Instant.parse("2026-12-03T17:45:30Z"));
        assertTrue(FORMAT.matcher(orderNo).matches(), orderNo);
        assertEquals(22, orderNo.length());
        assertEquals("MO20261203174530", orderNo.substring(0, 16));
    }

    @Test
    @DisplayName("同一秒内尾号随机且可重复生成")
    void 同秒生成() {
        MallOrderNumberGenerator generator = new MallOrderNumberGenerator();
        Instant now = Instant.parse("2026-12-03T17:45:30Z");
        String first = generator.generate(now);
        String second = generator.generate(now);
        assertEquals(first.substring(0, 16), second.substring(0, 16));
        assertTrue(FORMAT.matcher(second).matches());
    }
}
