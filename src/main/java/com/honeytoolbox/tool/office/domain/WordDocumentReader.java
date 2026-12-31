package com.honeytoolbox.tool.office.domain;

import java.io.IOException;
import java.io.InputStream;

/** Word 文档读取能力的边界接口，应用用例不直接依赖 Apache POI 的具体类。 */
public interface WordDocumentReader {
    /** 从 DOCX 输入流中提取可读文本；调用方负责关闭输入流。 */
    String extractText(InputStream inputStream) throws IOException;
}
