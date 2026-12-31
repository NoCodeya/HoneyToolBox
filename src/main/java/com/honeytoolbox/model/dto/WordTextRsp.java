package com.honeytoolbox.model.dto;

/** Word 转文本接口的响应对象，不包含上传流或 Apache POI 类型。 */
public record WordTextRsp(String fileName, String text) {
}
