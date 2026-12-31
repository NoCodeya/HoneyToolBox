package com.honeytoolbox.service.impl;

import com.honeytoolbox.model.dto.ToolDefinitionDTO;
import com.honeytoolbox.service.IToolCatalogService;

import java.util.List;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/** 工具目录应用服务。目录元数据只读且固定，左侧分类配置则独立保存在数据库中。 */
@Slf4j
@Service
public class ToolCatalogServiceImpl implements IToolCatalogService {
    // 目录顺序同时作为首页卡片顺序；List.of 保证运行期不会被意外修改。
    private static final List<ToolDefinitionDTO> TOOLS = List.of(
            tool("OCR_EXTRACT", "OCR", "提取文字", "图片里的文字，无需重打", "text", true),
            tool("IMAGE_TO_PDF", "IMAGE", "图片转 PDF", "将图片按顺序合成 PDF", "image-pdf", true),
            tool("PDF_MERGE", "PDF", "合并 PDF", "多份资料，汇成一份", "merge", true, true),
            tool("PDF_COMPRESS", "PDF", "压缩 PDF", "文件轻一点，分享快一点", "compress", true),
            tool("WORD_CONVERT", "WORD", "Word 格式转换", "文档转 PDF，轻松交付", "word", true),
            tool("IMAGE_COMPRESS", "IMAGE", "压缩图片", "批量瘦身，节省空间", "image-compress", true),
            tool("PDF_SPLIT", "PDF", "拆分 PDF", "按页码提取需要的页面", "split", false),
            tool("PDF_ROTATE", "PDF", "旋转 PDF", "调整页面方向并导出", "rotate", false),
            tool("PDF_TO_IMAGE", "PDF", "PDF 转图片", "将 PDF 页面导出为图片", "image", false),
            tool("PDF_WATERMARK", "PDF", "PDF 添加水印", "为文档添加文字水印", "watermark", false),
            tool("PDF_PAGE_NUMBER", "PDF", "PDF 添加页码", "快速添加页码", "number", false),
            tool("PDF_TO_WORD", "WORD", "PDF 转 Word", "将 PDF 内容导出为 Word", "word", false),
            tool("WORD_MERGE", "WORD", "合并 Word", "将多个文档合并为一个", "merge", false),
            tool("WORD_TO_TEXT", "WORD", "Word 转文本", "提取 Word 文档中的文字", "text", true, true),
            tool("EXCEL_TO_CSV", "EXCEL", "Excel 转 CSV", "将工作簿各工作表导出为 CSV", "excel", false, true),
            tool("CSV_TO_EXCEL", "EXCEL", "CSV 转 Excel", "将 CSV 转为工作簿", "excel", false),
            tool("EXCEL_MERGE", "EXCEL", "合并 Excel", "汇总多个工作簿", "merge", false),
            tool("IMAGE_CONVERT", "IMAGE", "图片格式转换", "转换常用图片格式", "image", false),
            tool("IMAGE_RESIZE", "IMAGE", "调整图片尺寸", "按指定尺寸缩放图片", "image", false),
            tool("IMAGE_WATERMARK", "IMAGE", "图片添加水印", "为图片添加文字水印", "watermark", false),
            tool("OCR_SEARCHABLE_PDF", "OCR", "生成可搜索 PDF", "识别图片文字并生成 PDF", "ocr", false),
            tool("OCR_BATCH", "OCR", "批量文字识别", "一次处理多张图片", "ocr", false),
            tool("BATCH_RENAME", "BATCH", "批量改名", "按规则整理文件名称", "rename", false)
    );

    /** 返回完整目录；工具定义不可变，因此可直接复用静态列表。 */
    @Override
    public List<ToolDefinitionDTO> findAll() {
        log.info("[工具目录]，查询全部工具目录，工具数量: {}", TOOLS.size());
        return TOOLS;
    }

    /** category 为空时返回全目录；非空时按类别代码忽略大小写筛选并保留原顺序。 */
    @Override
    public List<ToolDefinitionDTO> findByCategory(String category) {
        if (category == null || category.isBlank()) {
            return findAll();
        }
        List<ToolDefinitionDTO> filteredTools = TOOLS.stream()
                .filter(tool -> tool.category().equalsIgnoreCase(category))
                .toList();
        log.info("[工具目录]，按分类查询工具，分类编码: {}，工具数量: {}", category, filteredTools.size());
        return filteredTools;
    }

    /** 目录项默认不可执行；只有已经接入处理用例的工具才能开启入口。 */
    private static ToolDefinitionDTO tool(String code, String category, String name,
                                          String description, String icon, boolean featured) {
        return tool(code, category, name, description, icon, featured, false);
    }

    /** 创建一项不可变工具目录定义。 */
    private static ToolDefinitionDTO tool(String code, String category, String name,
                                          String description, String icon,
                                          boolean featured, boolean available) {
        return new ToolDefinitionDTO(code, category, name, description, icon, featured, available);
    }
}
