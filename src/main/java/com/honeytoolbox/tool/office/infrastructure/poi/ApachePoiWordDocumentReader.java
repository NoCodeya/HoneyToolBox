package com.honeytoolbox.tool.office.infrastructure.poi;

import com.honeytoolbox.tool.office.domain.WordDocumentReader;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;

/** 使用 Apache POI 读取 Office Open XML（.docx）文档的基础设施适配器。 */
@Component
public class ApachePoiWordDocumentReader implements WordDocumentReader {
    /**
     * 通过 POI 的 Word 提取器读取正文、表格等常见内容。
     *
     * <p>文档对象和提取器均由当前方法创建并关闭，不会把上传流或 POI 对象泄漏到
     * 请求之外；输入流本身由上层服务持有并负责关闭。</p>
     */
    @Override
    public String extractText(InputStream inputStream) throws IOException {
        try (XWPFDocument document = new XWPFDocument(inputStream);
             XWPFWordExtractor extractor = new XWPFWordExtractor(document)) {
            return extractor.getText();
        }
    }
}
