package com.honeytoolbox.service;

/** 任务历史写入用例的应用层契约。 */
public interface IJobCommandService {
    /** 记录一次已成功完成的工具处理。 */
    void recordCompleted(String toolCode, String toolName, String fileName, int outputCount);
}
