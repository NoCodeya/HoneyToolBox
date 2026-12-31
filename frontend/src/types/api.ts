/** 与后端 CommonResult<T> 一一对应的统一响应信封。 */
export interface CommonResult<T> {
  success: boolean
  data: T
  message: string
}

/** 工具目录展示信息；available=false 代表目录项存在但处理能力尚未开放。 */
export interface ToolDefinition {
  code: string
  category: string
  name: string
  description: string
  icon: string
  featured: boolean
  available: boolean
}

/** 数据库维护的工具分类，用于生成侧边栏导航和分类页头部信息。 */
export interface ToolCategory {
  code: string
  routeKey: string
  name: string
  description: string
  icon: string
  sortOrder: number
}

/** 首页与历史页共用的任务摘要字段。时间以 ISO 字符串传输，在页面展示层本地化格式。 */
export interface JobSummary {
  id: number
  toolCode: string
  toolName: string
  fileName: string
  status: 'COMPLETED' | 'PROCESSING' | 'FAILED' | string
  outputCount: number
  createdAt: string
  demo: boolean
}

/** 首页一次加载所需的聚合数据，recentJobs 是最近任务的有限条数摘要。 */
export interface DashboardData {
  today: string
  categoryCount: number
  toolCount: number
  recentJobs: JobSummary[]
}


/** Word 转文本接口返回原始文件名和 POI 提取出的纯文本内容。 */
export interface WordTextResult {
  fileName: string
  text: string
}
