package com.honeytoolbox.service;

import com.honeytoolbox.model.dto.WordTextRsp;

import org.springframework.web.multipart.MultipartFile;

/** Word 文本提取用例的应用层契约。 */
public interface IWordTextService {
    /** 读取并提取上传 DOCX 文件中的文本。 */
    WordTextRsp extractText(MultipartFile file);
}
