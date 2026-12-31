package com.honeytoolbox.service.impl;

import com.honeytoolbox.model.dto.DashboardDTO;
import com.honeytoolbox.service.IDashboardService;
import com.honeytoolbox.service.IJobQueryService;
import com.honeytoolbox.service.IToolCatalogService;
import com.honeytoolbox.service.IToolCategoryService;

import java.time.LocalDate;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/** 首页聚合用例，协调目录和任务查询应用服务。 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements IDashboardService {
    private static final int RECENT_JOB_LIMIT = 5;

    private final IToolCategoryService toolCategoryService;
    private final IToolCatalogService toolCatalogService;
    private final IJobQueryService jobQueryService;

    /** 返回首页需要的轻量摘要，避免控制器承载跨模块数据组合逻辑。 */
    @Override
    public DashboardDTO getDashboard() {
        log.info("[首页概览]，开始汇总首页数据");
        DashboardDTO dashboard = new DashboardDTO(
                LocalDate.now(),
                toolCategoryService.countEnabled(),
                toolCatalogService.findAll().size(),
                jobQueryService.recent(RECENT_JOB_LIMIT)
        );
        log.info("[首页概览]，首页数据汇总完成，分类数量: {}，工具数量: {}，任务数量: {}",
                dashboard.categoryCount(), dashboard.toolCount(), dashboard.recentJobs().size());
        return dashboard;
    }
}
