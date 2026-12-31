package com.honeytoolbox;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** 使用真实 POI 工作簿验证 Excel 上传、CSV ZIP 导出及任务历史链路。 */
@SpringBootTest(classes = HoneyToolboxApplication.class)
@AutoConfigureMockMvc
class ExcelToCsvApiTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    /** 多工作表应各自生成 UTF-8 CSV，正确转义字段并写入一次真实成功记录。 */
    @Test
    void exportCsv_success() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "quarterly.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                createWorkbook());

        MvcResult result = mockMvc.perform(multipart("/api/v1/tools/excel-to-csv").file(file))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/zip"))
                .andExpect(header().string("X-Excel-Sheet-Count", "2"))
                .andExpect(header().string("Content-Disposition",
                        org.hamcrest.Matchers.containsString("quarterly.zip")))
                .andReturn();

        Map<String, String> csvEntries = readZip(result.getResponse().getContentAsByteArray());
        assertEquals(2, csvEntries.size());
        assertTrue(csvEntries.containsKey("01_Sales.csv"));
        assertTrue(csvEntries.containsKey("02_Notes.csv"));

        String salesCsv = csvEntries.get("01_Sales.csv");
        assertTrue(salesCsv.startsWith("\uFEFF"), "CSV 应包含 Excel 友好的 UTF-8 BOM");
        assertTrue(salesCsv.contains("Alice,\"a,\"\"b\"\"\",2,"), salesCsv);
        assertTrue(salesCsv.contains("\"'=HYPERLINK(\"\"https://example.com\"\",\"\"open\"\")\""), salesCsv);
        assertTrue(csvEntries.get("02_Notes.csv").contains("第二张表"));

        MvcResult historyResult = mockMvc.perform(get("/api/v1/jobs").param("limit", "50"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode jobs = objectMapper.readTree(historyResult.getResponse().getContentAsByteArray()).path("data");
        boolean successfulJobFound = false;
        for (JsonNode job : jobs) {
            if (job.path("fileName").asText().equals("quarterly.xlsx")) {
                assertEquals("EXCEL_TO_CSV", job.path("toolCode").asText());
                assertFalse(job.path("demo").asBoolean());
                successfulJobFound = true;
            }
        }
        assertTrue(successfulJobFound, "成功转换应创建真实任务历史");
    }

    /** 旧版 Excel 二进制工作簿也应通过同一转换入口导出。 */
    @Test
    void exportCsv_supportsLegacyXls() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "legacy.xls", "application/vnd.ms-excel", createLegacyWorkbook());

        MvcResult result = mockMvc.perform(multipart("/api/v1/tools/excel-to-csv").file(file))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Excel-Sheet-Count", "1"))
                .andReturn();

        Map<String, String> csvEntries = readZip(result.getResponse().getContentAsByteArray());
        assertEquals(1, csvEntries.size());
        assertTrue(csvEntries.get("01_Legacy.csv").contains("旧版工作簿"));
    }

    /** 文件后缀错误或工作簿损坏时返回客户端错误，且不新增成功历史。 */
    @Test
    void exportCsv_rejectsUnsupportedAndCorruptedFilesWithoutHistory() throws Exception {
        MockMultipartFile unsupported = new MockMultipartFile(
                "file", "notes.csv", "text/csv", new byte[]{1, 2, 3});
        mockMvc.perform(multipart("/api/v1/tools/excel-to-csv").file(unsupported))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("暂只支持 .xls 和 .xlsx 格式的 Excel 工作簿"));

        MockMultipartFile corrupted = new MockMultipartFile(
                "file", "corrupted.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                new byte[]{1, 2, 3, 4});
        mockMvc.perform(multipart("/api/v1/tools/excel-to-csv").file(corrupted))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Excel 文件无效、已损坏或无法计算公式，请检查后重试"));

        MvcResult historyResult = mockMvc.perform(get("/api/v1/jobs").param("limit", "50"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode jobs = objectMapper.readTree(historyResult.getResponse().getContentAsByteArray()).path("data");
        for (JsonNode job : jobs) {
            assertFalse(job.path("fileName").asText().equals("corrupted.xlsx"));
            assertFalse(job.path("fileName").asText().equals("notes.csv"));
        }
    }

    /** 由 POI 创建 XLSX，保证 HTTP 测试输入具有有效的 Office Open XML 结构。 */
    private byte[] createWorkbook() throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            var sales = workbook.createSheet("Sales");
            var headings = sales.createRow(0);
            headings.createCell(0).setCellValue("name");
            headings.createCell(1).setCellValue("memo");
            headings.createCell(2).setCellValue("formula");
            headings.createCell(3).setCellValue("untrusted");

            var firstDataRow = sales.createRow(1);
            firstDataRow.createCell(0).setCellValue("Alice");
            firstDataRow.createCell(1).setCellValue("a,\"b\"");
            firstDataRow.createCell(2).setCellFormula("1+1");
            firstDataRow.createCell(3).setCellValue("=HYPERLINK(\"https://example.com\",\"open\")");

            workbook.createSheet("Notes").createRow(0).createCell(0).setCellValue("第二张表");
            workbook.write(output);
            return output.toByteArray();
        }
    }

    /** 由 HSSF 创建真实 BIFF8 .xls，用于覆盖 WorkbookFactory 的旧格式分支。 */
    private byte[] createLegacyWorkbook() throws Exception {
        try (HSSFWorkbook workbook = new HSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            workbook.createSheet("Legacy").createRow(0).createCell(0).setCellValue("旧版工作簿");
            workbook.write(output);
            return output.toByteArray();
        }
    }

    /** 按 ZIP 条目读取全部 CSV，并明确使用 UTF-8 解码 BOM 与工作表文本。 */
    private Map<String, String> readZip(byte[] zipContent) throws Exception {
        Map<String, String> entries = new LinkedHashMap<>();
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(zipContent), StandardCharsets.UTF_8)) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                ByteArrayOutputStream content = new ByteArrayOutputStream();
                zip.transferTo(content);
                entries.put(entry.getName(), content.toString(StandardCharsets.UTF_8));
                zip.closeEntry();
            }
        }
        return entries;
    }
}
