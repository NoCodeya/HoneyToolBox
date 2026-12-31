package com.honeytoolbox.job.infrastructure.persistence;

import com.honeytoolbox.job.domain.JobSummary;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/** 任务记录的数据访问接口；SQL 结果别名与 JobSummary 的 Java 属性对应。 */
@Mapper
public interface JobMapper {
    /** 按创建时间倒序查询最近任务，同一时间时用 id 确保结果顺序稳定。 */
    @Select("""
            SELECT id, tool_code AS toolCode, tool_name AS toolName, file_name AS fileName,
                   status, output_count AS outputCount, created_at AS createdAt, demo
            FROM tool_job
            ORDER BY created_at DESC, id DESC
            LIMIT #{limit}
            """)
    List<JobSummary> findRecent(@Param("limit") int limit);

    /** 新增一次真实成功处理记录；任务结果文件不存储在记录表中。 */
    @Insert("""
            INSERT INTO tool_job (tool_code, tool_name, file_name, status, output_count, demo)
            VALUES (#{toolCode}, #{toolName}, #{fileName}, 'COMPLETED', #{outputCount}, FALSE)
            """)
    int insertCompleted(@Param("toolCode") String toolCode,
                        @Param("toolName") String toolName,
                        @Param("fileName") String fileName,
                        @Param("outputCount") int outputCount);
}
