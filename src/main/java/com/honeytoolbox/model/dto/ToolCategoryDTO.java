package com.honeytoolbox.model.dto;

/**
 * 左侧导航和工具分类页共用的分类配置。
 * code 与工具目录中的 category 字段关联，routeKey 则是前端地址中的稳定短名。
 */
public record ToolCategoryDTO(
        String code,
        String routeKey,
        String name,
        String description,
        String icon,
        int sortOrder
) {
}
