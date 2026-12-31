package com.honeytoolbox.service.impl;

import com.honeytoolbox.model.ExcelCsvExportOutput;
import com.honeytoolbox.model.dto.ExcelToCsvRsp;
import com.honeytoolbox.model.enums.ToolboxErrorCodeEnum;
import com.honeytoolbox.properties.ToolboxUploadProperties;
import com.honeytoolbox.service.ExcelWorkbookCsvExporter;
import com.honeytoolbox.service.IExcelToCsvService;
import com.honeytoolbox.service.IJobCommandService;
import com.honeytoolbox.util.BusinessException;
import com.honeytoolbox.util.ExcelExportLimitException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import static com.honeytoolbox.util.ServiceExceptionUtil.exception;

/** 编排工作簿上传校验、POI 转换、下载文件名生成与成功历史记录。 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExcelToCsvServiceImpl implements IExcelToCsvService {
    private static final String TOOL_CODE = "EXCEL_TO_CSV";
    private static final String TOOL_NAME = "Excel 转 CSV";
    private static final int MAX_FILE_NAME_LENGTH = 255;

    private final ExcelWorkbookCsvExporter workbookCsvExporter;
    private final IJobCommandService jobCommandService;
    private final ToolboxUploadProperties uploadProperties;

    /** 校验单个 Excel 工作簿，导出所有工作表后才记录成功任务。 */
    @Override
    public ExcelToCsvRsp convert(MultipartFile file) {
        log.info("[Excel 转 CSV]，收到处理请求，文件大小: {} 字节", file == null ? 0 : file.getSize());
        validateUpload(file);
        String originalFileName = safeFileName(file.getOriginalFilename());

        final ExcelCsvExportOutput output;
        try (InputStream inputStream = file.getInputStream()) {
            output = workbookCsvExporter.exportAllSheets(inputStream);
        } catch (ExcelExportLimitException exception) {
            throw reject(exception.getMessage());
        } catch (IOException | RuntimeException exception) {
            log.error("[Excel 转 CSV]，工作簿解析或导出失败", exception);
            throw exception(ToolboxErrorCodeEnum.BAD_REQUEST,
                    "Excel 文件无效、已损坏或无法计算公式，请检查后重试", exception);
        }

        String outputFileName = outputFileName(originalFileName);
        jobCommandService.recordCompleted(TOOL_CODE, TOOL_NAME, originalFileName, output.sheetCount());
        log.info("[Excel 转 CSV]，处理完成，工作表数量: {}，导出行数: {}，输出字节数: {}",
                output.sheetCount(), output.totalRows(), output.content().length);
        return new ExcelToCsvRsp(output.content(), outputFileName, output.sheetCount(), output.totalRows());
    }

    /** 扩展名与文件内容都会在后续解析阶段校验，不依赖浏览器提供的 MIME 类型。 */
    private void validateUpload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw reject("请先选择一个 Excel 工作簿");
        }
        if (file.getSize() > uploadProperties.maxFileSizeBytes()) {
            throw reject("文件不能超过 20 MB");
        }
        String name = file.getOriginalFilename();
        if (name == null || !(name.toLowerCase(Locale.ROOT).endsWith(".xls")
                || name.toLowerCase(Locale.ROOT).endsWith(".xlsx"))) {
            throw reject("暂只支持 .xls 和 .xlsx 格式的 Excel 工作簿");
        }
    }

    /** 移除客户端可能提供的目录部分与控制字符，避免路径或控制内容进入历史记录。 */
    private String safeFileName(String originalName) {
        String normalizedPath = originalName == null ? "" : originalName.replace('\\', '/');
        String fileName = normalizedPath.substring(normalizedPath.lastIndexOf('/') + 1)
                .replaceAll("[\\p{Cntrl}]", "_")
                .trim();
        if (fileName.isEmpty()) {
            throw reject("文件名不能为空");
        }
        if (fileName.length() > MAX_FILE_NAME_LENGTH) {
            throw reject("文件名不能超过 255 个字符");
        }
        return fileName;
    }

    /** 将 .xls/.xlsx 后缀统一改为 ZIP，明确下载内容包含工作簿内的全部 CSV。 */
    private String outputFileName(String originalFileName) {
        int extensionStart = originalFileName.lastIndexOf('.');
        String baseName = extensionStart > 0 ? originalFileName.substring(0, extensionStart) : originalFileName;
        return baseName + ".zip";
    }

    /** 输入错误及资源限制采用稳定的客户端错误响应，不暴露 POI 内部异常细节。 */
    private BusinessException reject(String message) {
        log.warn("[Excel 转 CSV]，拒绝处理上传文件，原因: {}", message);
        return exception(ToolboxErrorCodeEnum.BAD_REQUEST, message);
    }
}
