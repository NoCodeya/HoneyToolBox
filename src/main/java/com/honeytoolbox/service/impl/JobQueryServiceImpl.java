package com.honeytoolbox.service.impl;

import com.honeytoolbox.model.dto.JobSummaryDTO;
import com.honeytoolbox.mp.mapper.JobMapper;
import com.honeytoolbox.service.IJobQueryService;

import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/** 任务查询用例层：负责收敛查询参数并协调持久化 Mapper。 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JobQueryServiceImpl implements IJobQueryService {
    private static final int MIN_LIMIT = 1;
    private static final int MAX_LIMIT = 50;

    private final JobMapper jobMapper;

    /** 将记录数限制在 1–50，保护数据库查询并为非 HTTP 调用提供同样的边界。 */
    @Override
    public List<JobSummaryDTO> recent(int limit) {
        int safeLimit = Math.max(MIN_LIMIT, Math.min(limit, MAX_LIMIT));
        log.info("[任务历史查询]，查询最近任务，记录数上限: {}", safeLimit);
        List<JobSummaryDTO> jobs = jobMapper.findRecent(safeLimit);
        log.info("[任务历史查询]，查询完成，返回记录数: {}", jobs.size());
        return jobs;
    }
}
