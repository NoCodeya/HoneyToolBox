# 哈尼工具箱

Vue 3 + Spring Boot + MyBatis-Plus 的本地文件工具箱。项目已包含数据库驱动的分类导航、工具目录、处理历史，以及 Word（.docx）转纯文本、PDF 合并和 Excel 转 CSV 三条真实处理流程。Word 与 Excel 内容由 Apache POI 处理；PDF 由 PDFBox 合并并使用临时流缓存，处理完成后不会保留上传文件或产物。其余目录项继续标记为「开发中」，避免展示尚未接入的能力。

## 本地运行

### 后端

需要 Java 17+ 和 Maven：

```bash
mvn spring-boot:run
```

后端采用单个 Maven / Spring Boot 模块，启动类 `HoneyToolboxApplication` 放在 `com.honeytoolbox` 根包下。默认使用内存 H2 数据库，服务地址为 `http://localhost:8080`，开发 H2 控制台为 `/dev/h2-console`。

MySQL profile 示例：

激活 `mysql` profile 时会关闭自动 SQL 初始化；首次使用前请在目标数据库中执行 `src/main/resources/schema.sql` 和 `src/main/resources/data.sql`，其中包含分类目录和本地演示历史的初始化数据。

```bash
DB_URL='jdbc:mysql://localhost:3306/honey_toolbox?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai' \
DB_USERNAME='root' DB_PASSWORD='your-password' \
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

### 前端

需要 Node.js 20+：

```bash
cd frontend
npm install
npm run dev
```

开发服务器默认运行于 `http://localhost:5173`，`/api` 请求由 Vite 转发至后端 `8080` 端口。

## 当前接口

- `GET /api/v1/dashboard`
- `GET /api/v1/categories`（从数据库读取启用分类及导航顺序）
- `GET /api/v1/tools?category=PDF`
- `GET /api/v1/jobs?limit=20`
- `POST /api/v1/tools/word-to-text`（multipart/form-data，字段名 `file`，仅支持不超过 20 MB 的 `.docx`）
- `POST /api/v1/tools/pdf-merge`（multipart/form-data，可重复传入 `files` 字段，2–10 个 `.pdf`，单个不超过 10 MB、合计不超过 20 MB）
- `POST /api/v1/tools/excel-to-csv`（multipart/form-data，字段名 `file`，支持 `.xls/.xlsx`，单文件不超过 20 MB；每个工作表导出为 UTF-8 CSV 并打包为 ZIP）

## 当前可用工具

在「Word 工具」中选择「Word 转文本」，上传 `.docx` 后可查看提取结果并下载为 `.txt`。在「PDF 工具」中选择「合并 PDF」，上传 2–10 个 PDF、调整合并顺序后下载 `merged.pdf`。在「Excel 工具」中选择「Excel 转 CSV」，上传 `.xls` 或 `.xlsx` 工作簿后下载 ZIP；ZIP 中每个工作表对应一个 CSV，最多支持 50 个工作表、单表 100,000 行和 512 列，生成结果最多 40 MB。PDF 合计最多 20 MB、最多 1,000 页，生成结果最多 40 MB；加密、损坏或格式无效的文件会被拒绝。成功处理会写入真实历史记录；无效或不支持的文件不会创建成功记录。

## 验证

```bash
mvn test
cd frontend && npm run build
```
