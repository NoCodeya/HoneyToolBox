package com.honeytoolbox.service.impl;

import com.honeytoolbox.model.PdfMergeOutput;
import com.honeytoolbox.service.PdfDocumentMerger;
import com.honeytoolbox.util.PdfMergeLimitException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.io.IOUtils;
import org.apache.pdfbox.io.RandomAccessReadBuffer;
import org.apache.pdfbox.multipdf.PDFMergerUtility;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.stereotype.Component;

/**
 * 使用 Apache PDFBox 完成 PDF 验证和合并的基础设施适配器。
 *
 * <p>输入总量在应用层限制为 20 MB，因此输入字节保存在有界内存中；PDFBox 的临时
 * 流缓存使用临时文件策略，最终输出仍由限长输出流托管，避免意外生成无限大的响应。</p>
 */
@Component
public class ApachePdfBoxDocumentMerger implements PdfDocumentMerger {
    @Override
    public PdfMergeOutput merge(List<byte[]> documents, int maxPages, int maxOutputBytes) throws IOException {
        int totalPages = validateAndCountPages(documents, maxPages);
        PDFMergerUtility merger = new PDFMergerUtility();
        List<RandomAccessReadBuffer> sources = new ArrayList<>(documents.size());
        LimitedByteArrayOutputStream output = new LimitedByteArrayOutputStream(maxOutputBytes);

        try {
            // PDFBox 3 使用 RandomAccessRead 作为合并输入；逐个登记以维持用户选择顺序。
            for (byte[] document : documents) {
                RandomAccessReadBuffer source = new RandomAccessReadBuffer(document);
                sources.add(source);
                merger.addSource(source);
            }

            merger.setDestinationStream(output);
            // 使用临时文件流缓存，避免合并过程中的 PDF 对象流全部堆积在堆内存。
            merger.mergeDocuments(IOUtils.createTempFileOnlyStreamCache());
            return new PdfMergeOutput(output.toByteArray(), totalPages);
        } finally {
            // addSource 注册的随机读取对象由当前适配器创建，因此需要在所有退出路径关闭。
            for (RandomAccessReadBuffer source : sources) {
                source.close();
            }
        }
    }

    /** 在合并前逐份解析文档，拒绝密码保护文档并尽早限制超大页数输入。 */
    private int validateAndCountPages(List<byte[]> documents, int maxPages) throws IOException {
        long totalPages = 0;
        for (byte[] bytes : documents) {
            try (PDDocument document = Loader.loadPDF(bytes)) {
                // 即使文档以空密码可打开，也不接受带加密标记的输入，减少权限语义歧义。
                if (document.isEncrypted()) {
                    throw new IOException("Encrypted PDF documents are not supported");
                }
                totalPages += document.getNumberOfPages();
                if (totalPages > maxPages) {
                    throw new PdfMergeLimitException("PDF 总页数不能超过 " + maxPages + " 页");
                }
            }
        }
        return Math.toIntExact(totalPages);
    }

    /**
     * 为 PDFBox 提供可计数的输出流。
     *
     * <p>在写入前检查本次写入量，确保响应正文的逻辑大小不会超过应用上限；底层数组
     * 由 ByteArrayOutputStream 管理，其容量扩展策略可能略高于实际已写入字节数。</p>
     */
    private static final class LimitedByteArrayOutputStream extends OutputStream {
        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
        private final int maxBytes;

        private LimitedByteArrayOutputStream(int maxBytes) {
            this.maxBytes = maxBytes;
        }

        @Override
        public synchronized void write(int value) throws IOException {
            ensureCapacityFor(1);
            delegate.write(value);
        }

        @Override
        public synchronized void write(byte[] bytes, int offset, int length) throws IOException {
            if (bytes == null) {
                throw new NullPointerException("bytes");
            }
            if (offset < 0 || length < 0 || length > bytes.length - offset) {
                throw new IndexOutOfBoundsException();
            }
            ensureCapacityFor(length);
            delegate.write(bytes, offset, length);
        }

        private byte[] toByteArray() {
            return delegate.toByteArray();
        }

        private void ensureCapacityFor(int additionalBytes) throws PdfMergeLimitException {
            if (additionalBytes > maxBytes - delegate.size()) {
                throw new PdfMergeLimitException("合并结果超过允许大小，请减少输入文件后重试");
            }
        }
    }
}
