package com.honeytoolbox.controller;

import com.honeytoolbox.model.dto.WordTextRsp;
import com.honeytoolbox.model.vo.CommonResult;
import com.honeytoolbox.service.IWordTextService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** Word 工具的文件处理 HTTP 入口；具体校验与 POI 调用留在应用层。 */
@Validated
@RestController
@RequestMapping("/api/v1/tools")
@RequiredArgsConstructor
public class WordToolController {
    private final IWordTextService wordTextService;

    /**
     * 接收 multipart/form-data 文件并返回提取文本；上传大小由 Spring multipart 配置先行限制。
     *
     * @param file 用户上传的 Word 文档
     * @return 统一 API 响应中的文件名和提取文本
     */
    @PostMapping(value = "/word-to-text", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CommonResult<WordTextRsp> extractText(@RequestPart("file") MultipartFile file) {
        return CommonResult.ok(wordTextService.extractText(file));
    }
}
