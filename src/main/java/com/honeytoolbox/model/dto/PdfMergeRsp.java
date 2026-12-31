package com.honeytoolbox.model.dto;

/** PDF 合并用例交付给 HTTP 层的结果及页面提示元数据。 */
public record PdfMergeRsp(byte[] content, int totalPages, int sourceCount) {
}
