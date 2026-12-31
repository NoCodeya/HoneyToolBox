package com.honeytoolbox;

import java.io.ByteArrayOutputStream;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** 通过真实 PDFBox 文档验证上传、合并下载和历史记录的完整 HTTP 链路。 */
@SpringBootTest(classes = HoneyToolboxApplication.class)
@AutoConfigureMockMvc
class PdfMergeApiTest {
    @Autowired
    private MockMvc mockMvc;

    /** 两份有效 PDF 应按顺序返回包含两页的合并产物并写入真实任务历史。 */
    @Test
    void merge_success() throws Exception {
        MockMultipartFile first = pdfFile("first.pdf", createPdf(1));
        MockMultipartFile second = pdfFile("second.pdf", createPdf(1));

        MvcResult result = mockMvc.perform(multipart("/api/v1/tools/pdf-merge")
                        .file(first)
                        .file(second))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header()
                        .string("Content-Type", "application/pdf"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header()
                        .string("X-Pdf-Page-Count", "2"))
                .andReturn();

        try (PDDocument merged = Loader.loadPDF(result.getResponse().getContentAsByteArray())) {
            assertEquals(2, merged.getNumberOfPages());
        }

        mockMvc.perform(get("/api/v1/jobs").param("limit", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.toolCode == 'PDF_MERGE')].demo", hasItem(false)));
    }

    /** 扩展名正确但内容无法被解析的文件必须拒绝，不能留下成功历史。 */
    @Test
    void merge_rejectsCorruptedPdf() throws Exception {
        MockMultipartFile first = pdfFile("broken-one.pdf", new byte[]{1, 2, 3});
        MockMultipartFile second = pdfFile("broken-two.pdf", new byte[]{4, 5, 6});

        mockMvc.perform(multipart("/api/v1/tools/pdf-merge").file(first).file(second))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("PDF 文件无效、已损坏或已加密，请检查后重试"));
    }

    /** 一个文件不能构成合并任务，因此在读取或解析文件前就会返回参数错误。 */
    @Test
    void merge_rejectsSingleFile() throws Exception {
        mockMvc.perform(multipart("/api/v1/tools/pdf-merge")
                        .file(pdfFile("only.pdf", createPdf(1))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("PDF 文件数量必须在 2 到 10 个之间"));
    }

    /** 测试输入由 PDFBox 创建，保证测试覆盖真实 PDF 结构而不是扩展名校验。 */
    private byte[] createPdf(int pages) throws Exception {
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            for (int page = 0; page < pages; page++) {
                document.addPage(new PDPage());
            }
            document.save(output);
            return output.toByteArray();
        }
    }

    private MockMultipartFile pdfFile(String name, byte[] content) {
        return new MockMultipartFile("files", name, "application/pdf", content);
    }
}
