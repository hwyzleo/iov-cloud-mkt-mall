package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.handler;

import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 商城异常 HTTP 映射单元测试。
 *
 * @author hwyz_leo
 */
@DisplayName("商城异常映射")
class MallExceptionHandlerTest {

    private final MallExceptionHandler handler = new MallExceptionHandler();

    @Test
    @DisplayName("错误码映射 401/404/409/503/400（含 CR-002 新增 106011～106013）")
    void 映射() {
        assertStatus(MallErrorCode.MALL_UNAUTHENTICATED, HttpStatus.UNAUTHORIZED);
        assertStatus(MallErrorCode.MALL_CONTENT_NOT_FOUND, HttpStatus.NOT_FOUND);
        assertStatus(MallErrorCode.MALL_CART_ITEM_NOT_FOUND, HttpStatus.NOT_FOUND);
        assertStatus(MallErrorCode.MALL_ORDER_NOT_FOUND, HttpStatus.NOT_FOUND);
        assertStatus(MallErrorCode.MALL_CATEGORY_NOT_FOUND, HttpStatus.NOT_FOUND);
        assertStatus(MallErrorCode.MALL_ADDRESS_NOT_FOUND, HttpStatus.NOT_FOUND);
        assertStatus(MallErrorCode.MALL_PRODUCT_OFF_SALE, HttpStatus.CONFLICT);
        assertStatus(MallErrorCode.MALL_ORDER_STATE_CONFLICT, HttpStatus.CONFLICT);
        assertStatus(MallErrorCode.MALL_VERSION_CONFLICT, HttpStatus.CONFLICT);
        assertStatus(MallErrorCode.MALL_ADDRESS_CONFLICT, HttpStatus.CONFLICT);
        assertStatus(MallErrorCode.MALL_ORDER_NO_GENERATION_FAILED, HttpStatus.SERVICE_UNAVAILABLE);
        assertStatus(MallErrorCode.MALL_TEMPORARILY_UNAVAILABLE, HttpStatus.SERVICE_UNAVAILABLE);
        assertStatus(MallErrorCode.MALL_INVALID_ARGUMENT, HttpStatus.BAD_REQUEST);
    }

    private void assertStatus(MallErrorCode errorCode, HttpStatus expected) {
        MockHttpServletResponse response = new MockHttpServletResponse();
        ResponseEntity<?> entity = handler.handleMallException(new MallException(errorCode, "detail"), response);
        assertEquals(expected, entity.getStatusCode());
        assertEquals("no-store", response.getHeader("Cache-Control"));
        assertEquals(errorCode.getCode(), ((net.hwyz.iov.cloud.framework.common.bean.ApiResponse<?>)
                entity.getBody()).getCode());
    }
}
