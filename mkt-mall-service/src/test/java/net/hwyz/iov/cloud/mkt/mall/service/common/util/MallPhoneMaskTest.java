package net.hwyz.iov.cloud.mkt.mall.service.common.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * 手机号脱敏单元测试（MKT-MALL-DSN-CR-002 §3.1 / INV-007）。
 *
 * @author hwyz_leo
 */
@DisplayName("手机号脱敏")
class MallPhoneMaskTest {

    @Test
    @DisplayName("标准手机号保留前 3 后 4")
    void 标准手机号() {
        assertEquals("138****1234", MallPhoneMask.mask("13800001234"));
        assertEquals("138****1234", MallPhoneMask.mask(" 13800001234 "));
    }

    @Test
    @DisplayName("空值返回 null")
    void 空值() {
        assertNull(MallPhoneMask.mask(null));
        assertNull(MallPhoneMask.mask("  "));
    }

    @Test
    @DisplayName("超短号码整体遮蔽")
    void 超短号码() {
        assertEquals("****", MallPhoneMask.mask("1234"));
        assertEquals("1****56", MallPhoneMask.mask("123456"));
    }
}
