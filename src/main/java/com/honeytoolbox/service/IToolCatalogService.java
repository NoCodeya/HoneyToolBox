package com.honeytoolbox.service;

import com.honeytoolbox.model.dto.ToolDefinitionDTO;

import java.util.List;

/** 工具目录查询用例的应用层契约。 */
public interface IToolCatalogService {
    /** 返回全部工具目录。 */
    List<ToolDefinitionDTO> findAll();

    /** 按分类代码筛选目录；分类为空时返回完整目录。 */
    List<ToolDefinitionDTO> findByCategory(String category);
}
