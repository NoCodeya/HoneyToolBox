package com.honeytoolbox.controller;

import com.honeytoolbox.model.dto.PdfMergeRsp;
import com.honeytoolbox.service.IPdfMergeService;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** PDF 工具的 HTTP 适配入口；上传校验和 PDFBox 调用委托给应用用例。 */
@Validated
@RestController
@RequestMapping("/api/v1/tools")
@RequiredArgsConstructor
public class PdfToolController {
    private final IPdfMergeService pdfMergeService;

    /**
     * 接收有序 PDF 文件列表并以附件形式返回合并结果。
     *
     * @param files 按用户选择顺序排列的 PDF 文件
     * @return PDF 下载响应及文件数量、页数等提示头
     */
    @PostMapping(value = "/pdf-merge", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<byte[]> merge(
            @RequestParam("files")
            @NotEmpty(message = "请至少选择 2 个 PDF 文件")
            @Size(min = 2, max = 10, message = "PDF 文件数量必须在 2 到 10 个之间")
            List<MultipartFile> files) {
        PdfMergeRsp result = pdfMergeService.merge(files);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(result.content().length)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"merged.pdf\"")
                .header("X-Pdf-Page-Count", Integer.toString(result.totalPages()))
                .header("X-Pdf-Source-Count", Integer.toString(result.sourceCount()))
                .body(result.content());
    }
}
