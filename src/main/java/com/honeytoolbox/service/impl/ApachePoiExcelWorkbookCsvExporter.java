package com.honeytoolbox.service.impl;

import com.honeytoolbox.model.ExcelCsvExportOutput;
import com.honeytoolbox.service.ExcelWorkbookCsvExporter;
import com.honeytoolbox.util.ExcelExportLimitException;
import java.io.ByteArrayOutputStream;
import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Component;

/** 使用 Apache POI 读取 .xls/.xlsx，并把每个工作表写成单独 UTF-8 CSV。 */
@Component
public class ApachePoiExcelWorkbookCsvExporter implements ExcelWorkbookCsvExporter {
    private static final int MAX_SHEETS = 50;
    private static final int MAX_ROWS_PER_SHEET = 100_000;
    private static final int MAX_COLUMNS_PER_SHEET = 512;
    private static final long MAX_TOTAL_CELL_SLOTS = 500_000;
    private static final long MAX_TOTAL_CSV_CHARACTERS = 15_000_000;
    private static final int MAX_ZIP_BYTES = 40 * 1024 * 1024;
    private static final String CSV_BOM = "\uFEFF";

    /**
     * 解析整个工作簿并逐表输出 CSV；工作表名称作为 ZIP 条目名的一部分。
     *
     * <p>表格单元格通过 DataFormatter 按 Excel 的显示格式转成文本，公式会先计算；
     * 文本单元格中可能触发电子表格公式执行的前缀会追加单引号，以降低 CSV 公式注入风险。</p>
     */
    @Override
    public ExcelCsvExportOutput exportAllSheets(java.io.InputStream inputStream) throws IOException {
        try (Workbook workbook = WorkbookFactory.create(inputStream)) {
            int sheetCount = workbook.getNumberOfSheets();
            WorkbookShape shape = validateShape(workbook);
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            try (ZipOutputStream zip = new ZipOutputStream(
                    new LimitedOutputStream(output, MAX_ZIP_BYTES), StandardCharsets.UTF_8)) {
                writeSheets(workbook, zip);
            }
            return new ExcelCsvExportOutput(output.toByteArray(), sheetCount, shape.totalRows());
        }
    }

