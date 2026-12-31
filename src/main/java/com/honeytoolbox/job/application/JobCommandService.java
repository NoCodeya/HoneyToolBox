package com.honeytoolbox.job.application;

import com.honeytoolbox.job.infrastructure.persistence.JobMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 任务记录写入用例。
 *
 * <p>文件处理模块只表达“某工具成功处理了一个文件”，由本服务负责把这一事实
 * 持久化到统一的任务表，避免各个工具重复拼接历史记录 SQL。</p>
 */
@Service
public class JobCommandService {
    private final JobMapper jobMapper;

    public JobCommandService(JobMapper jobMapper) {
        this.jobMapper = jobMapper;
    }

    /** 处理成功后写入一条真实记录；演示数据标志固定为 false。 */
    @Transactional
    public void recordCompleted(String toolCode, String toolName, String fileName, int outputCount) {
        jobMapper.insertCompleted(toolCode, toolName, fileName, outputCount);
    }
}
