package com.honeytoolbox.service.impl;

import com.honeytoolbox.util.PdfMergeLimitException;

import java.io.ByteArrayOutputStream;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

/** 直接验证 PDFBox 适配器对页数和输出大小的防护，不启动 Spring 容器。 */
class ApachePdfBoxDocumentMergerTest {
    private final ApachePdfBoxDocumentMerger merger = new ApachePdfBoxDocumentMerger();

    /** 页数上限在进入真正的合并写出阶段前生效。 */
    @Test
    void merge_rejectsTooManyPages() throws Exception {
        byte[] onePage = createPdf();

        assertThrows(PdfMergeLimitException.class,
                () -> merger.merge(List.of(onePage, onePage), 1, 40 * 1024 * 1024));
    }

    /** 输出流在写入超限字节之前抛错，不返回不完整或失控大小的 PDF。 */
    @Test
    void merge_rejectsOversizedOutput() throws Exception {
        byte[] onePage = createPdf();

        assertThrows(PdfMergeLimitException.class,
                () -> merger.merge(List.of(onePage, onePage), 1_000, 1));
    }

    private byte[] createPdf() throws Exception {
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            document.addPage(new PDPage());
            document.save(output);
            return output.toByteArray();
        }
    }
}
