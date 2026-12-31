package com.honeytoolbox.controller;

import com.honeytoolbox.model.dto.DashboardDTO;
import com.honeytoolbox.model.vo.CommonResult;
import com.honeytoolbox.service.IDashboardService;

import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 首页聚合接口，仅负责接收 HTTP 请求并返回应用用例结果。 */
@Validated
@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    private final IDashboardService dashboardService;

    /** 返回首页统计和最近任务摘要。 */
    @GetMapping
    public CommonResult<DashboardDTO> dashboard() {
        return CommonResult.ok(dashboardService.getDashboard());
    }
}
