package com.honeytoolbox.service.impl;

import com.honeytoolbox.mp.mapper.JobMapper;
import com.honeytoolbox.util.BusinessException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** 验证任务历史写入服务对持久化成功、影响行数异常及 Mapper 异常的处理。 */
@ExtendWith(MockitoExtension.class)
class JobCommandServiceImplTest {
    @Mock
    private JobMapper jobMapper;

    /** 单条任务插入成功时，服务应透传业务字段并正常返回。 */
    @Test
    void recordCompleted_success() {
        when(jobMapper.insertCompleted("PDF_MERGE", "合并 PDF", "PDF 合并（2 个来源）", 1)).thenReturn(1);
        JobCommandServiceImpl service = new JobCommandServiceImpl(jobMapper);

        service.recordCompleted("PDF_MERGE", "合并 PDF", "PDF 合并（2 个来源）", 1);

        verify(jobMapper).insertCompleted("PDF_MERGE", "合并 PDF", "PDF 合并（2 个来源）", 1);
    }

    /** 数据库没有插入记录时应抛出统一内部业务异常，而不是误报成功。 */
    @Test
    void recordCompleted_zeroRows() {
        when(jobMapper.insertCompleted("WORD_TO_TEXT", "Word 转文本", "notes.docx", 1)).thenReturn(0);
        JobCommandServiceImpl service = new JobCommandServiceImpl(jobMapper);

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> service.recordCompleted("WORD_TO_TEXT", "Word 转文本", "notes.docx", 1)
        );

        assertThat(exception.getCode()).isEqualTo(500);
        assertThat(exception.getMessage()).isEqualTo("任务记录保存失败");
    }

    /** Mapper 抛出的基础设施异常由统一异常处理器兜底，不被错误地改写成成功。 */
    @Test
    void recordCompleted_mapperFailure() {
        when(jobMapper.insertCompleted("WORD_TO_TEXT", "Word 转文本", "notes.docx", 1))
                .thenThrow(new IllegalStateException("database unavailable"));
        JobCommandServiceImpl service = new JobCommandServiceImpl(jobMapper);

        assertThrows(IllegalStateException.class,
                () -> service.recordCompleted("WORD_TO_TEXT", "Word 转文本", "notes.docx", 1));
    }
}
