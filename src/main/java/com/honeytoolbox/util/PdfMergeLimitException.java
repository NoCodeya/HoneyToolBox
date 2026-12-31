package com.honeytoolbox.util;

import java.io.IOException;

/** PDF 结构可读取，但其页数或生成结果超出应用设定上限时使用的可识别异常。 */
public class PdfMergeLimitException extends IOException {
    public PdfMergeLimitException(String message) {
        super(message);
    }
}
