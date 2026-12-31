INSERT INTO tool_category (code, route_key, name, description, icon, sort_order, enabled)
SELECT 'PDF', 'pdf', 'PDF 工具', '拆分、合并、压缩，让 PDF 处理更顺手。', 'pdf', 10, TRUE
WHERE NOT EXISTS (SELECT 1 FROM tool_category WHERE code = 'PDF');
INSERT INTO tool_category (code, route_key, name, description, icon, sort_order, enabled)
SELECT 'WORD', 'word', 'Word 工具', '文档转换与整理，常用操作集中在这里。', 'word', 20, TRUE
WHERE NOT EXISTS (SELECT 1 FROM tool_category WHERE code = 'WORD');
INSERT INTO tool_category (code, route_key, name, description, icon, sort_order, enabled)
SELECT 'EXCEL', 'excel', 'Excel 工具', '轻松整理表格和工作簿。', 'excel', 30, TRUE
WHERE NOT EXISTS (SELECT 1 FROM tool_category WHERE code = 'EXCEL');
INSERT INTO tool_category (code, route_key, name, description, icon, sort_order, enabled)
SELECT 'IMAGE', 'image', '图片工具', '转换格式、压缩图片，快速整理素材。', 'image', 40, TRUE
WHERE NOT EXISTS (SELECT 1 FROM tool_category WHERE code = 'IMAGE');
INSERT INTO tool_category (code, route_key, name, description, icon, sort_order, enabled)
SELECT 'OCR', 'ocr', '文字识别', '把图片里的文字提取出来，减少重复录入。', 'ocr', 50, TRUE
WHERE NOT EXISTS (SELECT 1 FROM tool_category WHERE code = 'OCR');
INSERT INTO tool_category (code, route_key, name, description, icon, sort_order, enabled)
SELECT 'BATCH', 'batch', '批量改名', '按规则整理文件名称，让文件夹更清爽。', 'rename', 60, TRUE
WHERE NOT EXISTS (SELECT 1 FROM tool_category WHERE code = 'BATCH');

INSERT INTO tool_job (tool_code, tool_name, file_name, status, output_count, demo)
SELECT 'OCR_EXTRACT', '提取文字', '会议纪要.png', 'COMPLETED', 1, TRUE
WHERE NOT EXISTS (SELECT 1 FROM tool_job);
INSERT INTO tool_job (tool_code, tool_name, file_name, status, output_count, demo)
SELECT 'OCR_EXTRACT', '提取文字', '产品说明书.jpg', 'COMPLETED', 1, TRUE
WHERE (SELECT COUNT(*) FROM tool_job) = 1;
INSERT INTO tool_job (tool_code, tool_name, file_name, status, output_count, demo)
SELECT 'IMAGE_TO_PDF', '图片转 PDF', '旅行照片.zip', 'COMPLETED', 1, TRUE
WHERE (SELECT COUNT(*) FROM tool_job) = 2;
