package com.honeytoolbox.service.impl;

import com.honeytoolbox.model.dto.ToolDefinitionDTO;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** 工具目录服务的纯单元测试，不启动 Spring 容器。 */
class ToolCatalogServiceTest {
    private final ToolCatalogServiceImpl service = new ToolCatalogServiceImpl();

    /** 固定工具数量是当前目录版本的基本契约；分类数量由数据库配置单独管理。 */
    @Test
    void findAll_returnsTwentyThreeTools() {
        assertThat(service.findAll()).hasSize(23);
    }

    /** 只有已连接执行用例的工具才标记为可用。 */
    @Test
    void findAll_marksOnlyImplementedToolsAvailable() {
        assertThat(service.findAll())
                .filteredOn(ToolDefinitionDTO::available)
                .extracting(ToolDefinitionDTO::code)
                .containsExactly("PDF_MERGE", "WORD_TO_TEXT", "EXCEL_TO_CSV");
    }

    /** 类别过滤不应改变目录中原有的排序。 */
    @Test
    void findByCategory_preservesCatalogOrder() {
        assertThat(service.findByCategory("PDF"))
                .extracting(ToolDefinitionDTO::code)
                .containsExactly("PDF_MERGE", "PDF_COMPRESS", "PDF_SPLIT", "PDF_ROTATE", "PDF_TO_IMAGE", "PDF_WATERMARK", "PDF_PAGE_NUMBER");
    }
}
