package com.honeytoolbox.tool.catalog;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** 工具目录服务的纯单元测试，不启动 Spring 容器。 */
class ToolCatalogServiceTest {
    private final ToolCatalogService service = new ToolCatalogService();

    /** 固定工具数量是当前目录版本的基本契约；分类数量由数据库配置单独管理。 */
    @Test
    void exposesTwentyThreeTools() {
        assertThat(service.findAll()).hasSize(23);
    }

    /** 只有真正连接执行用例的 Word 转文本被标记为可用。 */
    @Test
    void exposesOnlyImplementedToolAsAvailable() {
        assertThat(service.findAll())
                .filteredOn(ToolDefinition::available)
                .extracting(ToolDefinition::code)
                .containsExactly("WORD_TO_TEXT");
    }

    /** 类别过滤不应改变目录中原有的排序。 */
    @Test
    void filtersToolsByCategoryWithoutChangingCatalogOrder() {
        assertThat(service.findByCategory("PDF"))
                .extracting(ToolDefinition::code)
                .containsExactly("PDF_MERGE", "PDF_COMPRESS", "PDF_SPLIT", "PDF_ROTATE", "PDF_TO_IMAGE", "PDF_WATERMARK", "PDF_PAGE_NUMBER");
    }
}
