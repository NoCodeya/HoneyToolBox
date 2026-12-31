package com.honeytoolbox.job.api;

import com.honeytoolbox.common.api.ApiResponse;
import com.honeytoolbox.job.application.JobQueryService;
import com.honeytoolbox.job.domain.JobSummary;
import com.honeytoolbox.tool.catalog.ToolCatalogService;
import com.honeytoolbox.tool.catalog.ToolCategoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/** 首页聚合接口：组合工具目录统计和最近任务，减少前端首屏请求次数。 */
@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {
    private final ToolCategoryService toolCategoryService;
    private final ToolCatalogService toolCatalogService;
    private final JobQueryService jobQueryService;

    public DashboardController(ToolCategoryService toolCategoryService,
                               ToolCatalogService toolCatalogService,
                               JobQueryService jobQueryService) {
        this.toolCategoryService = toolCategoryService;
        this.toolCatalogService = toolCatalogService;
        this.jobQueryService = jobQueryService;
    }

    /** 返回首页需要的轻量摘要；详细记录仍由 /jobs 接口分页式读取。 */
    @GetMapping
    public ApiResponse<DashboardData> dashboard() {
        return ApiResponse.ok(new DashboardData(
                LocalDate.now(),
                toolCategoryService.countEnabled(),
                toolCatalogService.findAll().size(),
                jobQueryService.recent(5)
        ));
    }

    /** 首页响应模型，保持聚合数据与持久化实体解耦。 */
    public record DashboardData(LocalDate today, int categoryCount, int toolCount, List<JobSummary> recentJobs) {
    }
}
