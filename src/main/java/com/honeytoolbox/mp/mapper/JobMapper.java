package com.honeytoolbox.mp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.honeytoolbox.model.dto.JobSummaryDTO;
import com.honeytoolbox.model.entity.JobEntity;
import java.util.List;

/** 任务记录持久化接口；通用增删改查继承自 MyBatis-Plus，单表查询使用 Lambda Wrapper。 */
public interface JobMapper extends BaseMapper<JobEntity> {
    /**
     * 按创建时间倒序查询最近任务，相同时间时再按主键倒序，确保结果顺序稳定。
     *
     * <p>LIMIT 片段只拼接服务层边界校验后的整数，并在 Mapper 再次限制为 1–50，
     * 避免把外部字符串作为 SQL 片段拼入查询。</p>
     */
    default List<JobSummaryDTO> findRecent(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        return selectList(Wrappers.<JobEntity>lambdaQuery()
                        .orderByDesc(JobEntity::getCreatedAt)
                        .orderByDesc(JobEntity::getId)
                        .last("LIMIT " + safeLimit))
                .stream()
                .map(job -> new JobSummaryDTO(
                        job.getId(),
                        job.getToolCode(),
                        job.getToolName(),
                        job.getFileName(),
                        job.getStatus(),
                        job.getOutputCount(),
                        job.getCreatedAt(),
                        job.getDemo()))
                .toList();
    }

    /** 新增真实成功处理记录；结果文件不写入历史表，演示标志固定为 false。 */
    default int insertCompleted(String toolCode, String toolName, String fileName, int outputCount) {
        JobEntity job = new JobEntity();
        job.setToolCode(toolCode);
        job.setToolName(toolName);
        job.setFileName(fileName);
        job.setStatus("COMPLETED");
        job.setOutputCount(outputCount);
        job.setDemo(false);
        return insert(job);
    }
}
