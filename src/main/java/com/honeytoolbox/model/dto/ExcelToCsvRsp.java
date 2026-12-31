package com.honeytoolbox.model.dto;

/** Excel 转 CSV 用例交付给 HTTP 层的 ZIP 内容和导出统计。 */
public record ExcelToCsvRsp(byte[] content, String fileName, int sheetCount, long totalRows) {
}
