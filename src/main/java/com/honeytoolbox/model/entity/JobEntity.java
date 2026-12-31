package com.honeytoolbox.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

/**
 * 任务历史表实体。
 *
 * <p>该模型只用于数据库持久化，与接口返回的 {@code JobSummaryDTO} 分开，避免表结构
 * 或 ORM 注解直接泄漏到 API 契约中。表名及列名显式声明，数据库结构变更时可在此处集中调整。</p>
 */
@Getter
@Setter
@TableName("tool_job")
public class JobEntity {
    /** 数据库自增主键；插入时由数据库生成。 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 工具稳定业务编码，例如 PDF_MERGE。 */
    @TableField("tool_code")
    private String toolCode;

    /** 面向用户展示的工具名称快照。 */
    @TableField("tool_name")
    private String toolName;

    /** 上传文件名或简要任务描述，不保存文件内容。 */
    @TableField("file_name")
    private String fileName;

    /** 任务处理状态。 */
    @TableField("status")
    private String status;

    /** 本次处理生成的结果数量。 */
    @TableField("output_count")
    private Integer outputCount;

    /** 数据库写入记录时生成的时间戳。 */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /** 标记此行是否为初始化演示记录。 */
    @TableField("demo")
    private Boolean demo;
}
