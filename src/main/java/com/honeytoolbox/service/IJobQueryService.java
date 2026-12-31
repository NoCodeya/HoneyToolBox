package com.honeytoolbox.service;

import com.honeytoolbox.model.dto.JobSummaryDTO;

import java.util.List;

/** 任务历史读取用例的应用层契约。 */
public interface IJobQueryService {
    /** 按最近完成时间返回限制数量内的任务摘要。 */
    List<JobSummaryDTO> recent(int limit);
}
