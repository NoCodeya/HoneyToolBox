package com.honeytoolbox.service;

import com.honeytoolbox.model.dto.ToolCategoryDTO;

import java.util.List;

/** 数据库工具分类配置查询用例的应用层契约。 */
public interface IToolCategoryService {
    /** 返回启用状态的工具分类。 */
    List<ToolCategoryDTO> findEnabled();

    /** 返回启用分类的数量。 */
    int countEnabled();
}
