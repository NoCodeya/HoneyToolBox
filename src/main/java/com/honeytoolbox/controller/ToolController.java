package com.honeytoolbox.controller;

import com.honeytoolbox.model.dto.ToolDefinitionDTO;
import com.honeytoolbox.model.vo.CommonResult;
import com.honeytoolbox.service.IToolCatalogService;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 工具元数据查询接口，不负责执行文件转换任务。 */
@Validated
@RestController
@RequestMapping("/api/v1/tools")
@RequiredArgsConstructor
public class ToolController {
    private final IToolCatalogService catalogService;

    /** 可选类别参数为空时返回全目录，否则只返回对应分类的工具。 */
    @GetMapping
    public CommonResult<List<ToolDefinitionDTO>> list(@RequestParam(required = false) String category) {
        return CommonResult.ok(catalogService.findByCategory(category));
    }
}
