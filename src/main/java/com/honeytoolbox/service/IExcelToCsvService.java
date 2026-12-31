package com.honeytoolbox.service;

import com.honeytoolbox.model.dto.ExcelToCsvRsp;
import org.springframework.web.multipart.MultipartFile;

/** Excel 工作簿转 CSV 用例的应用层契约。 */
public interface IExcelToCsvService {
    /** 校验并转换上传工作簿，成功后记录任务历史。 */
    ExcelToCsvRsp convert(MultipartFile file);
}
