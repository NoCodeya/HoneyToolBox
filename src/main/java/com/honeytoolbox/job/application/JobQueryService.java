package com.honeytoolbox.job.application;

import com.honeytoolbox.job.domain.JobSummary;
import com.honeytoolbox.job.infrastructure.persistence.JobMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/** 任务查询用例层：负责收敛查询参数并协调持久化 Mapper。 */
@Service
public class JobQueryService {
    private final JobMapper jobMapper;

    public JobQueryService(JobMapper jobMapper) {
        this.jobMapper = jobMapper;
    }

    /** 将记录数限制在 1–50，保护数据库查询并为非 HTTP 调用提供同样的边界。 */
    public List<JobSummary> recent(int limit) {
        return jobMapper.findRecent(Math.max(1, Math.min(limit, 50)));
    }
}
