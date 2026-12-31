package com.honeytoolbox.service.impl;

import com.honeytoolbox.model.PdfMergeOutput;
import com.honeytoolbox.model.dto.PdfMergeRsp;
import com.honeytoolbox.service.IJobCommandService;
import com.honeytoolbox.service.PdfDocumentMerger;
import com.honeytoolbox.util.BusinessException;

import java.io.IOException;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** 隔离 PDFBox 和任务记录端口，验证 PDF 合并服务的输入、成功和异常分支。 */
@ExtendWith(MockitoExtension.class)
class PdfMergeServiceImplTest {
    @Mock
    private PdfDocumentMerger documentMerger;

    @Mock
    private IJobCommandService jobCommandService;

    private PdfMergeServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new PdfMergeServiceImpl(documentMerger, jobCommandService);
    }

    /** 有效文件应按输入顺序送入合并端口，成功后才写入任务历史。 */
    @Test
    void merge_success() throws Exception {
        byte[] mergedBytes = new byte[]{9, 8, 7};
        when(documentMerger.merge(anyList(), eq(1_000), eq(40 * 1024 * 1024)))
                .thenReturn(new PdfMergeOutput(mergedBytes, 3));

        PdfMergeRsp result = service.merge(List.of(pdfFile("first.pdf"), pdfFile("second.pdf")));

        assertThat(result.content()).containsExactly(9, 8, 7);
        assertThat(result.totalPages()).isEqualTo(3);
        assertThat(result.sourceCount()).isEqualTo(2);
        verify(jobCommandService).recordCompleted("PDF_MERGE", "合并 PDF", "PDF 合并（2 个来源）", 1);
    }

    /** 少于两个输入时应在读取文件前拒绝，并且不触发解析或任务写入。 */
    @Test
    void merge_rejectsTooFewFiles() {
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> service.merge(List.of(pdfFile("only.pdf")))
        );

        assertThat(exception.getMessage()).isEqualTo("请至少选择 2 个 PDF 文件");
        verifyNoInteractions(documentMerger, jobCommandService);
    }

    /** PDFBox 端口失败时转换为稳定的用户提示，任务记录保持不变。 */
    @Test
    void merge_parserFailureDoesNotRecordJob() throws Exception {
        when(documentMerger.merge(anyList(), eq(1_000), eq(40 * 1024 * 1024)))
                .thenThrow(new IOException("invalid pdf"));

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> service.merge(List.of(pdfFile("first.pdf"), pdfFile("second.pdf")))
        );

        assertThat(exception.getMessage()).contains("PDF 文件无效、已损坏或已加密");
        verify(jobCommandService, never()).recordCompleted(
                eq("PDF_MERGE"), eq("合并 PDF"), eq("PDF 合并（2 个来源）"), eq(1)
        );
    }

    /** 创建符合文件名校验的最小占位文件，解析行为由合并端口 mock 控制。 */
    private MockMultipartFile pdfFile(String name) {
        return new MockMultipartFile("files", name, "application/pdf", new byte[]{1, 2, 3});
    }
}
