package net.hwyz.iov.cloud.mkt.mall.service.domain.service;

import net.hwyz.iov.cloud.mkt.mall.service.common.enums.BannerTargetType;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 素材与跳转目标白名单校验单元测试。
 *
 * @author hwyz_leo
 */
@DisplayName("素材与跳转白名单")
class MallMediaValidatorTest {

    private static final String HOST = "openiov-1471221926.cos.ap-guangzhou.myqcloud.com";

    private MallMediaValidator validator;

    @BeforeEach
    void setUp() {
        validator = new MallMediaValidator(Set.of(HOST), Set.of("https://h5.example.com"),
                Set.of("mallTopic"), Set.of("id"), 1024L);
    }

    @Test
    @DisplayName("白名单 HTTPS 图片通过")
    void 合法图片() {
        assertDoesNotThrow(() -> validator.validateImage("https://" + HOST + "/a.jpg",
                100, 100, "image/jpeg", 100L, "图片"));
        assertTrue(validator.isAllowedImageUrl("https://" + HOST + "/a.png"));
    }

    @Test
    @DisplayName("非白名单域名/HTTP/非法元数据拒绝")
    void 非法图片() {
        assertThrows(MallException.class, () -> validator.validateImage("http://" + HOST + "/a.jpg",
                100, 100, "image/jpeg", 100L, "图片"));
        assertThrows(MallException.class, () -> validator.validateImage("https://evil.example.com/a.jpg",
                100, 100, "image/jpeg", 100L, "图片"));
        assertThrows(MallException.class, () -> validator.validateImage("https://" + HOST + "/a.jpg",
                0, 100, "image/jpeg", 100L, "图片"));
        assertThrows(MallException.class, () -> validator.validateImage("https://" + HOST + "/a.gif",
                100, 100, "image/gif", 100L, "图片"));
        assertThrows(MallException.class, () -> validator.validateImage("https://" + HOST + "/a.jpg",
                100, 100, "image/jpeg", 2048L, "图片"));
        assertFalse(validator.isAllowedImageUrl("//" + HOST + "/a.jpg"));
    }

    @Test
    @DisplayName("商品/专题跳转必须带目标标识")
    void 商品专题目标() {
        assertDoesNotThrow(() -> validator.validateTarget(BannerTargetType.PRODUCT, "mp_1",
                null, null, null));
        assertThrows(MallException.class, () -> validator.validateTarget(BannerTargetType.PRODUCT,
                null, null, null, null));
    }

    @Test
    @DisplayName("H5 必须命中 origin 白名单")
    void H5目标() {
        assertDoesNotThrow(() -> validator.validateTarget(BannerTargetType.H5, null,
                "https://h5.example.com/page", null, null));
        assertThrows(MallException.class, () -> validator.validateTarget(BannerTargetType.H5, null,
                "https://evil.example.com/page", null, null));
    }

    @Test
    @DisplayName("NATIVE 路由与参数键必须命中白名单")
    void NATIVE目标() {
        assertDoesNotThrow(() -> validator.validateTarget(BannerTargetType.NATIVE, null,
                null, "mallTopic", "{\"id\":\"mt_1\"}"));
        assertThrows(MallException.class, () -> validator.validateTarget(BannerTargetType.NATIVE, null,
                null, "unknownRoute", null));
        assertThrows(MallException.class, () -> validator.validateTarget(BannerTargetType.NATIVE, null,
                null, "mallTopic", "{\"token\":\"x\"}"));
        assertThrows(MallException.class, () -> validator.validateTarget(BannerTargetType.NATIVE, null,
                null, "mallTopic", "[1,2]"));
    }
}
