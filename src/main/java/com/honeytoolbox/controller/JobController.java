package com.honeytoolbox.controller;

import com.honeytoolbox.model.dto.JobSummaryDTO;
import com.honeytoolbox.model.vo.CommonResult;
import com.honeytoolbox.service.IJobQueryService;

import java.util.List;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 处理任务记录的只读 HTTP 接口。 */
@Validated
@RestController
@RequestMapping("/api/v1/jobs")
@RequiredArgsConstructor
public class JobController {
    private final IJobQueryService jobQueryService;

    /**
     * 查询最近任务；limit 由 Bean Validation 限制为 1 到 50，服务层还会再次收敛边界。
     *
     * @param limit 最大返回记录数
     * @return 最近完成任务摘要
     */
    @GetMapping
    public CommonResult<List<JobSummaryDTO>> recent(
            @RequestParam(defaultValue = "10")
            @Min(value = 1, message = "任务数量不能小于 1")
            @Max(value = 50, message = "任务数量不能超过 50")
            int limit) {
        return CommonResult.ok(jobQueryService.recent(limit));
    }
}
