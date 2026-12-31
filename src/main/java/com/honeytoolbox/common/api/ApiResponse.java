package com.honeytoolbox.common.api;

/**
 * 所有 HTTP API 共用的响应信封，避免前端为不同接口分别判断响应格式。
 *
 * @param <T> 业务数据类型；无业务数据时可使用 {@code Void}
 */
public record ApiResponse<T>(boolean success, T data, String message) {
    /** 构造成功响应；错误响应由统一异常处理器生成。 */
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, "ok");
    }
}
