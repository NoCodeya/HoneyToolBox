package com.honeytoolbox.tool.catalog;

import com.honeytoolbox.common.api.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 向前端提供数据库配置的工具分类目录。 */
@RestController
@RequestMapping("/api/v1/categories")
public class ToolCategoryController {
    private final ToolCategoryService toolCategoryService;

    public ToolCategoryController(ToolCategoryService toolCategoryService) {
        this.toolCategoryService = toolCategoryService;
    }

    /** 只暴露启用分类，未启用项不会出现在左侧导航或分类页。 */
    @GetMapping
    public ApiResponse<List<ToolCategory>> list() {
        return ApiResponse.ok(toolCategoryService.findEnabled());
    }
}
