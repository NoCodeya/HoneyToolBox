package com.honeytoolbox;

import com.honeytoolbox.bootstrap.HoneyToolboxApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** 使用 Spring 上下文验证聚合 API 与 MyBatis 数据访问链路。 */
@SpringBootTest(classes = HoneyToolboxApplication.class)
@AutoConfigureMockMvc
class DashboardApiTest {
    @Autowired
    private MockMvc mockMvc;

    /** 首页统计应与工具目录一致，并从演示数据库读取最近任务。 */
    @Test
    void dashboardIsBackedByTheToolCatalogAndMyBatisHistory() throws Exception {
        mockMvc.perform(get("/api/v1/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.categoryCount").value(6))
                .andExpect(jsonPath("$.data.toolCount").value(23))
                .andExpect(jsonPath("$.data.recentJobs.length()").value(3))
                .andExpect(jsonPath("$.data.recentJobs[0].demo").value(true));
    }

    /** 类别筛选需返回 PDF 目录，并保持代码定义的稳定顺序。 */
    @Test
    void toolCatalogCanBeFilteredByCategory() throws Exception {
        mockMvc.perform(get("/api/v1/tools").param("category", "PDF"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(7))
                .andExpect(jsonPath("$.data[0].code").value("PDF_MERGE"));
    }

    /** 侧边栏分类来自数据库，并按 sort_order 返回供前端直接渲染。 */
    @Test
    void categoriesAreLoadedFromDatabaseInConfiguredOrder() throws Exception {
        mockMvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(6))
                .andExpect(jsonPath("$.data[0].code").value("PDF"))
                .andExpect(jsonPath("$.data[0].routeKey").value("pdf"))
                .andExpect(jsonPath("$.data[0].sortOrder").value(10));
    }
}
