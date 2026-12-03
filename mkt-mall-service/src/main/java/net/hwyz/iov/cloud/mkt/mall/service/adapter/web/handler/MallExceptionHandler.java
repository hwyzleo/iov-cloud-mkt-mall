package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.handler;

import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import net.hwyz.iov.cloud.framework.common.bean.ApiResponse;
import net.hwyz.iov.cloud.framework.common.exception.ErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * 商城子域异常处理器。
 * <p>
 * MKT-MALL-DSN-CR-001 §6：参数错误 400、内容/条目/订单不存在 404、未登录 401、
 * 状态或版本冲突 409、服务暂不可用 503；MKT-MALL-DSN-CR-002 §6 新增
 * 106011/106012 → 404、106013 → 409；响应体仍是平台统一错误包装（含 traceId），
 * 不返回部分订单或敏感内容。
 *
 * @author hwyz_leo
 */
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
public class MallExceptionHandler {

    /**
     * 商城子域业务异常
     *
     * @param exception 业务异常
     * @param response  HTTP 响应（写入 no-store，避免错误被缓存）
     * @return 统一错误包装
     */
    @ExceptionHandler(MallException.class)
    public ResponseEntity<ApiResponse<Void>> handleMallException(MallException exception,
                                                                HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
        ErrorCode errorCode = exception.getErrorCode();
        log.warn("商城子域业务异常: code={}, message={}", errorCode.getCode(), exception.getMessage());
        return ResponseEntity.status(statusOf(errorCode))
                .body(ApiResponse.fail(errorCode, exception.getMessage()));
    }

    /**
     * 请求体字段校验失败
     *
     * @param exception 校验异常
     * @return 400 + 参数校验错误码
     */
    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public ResponseEntity<ApiResponse<Void>> handleValidation(BindException exception) {
        String detail = exception.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .orElse("请求参数校验失败");
        return badRequest(detail);
    }

    /**
     * 缺少必填请求参数
     *
     * @param exception 缺参异常
     * @return 400 + 参数校验错误码
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponse<Void>> handleMissingParameter(MissingServletRequestParameterException exception) {
        return badRequest("缺少必填参数: " + exception.getParameterName());
    }

    /**
     * 参数类型不匹配
     *
     * @param exception 类型异常
     * @return 400 + 参数校验错误码
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException exception) {
        return badRequest("参数类型不合法: " + exception.getName());
    }

    /**
     * 请求体不可解析
     *
     * @param exception 解析异常
     * @return 400 + 参数校验错误码
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleUnreadable(HttpMessageNotReadableException exception) {
        log.warn("商城请求体解析失败: {}", exception.getMessage());
        return badRequest("请求体格式不合法");
    }

    private ResponseEntity<ApiResponse<Void>> badRequest(String detail) {
        log.warn("商城请求参数错误: {}", detail);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.fail(MallErrorCode.MALL_INVALID_ARGUMENT, detail));
    }

    private HttpStatus statusOf(ErrorCode errorCode) {
        String code = errorCode.getCode();
        if (MallErrorCode.MALL_UNAUTHENTICATED.getCode().equals(code)) {
            return HttpStatus.UNAUTHORIZED;
        }
        if (MallErrorCode.MALL_CONTENT_NOT_FOUND.getCode().equals(code)
                || MallErrorCode.MALL_CART_ITEM_NOT_FOUND.getCode().equals(code)
                || MallErrorCode.MALL_ORDER_NOT_FOUND.getCode().equals(code)
                || MallErrorCode.MALL_CATEGORY_NOT_FOUND.getCode().equals(code)
                || MallErrorCode.MALL_ADDRESS_NOT_FOUND.getCode().equals(code)) {
            return HttpStatus.NOT_FOUND;
        }
        if (MallErrorCode.MALL_PRODUCT_OFF_SALE.getCode().equals(code)
                || MallErrorCode.MALL_ORDER_STATE_CONFLICT.getCode().equals(code)
                || MallErrorCode.MALL_VERSION_CONFLICT.getCode().equals(code)
                || MallErrorCode.MALL_ADDRESS_CONFLICT.getCode().equals(code)) {
            return HttpStatus.CONFLICT;
        }
        if (MallErrorCode.MALL_ORDER_NO_GENERATION_FAILED.getCode().equals(code)
                || MallErrorCode.MALL_TEMPORARILY_UNAVAILABLE.getCode().equals(code)) {
            return HttpStatus.SERVICE_UNAVAILABLE;
        }
        return HttpStatus.BAD_REQUEST;
    }
}
