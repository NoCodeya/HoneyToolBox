package com.honeytoolbox.service;

import com.honeytoolbox.model.dto.PdfMergeRsp;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

/** PDF 合并用例的应用层契约。 */
public interface IPdfMergeService {
    /** 按用户提交顺序合并 PDF 文件。 */
    PdfMergeRsp merge(List<MultipartFile> files);
}
