package com.honeytoolbox.tool.catalog;

/**
 * 工具目录中的展示元数据。
 * code 是稳定业务标识，icon 是前端图标映射键；available 表示处理器是否真正接入。
 */
public record ToolDefinition(
        String code,
        String category,
        String name,
        String description,
        String icon,
        boolean featured,
        boolean available
) {
}
