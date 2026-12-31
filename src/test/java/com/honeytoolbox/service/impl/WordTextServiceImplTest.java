package com.honeytoolbox.service.impl;

import com.honeytoolbox.model.dto.WordTextRsp;
import com.honeytoolbox.properties.ToolboxUploadProperties;
import com.honeytoolbox.service.IJobCommandService;
import com.honeytoolbox.service.WordDocumentReader;
import com.honeytoolbox.util.BusinessException;

import java.io.IOException;
import java.io.InputStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** 通过隔离 POI 端口和任务写入端口验证 Word 转文本用例的业务分支。 */
@ExtendWith(MockitoExtension.class)
class WordTextServiceImplTest {
    @Mock
    private WordDocumentReader documentReader;

    @Mock
    private IJobCommandService jobCommandService;

    private WordTextServiceImpl service;

    /** 每项测试使用相同的 20 MB 配置，避免依赖外部 Spring 环境。 */
    @BeforeEach
    void setUp() {
        service = new WordTextServiceImpl(
                documentReader,
                jobCommandService,
                new ToolboxUploadProperties(20L * 1024 * 1024)
        );
    }

    /** 有效 DOCX 应返回文本并且只在提取完成后写入成功任务。 */
    @Test
    void extractText_success() throws Exception {
        when(documentReader.extractText(any(InputStream.class))).thenReturn("工具箱文档内容");

        WordTextRsp result = service.extractText(docxFile("notes.docx"));

        assertThat(result.fileName()).isEqualTo("notes.docx");
        assertThat(result.text()).isEqualTo("工具箱文档内容");
        verify(jobCommandService).recordCompleted("WORD_TO_TEXT", "Word 转文本", "notes.docx", 1);
    }

    /** 扩展名不符合时应在调用文档解析器之前拒绝请求。 */
    @Test
    void extractText_rejectsUnsupportedExtension() {
        MockMultipartFile file = new MockMultipartFile("file", "notes.doc", "application/msword", new byte[]{1});

        BusinessException exception = assertThrows(BusinessException.class, () -> service.extractText(file));

        assertThat(exception.getMessage()).isEqualTo("暂只支持 .docx 格式的 Word 文档");
        verifyNoInteractions(documentReader, jobCommandService);
    }

    /** POI 解析失败需要给调用方稳定提示，且不能写入虚假的成功历史。 */
    @Test
    void extractText_parserFailureDoesNotRecordJob() throws Exception {
        doThrow(new IOException("invalid package"))
                .when(documentReader).extractText(any(InputStream.class));

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> service.extractText(docxFile("notes.docx"))
        );

        assertThat(exception.getMessage()).contains("文件内容无效或已损坏");
        verify(jobCommandService, never()).recordCompleted(any(), any(), any(), any(int.class));
    }

    /** 生成最小非空上传流；解析内容由 WordDocumentReader mock 提供。 */
    private MockMultipartFile docxFile(String name) {
        return new MockMultipartFile("file", name,
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document", new byte[]{1, 2, 3});
    }
}
