package com.honeytoolbox.util;

import com.honeytoolbox.model.enums.ToolboxErrorCodeEnum;

/** 统一创建业务异常，避免不同应用服务重复定义错误码和异常类型。 */
public final class ServiceExceptionUtil {
    private ServiceExceptionUtil() {
    }

    /** 根据项目错误码创建业务异常。 */
    public static BusinessException exception(ToolboxErrorCodeEnum errorCode, String message) {
        return new BusinessException(errorCode.getCode(), message);
    }

    /** 为需要原始异常上下文的基础设施失败创建带 cause 的业务异常。 */
    public static BusinessException exception(ToolboxErrorCodeEnum errorCode, String message, Throwable cause) {
        return new BusinessException(errorCode.getCode(), message, cause);
    }

    /** 对齐规则中按整数错误码创建异常的用法。 */
    public static BusinessException exception0(int code, String message) {
        return new BusinessException(code, message);
    }
}
