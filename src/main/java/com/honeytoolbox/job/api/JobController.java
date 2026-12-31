package com.honeytoolbox.job.api;

import com.honeytoolbox.common.api.ApiResponse;
import com.honeytoolbox.job.application.JobQueryService;
import com.honeytoolbox.job.domain.JobSummary;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 处理任务记录的只读 HTTP 接口。 */
@RestController
@RequestMapping("/api/v1/jobs")
@Validated
public class JobController {
    private final JobQueryService jobQueryService;

    public JobController(JobQueryService jobQueryService) {
        this.jobQueryService = jobQueryService;
    }

    /**
     * 查询最新任务，limit 在 Web 层通过 Bean Validation 限制为 1 到 50。
     * 服务层也会做边界收敛，避免其他调用入口绕过该限制。
     */
    @GetMapping
    public ApiResponse<List<JobSummary>> recent(
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int limit) {
        return ApiResponse.ok(jobQueryService.recent(limit));
    }
}
