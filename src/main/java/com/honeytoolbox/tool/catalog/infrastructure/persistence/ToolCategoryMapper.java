package com.honeytoolbox.tool.catalog.infrastructure.persistence;

import com.honeytoolbox.tool.catalog.ToolCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/** 读取数据库中的工具分类配置，供导航、分类页和首页统计共用。 */
@Mapper
public interface ToolCategoryMapper {
    /** 只返回启用分类，并使用显式排序字段保证不同数据库下的显示顺序稳定。 */
    @Select("""
            SELECT code, route_key AS routeKey, name, description, icon, sort_order AS sortOrder
            FROM tool_category
            WHERE enabled = TRUE
            ORDER BY sort_order ASC, code ASC
            """)
    List<ToolCategory> findEnabled();

    /** 首页只需要分类总数时使用 COUNT，避免先加载完整配置列表。 */
    @Select("SELECT COUNT(*) FROM tool_category WHERE enabled = TRUE")
    int countEnabled();
}
