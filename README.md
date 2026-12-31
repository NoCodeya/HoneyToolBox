# 小杜工具箱

Vue 3 + Spring Boot + MyBatis 的本地文件工具箱。项目已包含数据库驱动的分类导航、工具目录、处理历史，以及第一个真实文件处理流程：Word（.docx）转纯文本。上传文件在服务端内存中由 Apache POI 处理，不会写入服务器磁盘；其余目录项继续标记为「开发中」，避免展示尚未接入的能力。

## 本地运行

### 后端

需要 Java 17+ 和 Maven：

```bash
mvn spring-boot:run
```

默认使用内存 H2 数据库，服务地址为 `http://localhost:8080`，开发 H2 控制台为 `/dev/h2-console`。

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

## 当前可用工具

在「Word 工具」中选择「Word 转文本」，上传 `.docx` 后可查看提取结果并下载为 `.txt`。成功处理会写入真实历史记录；无效或不支持的文件不会创建成功记录。

## 验证

```bash
mvn test
cd frontend && npm run build
```
