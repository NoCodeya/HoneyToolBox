package com.honeytoolbox.model.dto;

import java.time.LocalDateTime;

/**
 * 面向首页和历史页的任务摘要模型。
 * 这里只保留展示所需字段，不向 API 暴露上传文件的实际存储路径等内部信息。
 */
public record JobSummaryDTO(
        Long id,
        String toolCode,
        String toolName,
        String fileName,
        String status,
        int outputCount,
        LocalDateTime createdAt,
        boolean demo
) {
}
