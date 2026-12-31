package com.honeytoolbox.service.impl;

import com.honeytoolbox.model.dto.WordTextRsp;
import com.honeytoolbox.model.enums.ToolboxErrorCodeEnum;
import com.honeytoolbox.properties.ToolboxUploadProperties;
import com.honeytoolbox.service.IJobCommandService;
import com.honeytoolbox.service.IWordTextService;
import com.honeytoolbox.service.WordDocumentReader;
import com.honeytoolbox.util.BusinessException;
import com.honeytoolbox.util.ServiceExceptionUtil;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ooxml.POIXMLException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import static com.honeytoolbox.util.ServiceExceptionUtil.exception;

/** 编排 DOCX 上传校验、文本提取和成功任务记录的应用用例。 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WordTextServiceImpl implements IWordTextService {
    private static final String TOOL_CODE = "WORD_TO_TEXT";
    private static final String TOOL_NAME = "Word 转文本";
    private static final int MAX_FILE_NAME_LENGTH = 255;
    private static final int MAX_EXTRACTED_CHARACTERS = 1_000_000;

    private final WordDocumentReader documentReader;
    private final IJobCommandService jobCommandService;
    private final ToolboxUploadProperties uploadProperties;

    /**
     * 校验并读取单个 DOCX 文件，成功后再保存任务记录。
     *
     * <p>处理在内存中完成，不把用户文件写入服务器磁盘；仅当 POI 成功解析后才会
     * 记录为 COMPLETED，失败的请求不会留下伪成功历史。</p>
     *
     * @param file 用户上传的 DOCX 文件
     * @return 文件名和提取出的纯文本
     */
    @Override
    public WordTextRsp extractText(MultipartFile file) {
        log.info("[Word 转文本]，收到处理请求，文件大小: {} 字节", file == null ? 0 : file.getSize());
        validateUpload(file);
        String fileName = safeFileName(file.getOriginalFilename());

        final String text;
        try (InputStream inputStream = file.getInputStream()) {
            text = documentReader.extractText(inputStream);
        } catch (IOException | POIXMLException exception) {
            log.error("[Word 转文本]，DOCX 解析失败", exception);
            throw exception(ToolboxErrorCodeEnum.BAD_REQUEST,
                    "文件内容无效或已损坏，请确认它是有效的 .docx 文档", exception);
        }

        if (text.length() > MAX_EXTRACTED_CHARACTERS) {
            throw reject("提取结果超过 100 万字符，请拆分文档后重试");
        }

        // 任务写入由独立的短事务完成，不让 POI 解析过程占用数据库事务资源。
        jobCommandService.recordCompleted(TOOL_CODE, TOOL_NAME, fileName, 1);
        log.info("[Word 转文本]，处理完成，文件字符数: {}", text.length());
        return new WordTextRsp(fileName, text);
    }

    /** 上传校验必须同时检查文件名扩展名和非空内容，不能信任浏览器传来的 MIME 类型。 */
    private void validateUpload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw reject("请选择一个 Word 文档");
        }
        if (file.getSize() > uploadProperties.maxFileSizeBytes()) {
            throw reject("文件不能超过 20 MB");
        }

        String originalName = file.getOriginalFilename();
        if (originalName == null || !originalName.toLowerCase(Locale.ROOT).endsWith(".docx")) {
            throw reject("暂只支持 .docx 格式的 Word 文档");
        }
    }

    /** 丢弃客户端提供的目录部分与控制字符，数据库只保存可展示的文件名。 */
    private String safeFileName(String originalName) {
        String normalizedPath = originalName == null ? "" : originalName.replace('\\', '/');
        String fileName = normalizedPath.substring(normalizedPath.lastIndexOf('/') + 1)
                .replaceAll("[\\p{Cntrl}]", "_")
                .trim();
        if (fileName.isEmpty()) {
            throw reject("文件名不能为空");
        }
        if (fileName.length() > MAX_FILE_NAME_LENGTH) {
            throw reject("文件名不能超过 255 个字符");
        }
        return fileName;
    }

    /** 对预期的客户端输入拒绝写入带业务标识的告警，不输出文件名或文件内容。 */
    private BusinessException reject(String message) {
        log.warn("[Word 转文本]，拒绝处理上传文件，原因: {}", message);
        return exception(ToolboxErrorCodeEnum.BAD_REQUEST, message);
    }
}
