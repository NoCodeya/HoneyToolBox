package com.honeytoolbox.tool.office.application;

import com.honeytoolbox.job.application.JobCommandService;
import com.honeytoolbox.tool.office.domain.WordDocumentReader;
import org.apache.poi.ooxml.POIXMLException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;

/** 编排 DOCX 上传校验、文本提取和成功任务记录的应用用例。 */
@Service
public class WordTextService {
    private static final String TOOL_CODE = "WORD_TO_TEXT";
    private static final String TOOL_NAME = "Word 转文本";
    private static final int MAX_FILE_NAME_LENGTH = 255;
    private static final int MAX_EXTRACTED_CHARACTERS = 1_000_000;

    private final WordDocumentReader documentReader;
    private final JobCommandService jobCommandService;
    private final long maxFileSizeBytes;

    public WordTextService(WordDocumentReader documentReader,
                           JobCommandService jobCommandService,
                           @Value("${toolbox.upload.max-file-size-bytes:20971520}") long maxFileSizeBytes) {
        this.documentReader = documentReader;
        this.jobCommandService = jobCommandService;
        this.maxFileSizeBytes = maxFileSizeBytes;
    }

    /**
     * 校验并读取单个 DOCX 文件，成功后再保存任务记录。
     *
     * <p>处理在内存中完成，不把用户文件写入服务器磁盘；仅当 POI 成功解析后才会
     * 记录为 COMPLETED，失败的请求不会留下伪成功历史。</p>
     */
    @Transactional
    public WordTextResult extractText(MultipartFile file) {
        validateUpload(file);
        String fileName = safeFileName(file.getOriginalFilename());

        final String text;
        try (InputStream inputStream = file.getInputStream()) {
            text = documentReader.extractText(inputStream);
        } catch (IOException | POIXMLException exception) {
            // POI 的底层错误可能含实现细节；对外只返回稳定且可理解的文件问题提示。
            throw new IllegalArgumentException("文件内容无效或已损坏，请确认它是有效的 .docx 文档");
        }

        if (text.length() > MAX_EXTRACTED_CHARACTERS) {
            throw new IllegalArgumentException("提取结果超过 100 万字符，请拆分文档后重试");
        }

        // 只在业务处理完成后写入历史，因此前端看到的任务均对应真实成功结果。
        jobCommandService.recordCompleted(TOOL_CODE, TOOL_NAME, fileName, 1);
        return new WordTextResult(fileName, text);
    }

    /** 上传校验必须同时检查文件名扩展名和非空内容，不能信任浏览器传来的 MIME 类型。 */
    private void validateUpload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("请选择一个 Word 文档");
        }
        if (file.getSize() > maxFileSizeBytes) {
            throw new IllegalArgumentException("文件不能超过 20 MB");
        }

        String originalName = file.getOriginalFilename();
        if (originalName == null || !originalName.toLowerCase(Locale.ROOT).endsWith(".docx")) {
            throw new IllegalArgumentException("暂只支持 .docx 格式的 Word 文档");
        }
    }

    /** 丢弃客户端提供的目录部分与控制字符，数据库只保存可展示的文件名。 */
    private String safeFileName(String originalName) {
        String normalizedPath = originalName == null ? "" : originalName.replace('\\', '/');
        String fileName = normalizedPath.substring(normalizedPath.lastIndexOf('/') + 1)
                .replaceAll("[\\p{Cntrl}]", "_")
                .trim();
        if (fileName.isEmpty()) {
            throw new IllegalArgumentException("文件名不能为空");
        }
        if (fileName.length() > MAX_FILE_NAME_LENGTH) {
            throw new IllegalArgumentException("文件名不能超过 255 个字符");
        }
        return fileName;
    }

    /** 只返回 API 和页面所需的处理结果，不暴露上传流或底层 POI 对象。 */
    public record WordTextResult(String fileName, String text) {
    }
}
