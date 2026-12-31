package com.honeytoolbox.model;

/** POI 适配器生成的工作簿 CSV 压缩包内容及导出统计。 */
public record ExcelCsvExportOutput(byte[] content, int sheetCount, long totalRows) {
}
