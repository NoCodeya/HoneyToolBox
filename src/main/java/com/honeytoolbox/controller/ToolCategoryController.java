package com.honeytoolbox.controller;

import com.honeytoolbox.model.dto.ToolCategoryDTO;
import com.honeytoolbox.model.vo.CommonResult;
import com.honeytoolbox.service.IToolCategoryService;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 向前端提供数据库配置的工具分类目录。 */
@Validated
@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
public class ToolCategoryController {
    private final IToolCategoryService toolCategoryService;

    /** 只暴露启用分类，未启用项不会出现在左侧导航或分类页。 */
    @GetMapping
    public CommonResult<List<ToolCategoryDTO>> list() {
        return CommonResult.ok(toolCategoryService.findEnabled());
    }
}
