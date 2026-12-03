package net.hwyz.iov.cloud.mkt.mall.service.common.exception;

import net.hwyz.iov.cloud.framework.common.exception.BusinessException;
import net.hwyz.iov.cloud.framework.common.exception.ErrorCode;

/**
 * 商城子域业务异常。
 * <p>
 * 携带统一错误码与可读明细；明细不得包含富文本正文、完整订单号以外的敏感信息。
 *
 * @author hwyz_leo
 */
public class MallException extends BusinessException {

    public MallException(ErrorCode errorCode) {
        super(errorCode);
    }

    public MallException(ErrorCode errorCode, String detail) {
        super(errorCode, detail);
    }

    public MallException(ErrorCode errorCode, Throwable cause) {
        super(errorCode, cause);
    }

    public MallException(ErrorCode errorCode, String detail, Throwable cause) {
        super(errorCode, detail);
        initCause(cause);
    }
}
