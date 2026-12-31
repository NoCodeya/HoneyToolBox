package com.honeytoolbox.util;

import java.io.IOException;

/** 工作簿结构或生成结果超出 Excel 转 CSV 资源限制时抛出的可识别异常。 */
public class ExcelExportLimitException extends IOException {
    public ExcelExportLimitException(String message) {
        super(message);
    }
}
