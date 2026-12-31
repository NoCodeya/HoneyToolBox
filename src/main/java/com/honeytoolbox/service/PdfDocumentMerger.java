package com.honeytoolbox.service;

import com.honeytoolbox.model.PdfMergeOutput;

import java.io.IOException;
import java.util.List;

/**
 * PDF 合并能力的领域端口。
 *
 * <p>应用服务只处理上传策略、业务限制和任务记录；具体 PDF 解析、合并算法以及
 * PDFBox 的资源释放由基础设施适配器承担。</p>
 */
public interface PdfDocumentMerger {
    /**
     * 按列表顺序合并 PDF，并在解析时累计页数与限制输出大小。
     *
     * @param documents 已完成扩展名、数量和上传字节数校验的 PDF 内容
     * @param maxPages 合并前允许的最大总页数
     * @param maxOutputBytes 输出 PDF 的最大字节数
     * @return 合并后的 PDF 字节和来源文档总页数
     * @throws IOException PDF 无效、加密、损坏或读写失败
     */
    PdfMergeOutput merge(List<byte[]> documents, int maxPages, int maxOutputBytes) throws IOException;
}
