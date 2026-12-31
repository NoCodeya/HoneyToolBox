package com.honeytoolbox.model.vo;

/**
 * 所有 JSON HTTP API 共用的响应信封，避免前端为不同接口分别判断响应格式。
 *
 * @param <T> 业务数据类型；无业务数据时可使用 {@code Void}
 */
public record CommonResult<T>(boolean success, T data, String message) {
    /** 构造成功响应。 */
    public static <T> CommonResult<T> ok(T data) {
        return new CommonResult<>(true, data, "ok");
    }

    /** 构造统一失败响应，调用方不需要感知异常对象本身。 */
    public static <T> CommonResult<T> fail(String message) {
        return new CommonResult<>(false, null, message);
    }
}
