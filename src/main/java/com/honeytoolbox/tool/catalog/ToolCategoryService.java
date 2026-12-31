package com.honeytoolbox.tool.catalog;

import com.honeytoolbox.tool.catalog.infrastructure.persistence.ToolCategoryMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/** 分类配置的应用服务，隐藏具体持久化方式并复用 Mapper 的稳定排序结果。 */
@Service
public class ToolCategoryService {
    private final ToolCategoryMapper toolCategoryMapper;

    public ToolCategoryService(ToolCategoryMapper toolCategoryMapper) {
        this.toolCategoryMapper = toolCategoryMapper;
    }

    /** 返回启用的分类；数据库 sort_order 决定左侧导航和分类页顺序。 */
    public List<ToolCategory> findEnabled() {
        return toolCategoryMapper.findEnabled();
    }

    /** 读取启用分类数量，供首页统计展示。 */
    public int countEnabled() {
        return toolCategoryMapper.countEnabled();
    }
}
