package com.honeytoolbox.tool.catalog;

import com.honeytoolbox.common.api.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 工具元数据查询接口，不负责执行文件转换任务。 */
@RestController
@RequestMapping("/api/v1/tools")
public class ToolController {
    private final ToolCatalogService catalogService;

    public ToolController(ToolCatalogService catalogService) {
        this.catalogService = catalogService;
    }

    /** 可选类别参数为空时返回全目录，否则只返回对应分类的工具。 */
    @GetMapping
    public ApiResponse<List<ToolDefinition>> list(@RequestParam(required = false) String category) {
        return ApiResponse.ok(catalogService.findByCategory(category));
    }
}
