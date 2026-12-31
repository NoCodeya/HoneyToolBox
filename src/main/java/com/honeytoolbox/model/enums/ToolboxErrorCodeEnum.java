package com.honeytoolbox.model.enums;

/** 工具箱应用对外使用的稳定错误码，避免把底层异常类型泄漏给 API 调用方。 */
public enum ToolboxErrorCodeEnum {
    /** 请求参数或上传文件不符合当前工具的业务限制。 */
    BAD_REQUEST(400),
    /** 应用内部处理失败，客户端只获得通用错误提示。 */
    INTERNAL_ERROR(500);

    private final int code;

    ToolboxErrorCodeEnum(int code) {
        this.code = code;
    }

    /** 返回对外错误码。 */
    public int getCode() {
        return code;
    }
}
