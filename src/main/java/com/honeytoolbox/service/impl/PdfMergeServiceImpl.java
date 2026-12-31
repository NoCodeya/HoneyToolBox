package com.honeytoolbox.service.impl;

import com.honeytoolbox.model.PdfMergeOutput;
import com.honeytoolbox.model.dto.PdfMergeRsp;
import com.honeytoolbox.model.enums.ToolboxErrorCodeEnum;
import com.honeytoolbox.service.IJobCommandService;
import com.honeytoolbox.service.IPdfMergeService;
import com.honeytoolbox.service.PdfDocumentMerger;
import com.honeytoolbox.util.BusinessException;
import com.honeytoolbox.util.PdfMergeLimitException;
import com.honeytoolbox.util.ServiceExceptionUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import static com.honeytoolbox.util.ServiceExceptionUtil.exception;

/** 编排 PDF 多文件上传、限制校验、合并处理和成功历史记录。 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PdfMergeServiceImpl implements IPdfMergeService {
    private static final String TOOL_CODE = "PDF_MERGE";
    private static final String TOOL_NAME = "合并 PDF";
    private static final int MIN_FILES = 2;
    private static final int MAX_FILES = 10;
    private static final long MAX_FILE_BYTES = 10L * 1024 * 1024;
    private static final long MAX_TOTAL_BYTES = 20L * 1024 * 1024;
    private static final int MAX_TOTAL_PAGES = 1_000;
    private static final int MAX_OUTPUT_BYTES = 40 * 1024 * 1024;

    private final PdfDocumentMerger documentMerger;
    private final IJobCommandService jobCommandService;

    /**
     * 验证上传集合并生成合并文档。
     *
     * <p>上传内容仅在当前请求中处理；先全部解析成功并生成受限大小的 PDF，再记入历史，
     * 确保失败请求不生成虚假的成功记录。</p>
     *
     * @param files 用户选定且顺序已整理的 PDF 文件
     * @return 合并后的 PDF 字节和页面提示元数据
     */
    @Override
    public PdfMergeRsp merge(List<MultipartFile> files) {
        log.info("[PDF 合并]，收到处理请求，文件数量: {}", files == null ? 0 : files.size());
        validateFileCount(files);
        List<byte[]> documentBytes = readAndValidateFiles(files);
        PdfMergeOutput output = mergeDocuments(documentBytes);

        // 文件名只用于历史列表展示，不作为磁盘路径或下载文件名使用。
        String sourceSummary = "PDF 合并（" + files.size() + " 个来源）";
        jobCommandService.recordCompleted(TOOL_CODE, TOOL_NAME, sourceSummary, 1);
        log.info("[PDF 合并]，处理完成，来源文件数: {}，总页数: {}，输出字节数: {}",
                files.size(), output.totalPages(), output.content().length);
        return new PdfMergeRsp(output.content(), output.totalPages(), files.size());
    }

    /** 在读取文件内容前检查数量、空文件和扩展名，降低不必要的资源消耗。 */
    private void validateFileCount(List<MultipartFile> files) {
        if (files == null || files.size() < MIN_FILES) {
            throw reject("请至少选择 2 个 PDF 文件");
        }
        if (files.size() > MAX_FILES) {
            throw reject("一次最多合并 10 个 PDF 文件");
        }
    }

    /** 逐份校验并读取有限大小的输入，拒绝超过总量上限的请求。 */
    private List<byte[]> readAndValidateFiles(List<MultipartFile> files) {
        long totalBytes = 0;
        List<byte[]> documentBytes = new ArrayList<>(files.size());
        for (MultipartFile file : files) {
            validateFileMetadata(file);
            if (file.getSize() > MAX_TOTAL_BYTES - totalBytes) {
                throw reject("所有 PDF 文件合计不能超过 20 MB");
            }
            totalBytes += file.getSize();
            try {
                documentBytes.add(file.getBytes());
            } catch (IOException exception) {
                log.error("[PDF 合并]，读取上传文件失败", exception);
                throw exception(ToolboxErrorCodeEnum.BAD_REQUEST,
                        "读取上传文件失败，请重新选择文件", exception);
            }
        }
        log.info("[PDF 合并]，上传文件读取完成，总字节数: {}", totalBytes);
        return documentBytes;
    }

    /** 执行 PDFBox 适配器并把格式或限制失败转换为稳定业务提示。 */
    private PdfMergeOutput mergeDocuments(List<byte[]> documentBytes) {
        try {
            return documentMerger.merge(documentBytes, MAX_TOTAL_PAGES, MAX_OUTPUT_BYTES);
        } catch (PdfMergeLimitException exception) {
            throw reject(exception.getMessage());
        } catch (IOException exception) {
            log.error("[PDF 合并]，PDF 解析或合并失败", exception);
            throw exception(ToolboxErrorCodeEnum.BAD_REQUEST,
                    "PDF 文件无效、已损坏或已加密，请检查后重试", exception);
        }
    }

    /** 扩展名仅作为第一道用户输入校验，真正的 PDF 结构由 PDFBox 解析确认。 */
    private void validateFileMetadata(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw reject("不能选择空文件");
        }
        if (file.getSize() > MAX_FILE_BYTES) {
            throw reject("单个 PDF 文件不能超过 10 MB");
        }
        String originalName = file.getOriginalFilename();
        if (originalName == null || !originalName.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw reject("暂只支持 .pdf 格式的文件");
        }
    }

    /** 记录预期的客户端拒绝原因，避免上传的用户文件名和内容进入日志。 */
    private BusinessException reject(String message) {
        log.warn("[PDF 合并]，拒绝处理上传文件，原因: {}", message);
        return exception(ToolboxErrorCodeEnum.BAD_REQUEST, message);
    }
}