    /** 在生成文件前检查工作表数量和矩形单元格规模，避免稀疏超大表消耗过多资源。 */
    private WorkbookShape validateShape(Workbook workbook) throws ExcelExportLimitException {
        int sheetCount = workbook.getNumberOfSheets();
        if (sheetCount == 0) {
            throw new ExcelExportLimitException("工作簿中没有可导出的工作表");
        }
        if (sheetCount > MAX_SHEETS) {
            throw new ExcelExportLimitException("工作簿最多支持导出 50 个工作表");
        }

        long totalRows = 0;
        long totalCellSlots = 0;
        for (int sheetIndex = 0; sheetIndex < sheetCount; sheetIndex++) {
            Sheet sheet = workbook.getSheetAt(sheetIndex);
            int firstRow = sheet.getFirstRowNum();
            int lastRow = sheet.getLastRowNum();
            int rowCount = rowCount(sheet, firstRow, lastRow);
            if (rowCount > MAX_ROWS_PER_SHEET) {
                throw new ExcelExportLimitException("单个工作表最多支持导出 100000 行");
            }

            int columnCount = 0;
            for (int rowIndex = firstRow; rowCount > 0 && rowIndex <= lastRow; rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row != null && row.getLastCellNum() > columnCount) {
                    columnCount = row.getLastCellNum();
                }
            }
            if (columnCount > MAX_COLUMNS_PER_SHEET) {
                throw new ExcelExportLimitException("单个工作表最多支持导出 512 列");
            }

            totalRows += rowCount;
            totalCellSlots += (long) rowCount * columnCount;
            if (totalCellSlots > MAX_TOTAL_CELL_SLOTS) {
                throw new ExcelExportLimitException("工作簿单元格规模过大，请拆分文件后重试");
            }
        }
        return new WorkbookShape(totalRows);
    }

    /** 空工作表在 POI 中的首末行索引仍可能为 0，需用物理行数避免虚报一行。 */
    private int rowCount(Sheet sheet, int firstRow, int lastRow) {
        return sheet.getPhysicalNumberOfRows() == 0 || lastRow < firstRow
                ? 0
                : lastRow - firstRow + 1;
    }

    /** 依次创建 ZIP 条目，保留工作表顺序并输出 Excel 显示文本。 */
    private void writeSheets(Workbook workbook, ZipOutputStream zip) throws IOException {
        DataFormatter formatter = new DataFormatter(Locale.ROOT);
        FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
        CsvBudget budget = new CsvBudget();
        Writer writer = new OutputStreamWriter(zip, StandardCharsets.UTF_8);

        for (int sheetIndex = 0; sheetIndex < workbook.getNumberOfSheets(); sheetIndex++) {
            Sheet sheet = workbook.getSheetAt(sheetIndex);
            String entryName = String.format(Locale.ROOT, "%02d_%s.csv",
                    sheetIndex + 1, safeSheetName(sheet.getSheetName()));
            zip.putNextEntry(new ZipEntry(entryName));
            writeSheet(sheet, formatter, evaluator, writer, budget);
            writer.flush();
            zip.closeEntry();
        }
    }

    /** 按矩形行列范围写出 CSV，空白单元格也保留为空字段。 */
    private void writeSheet(Sheet sheet, DataFormatter formatter, FormulaEvaluator evaluator,
                            Writer writer, CsvBudget budget) throws IOException {
        writer.write(CSV_BOM);
        int firstRow = sheet.getFirstRowNum();
        int lastRow = sheet.getLastRowNum();
        int rowCount = rowCount(sheet, firstRow, lastRow);
        int columnCount = 0;
        for (int rowIndex = firstRow; rowCount > 0 && rowIndex <= lastRow; rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            if (row != null && row.getLastCellNum() > columnCount) {
                columnCount = row.getLastCellNum();
            }
        }

        for (int rowIndex = firstRow; rowCount > 0 && rowIndex <= lastRow; rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            for (int columnIndex = 0; columnIndex < columnCount; columnIndex++) {
                if (columnIndex > 0) {
                    budget.addCharacters(1);
                    writer.write(',');
                }
                Cell cell = row == null ? null : row.getCell(columnIndex, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                if (cell != null) {
                    String value = formatter.formatCellValue(cell, evaluator);
                    if (isFormulaLikeText(cell, evaluator, value)) {
                        value = "'" + value;
                    }
                    writeCsvValue(writer, value, budget);
                }
            }
            budget.addCharacters(2);
            writer.write("\r\n");
        }
    }

    /** 只对文本型结果做公式前缀处理，数值类型仍保留为普通数字。 */
    private boolean isFormulaLikeText(Cell cell, FormulaEvaluator evaluator, String value) {
        CellType valueType = cell.getCellType() == CellType.FORMULA
                ? evaluator.evaluate(cell).getCellType()
                : cell.getCellType();
        if (valueType != CellType.STRING || value.isEmpty()) {
            return false;
        }
        int firstVisible = 0;
        while (firstVisible < value.length() && value.charAt(firstVisible) <= 0x20) {
            firstVisible++;
        }
        if (firstVisible == value.length()) {
            return false;
        }
        char first = value.charAt(firstVisible);
        return first == '=' || first == '+' || first == '-' || first == '@';
    }

    /** 对逗号、引号或换行字段执行 RFC 4180 常见转义规则。 */
    private void writeCsvValue(Writer writer, String value, CsvBudget budget) throws IOException {
        boolean quote = value.indexOf(',') >= 0 || value.indexOf('"') >= 0
                || value.indexOf('\r') >= 0 || value.indexOf('\n') >= 0;
        long escapedLength = value.length();
        for (int index = 0; index < value.length(); index++) {
            if (value.charAt(index) == '"') {
                escapedLength++;
            }
        }
        if (quote) {
            escapedLength += 2;
        }
        budget.addCharacters(escapedLength);
        if (quote) {
            writer.write('"');
        }
        for (int index = 0; index < value.length(); index++) {
            char character = value.charAt(index);
            if (character == '"') {
                writer.write("\"\"");
            } else {
                writer.write(character);
            }
        }
        if (quote) {
            writer.write('"');
        }
    }

    /** 删除工作表名中的路径与控制字符，并通过序号保证 ZIP 条目永不重名。 */
    private String safeSheetName(String sheetName) {
        String safeName = sheetName.replaceAll("[\\p{Cntrl}/\\\\:*?\"<>|]", "_").trim();
        if (safeName.isEmpty()) {
            safeName = "sheet";
        }
        return safeName.length() > 80 ? safeName.substring(0, 80) : safeName;
    }

    /** 保存整本工作簿的行和矩形单元格预算。 */
    private record WorkbookShape(long totalRows) {
    }

    /** 在写 ZIP 字节前设置硬上限，防止异常输出无限增长。 */
    private static final class LimitedOutputStream extends FilterOutputStream {
        private final long maximumBytes;
        private long writtenBytes;

        private LimitedOutputStream(OutputStream outputStream, long maximumBytes) {
            super(outputStream);
            this.maximumBytes = maximumBytes;
        }

        @Override
        public void write(int value) throws IOException {
            ensureCapacity(1);
            out.write(value);
            writtenBytes++;
        }

        @Override
        public void write(byte[] bytes, int offset, int length) throws IOException {
            ensureCapacity(length);
            out.write(bytes, offset, length);
            writtenBytes += length;
        }

        private void ensureCapacity(int requestedBytes) throws ExcelExportLimitException {
            if (requestedBytes > maximumBytes - writtenBytes) {
                throw new ExcelExportLimitException("生成结果超过 40 MB，请拆分工作簿后重试");
            }
        }
    }

    /** CSV 未压缩字符预算用于限制重复字段和极端格式造成的过量输出。 */
    private static final class CsvBudget {
        private long characters;

        private void addCharacters(long count) throws ExcelExportLimitException {
            characters += count;
            if (characters > MAX_TOTAL_CSV_CHARACTERS) {
                throw new ExcelExportLimitException("CSV 导出内容过大，请拆分工作簿后重试");
            }
        }
    }
}
