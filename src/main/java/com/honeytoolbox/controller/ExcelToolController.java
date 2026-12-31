package com.honeytoolbox.controller;

import com.honeytoolbox.model.dto.ExcelToCsvRsp;
import com.honeytoolbox.service.IExcelToCsvService;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** Excel 工具 HTTP 入口；上传校验和 Apache POI 调用委托给应用服务。 */
@Validated
@RestController
@RequestMapping("/api/v1/tools")
@RequiredArgsConstructor
public class ExcelToolController {
    private final IExcelToCsvService excelToCsvService;

    /** 接收一个工作簿并返回包含各工作表 CSV 文件的 ZIP 附件。 */
    @PostMapping(value = "/excel-to-csv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<byte[]> exportCsv(@RequestPart("file") MultipartFile file) {
        ExcelToCsvRsp result = excelToCsvService.convert(file);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(result.fileName(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/zip"))
                .contentLength(result.content().length)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .header("X-Excel-Sheet-Count", Integer.toString(result.sheetCount()))
                .header("X-Excel-Row-Count", Long.toString(result.totalRows()))
                .body(result.content());
    }
}
