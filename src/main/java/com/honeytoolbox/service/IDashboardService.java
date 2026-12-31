package com.honeytoolbox.service;

import com.honeytoolbox.model.dto.DashboardDTO;

/** 首页聚合查询用例的应用层契约。 */
public interface IDashboardService {
    /** 组装首页统计和最近任务摘要。 */
    DashboardDTO getDashboard();
}
