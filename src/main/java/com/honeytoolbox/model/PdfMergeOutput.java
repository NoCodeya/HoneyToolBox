package com.honeytoolbox.model;

/** PDF 合并处理器的结果值；不携带 PDFBox 类型，便于应用层和测试保持解耦。 */
public record PdfMergeOutput(byte[] content, int totalPages) {
}
