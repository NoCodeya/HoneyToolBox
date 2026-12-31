package com.honeytoolbox.service;

import com.honeytoolbox.model.ExcelCsvExportOutput;
import java.io.IOException;
import java.io.InputStream;

/** 将 Excel 工作簿各工作表导出为 CSV，并封装为 ZIP 的文件转换边界。 */
public interface ExcelWorkbookCsvExporter {
    /** 读取调用方提供的工作簿流；输入流由调用方负责关闭。 */
    ExcelCsvExportOutput exportAllSheets(InputStream inputStream) throws IOException;
}
