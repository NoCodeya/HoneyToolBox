package com.honeytoolbox.tool.office.api;

import com.honeytoolbox.common.api.ApiResponse;
import com.honeytoolbox.tool.office.application.WordTextService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** Word 工具的文件处理 HTTP 入口；具体校验与 POI 调用留在应用层。 */
@RestController
@RequestMapping("/api/v1/tools")
public class WordToolController {
    private final WordTextService wordTextService;

    public WordToolController(WordTextService wordTextService) {
        this.wordTextService = wordTextService;
    }

    /** 接收 multipart/form-data 文件并返回提取文本；上传大小由 Spring multipart 配置先行限制。 */
    @PostMapping(value = "/word-to-text", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<WordTextService.WordTextResult> extractText(@RequestPart("file") MultipartFile file) {
        return ApiResponse.ok(wordTextService.extractText(file));
    }
}
