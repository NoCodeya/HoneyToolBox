package com.honeytoolbox.service.impl;

import com.honeytoolbox.model.dto.DashboardDTO;
import com.honeytoolbox.model.dto.JobSummaryDTO;
import com.honeytoolbox.model.dto.ToolDefinitionDTO;
import com.honeytoolbox.service.IJobQueryService;
import com.honeytoolbox.service.IToolCatalogService;
import com.honeytoolbox.service.IToolCategoryService;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** 验证首页聚合服务组合分类数、工具数和最近任务，并使用固定的轻量任务上限。 */
@ExtendWith(MockitoExtension.class)
class DashboardServiceImplTest {
    @Mock
    private IToolCategoryService toolCategoryService;

    @Mock
    private IToolCatalogService toolCatalogService;

    @Mock
    private IJobQueryService jobQueryService;

    /** 首页摘要应正确组合各个独立应用服务的查询结果。 */
    @Test
    void getDashboard_aggregatesServiceResults() {
        List<ToolDefinitionDTO> tools = List.of(
                new ToolDefinitionDTO("PDF_MERGE", "PDF", "合并 PDF", "description", "merge", true, true),
                new ToolDefinitionDTO("WORD_TO_TEXT", "WORD", "Word 转文本", "description", "text", true, true)
        );
        List<JobSummaryDTO> jobs = List.of();
        when(toolCategoryService.countEnabled()).thenReturn(6);
        when(toolCatalogService.findAll()).thenReturn(tools);
        when(jobQueryService.recent(5)).thenReturn(jobs);
        DashboardServiceImpl service = new DashboardServiceImpl(
                toolCategoryService, toolCatalogService, jobQueryService);

        DashboardDTO result = service.getDashboard();

        assertThat(result.categoryCount()).isEqualTo(6);
        assertThat(result.toolCount()).isEqualTo(2);
        assertThat(result.recentJobs()).isSameAs(jobs);
        verify(jobQueryService).recent(5);
    }
}
