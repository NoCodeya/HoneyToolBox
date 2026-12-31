package com.honeytoolbox.service.impl;

import com.honeytoolbox.model.enums.ToolboxErrorCodeEnum;
import com.honeytoolbox.mp.mapper.JobMapper;
import com.honeytoolbox.service.IJobCommandService;
import com.honeytoolbox.util.ServiceExceptionUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.honeytoolbox.util.ServiceExceptionUtil.exception;

/**
 * 任务记录写入用例。
 *
 * <p>文件处理模块只表达“某工具成功处理了一个文件”，由本服务负责把这一事实
 * 持久化到统一的任务表，避免各个工具重复拼接历史记录 SQL。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JobCommandServiceImpl implements IJobCommandService {
    private final JobMapper jobMapper;

    /** 处理成功后写入一条真实记录；演示数据标志固定为 false。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordCompleted(String toolCode, String toolName, String fileName, int outputCount) {
        log.info("[任务历史]，准备记录处理结果，工具编码: {}，输出数量: {}", toolCode, outputCount);
        int affectedRows = jobMapper.insertCompleted(toolCode, toolName, fileName, outputCount);
        if (affectedRows != 1) {
            throw exception(ToolboxErrorCodeEnum.INTERNAL_ERROR, "任务记录保存失败",
                    new IllegalStateException("任务记录写入影响行数异常: " + affectedRows));
        }
        log.info("[任务历史]，处理结果已保存，工具编码: {}", toolCode);
    }
}
