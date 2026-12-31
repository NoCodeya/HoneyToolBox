package com.honeytoolbox.util;

/** 带有稳定业务错误码的异常，由全局异常处理器统一转换为 HTTP 响应。 */
public class BusinessException extends RuntimeException {
    private final int code;

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public BusinessException(int code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    /** 返回业务错误码，供异常处理器决定 HTTP 状态和响应错误标识。 */
    public int getCode() {
        return code;
    }
}
