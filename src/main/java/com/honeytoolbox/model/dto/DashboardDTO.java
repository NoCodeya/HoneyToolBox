package com.honeytoolbox.model.dto;

import java.time.LocalDate;
import java.util.List;

/** 首页响应数据，只包含页面展示所需的聚合字段。 */
public record DashboardDTO(
        LocalDate today,
        int categoryCount,
        int toolCount,
        List<JobSummaryDTO> recentJobs
) {
}
