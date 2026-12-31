package com.honeytoolbox;

import com.honeytoolbox.bootstrap.HoneyToolboxApplication;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.io.ByteArrayOutputStream;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** 通过真实 POI 生成 DOCX，验证上传、提取、持久化记录的完整 HTTP 链路。 */
@SpringBootTest(classes = HoneyToolboxApplication.class)
@AutoConfigureMockMvc
class WordToolApiTest {
    @Autowired
    private MockMvc mockMvc;

    /** 有效文件应返回提取文本，并在历史接口中留下非演示的成功记录。 */
    @Test
    void extractsDocxTextAndPersistsSuccessfulJob() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "meeting-notes.docx",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                createDocx("项目进展顺利"));

        mockMvc.perform(multipart("/api/v1/tools/word-to-text").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.fileName").value("meeting-notes.docx"))
                .andExpect(jsonPath("$.data.text").value(org.hamcrest.Matchers.containsString("项目进展顺利")));

        mockMvc.perform(get("/api/v1/jobs").param("limit", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].toolCode").value("WORD_TO_TEXT"))
                .andExpect(jsonPath("$.data[0].demo").value(false));
    }

    /** 不支持的格式必须在进入 POI 前拒绝，且以客户端错误响应呈现。 */
    @Test
    void rejectsNonDocxUpload() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "notes.doc", "application/msword", new byte[]{1, 2, 3});

        mockMvc.perform(multipart("/api/v1/tools/word-to-text").file(file))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("暂只支持 .docx 格式的 Word 文档"));
    }

    /** 测试文档与真实输入一样使用 Office Open XML 容器，避免把纯文本伪装成 DOCX。 */
    private byte[] createDocx(String paragraph) throws Exception {
        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            document.createParagraph().createRun().setText(paragraph);
            document.write(output);
            return output.toByteArray();
        }
    }
}
