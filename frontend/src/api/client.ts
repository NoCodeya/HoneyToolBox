import type { CommonResult, DashboardData, JobSummary, ToolCategory, ToolDefinition, WordTextResult } from '../types/api'

/**
 * 统一处理 JSON API 响应。
 * 后端用 HTTP 状态码表达传输结果，并在响应体 success/message 中提供业务结果和提示。
 */
async function request<T>(path: string): Promise<T> {
  const response = await fetch(path)
  const body = (await response.json()) as CommonResult<T>
  // 同时检查 HTTP 层和业务层，避免 200 但 success=false 时被当成成功数据使用。
  if (!response.ok || !body.success) {
    throw new Error(body.message || '请求失败')
  }
  return body.data
}

// 页面只依赖这些语义化方法，不需要重复拼接接口路径或了解响应信封结构。
export const api = {
  dashboard: () => request<DashboardData>('/api/v1/dashboard'),
  categories: () => request<ToolCategory[]>('/api/v1/categories'),
  // 类别值通过 encodeURIComponent 编码，确保将来出现特殊字符时仍是合法查询参数。
  tools: (category?: string) => request<ToolDefinition[]>(`/api/v1/tools${category ? `?category=${encodeURIComponent(category)}` : ''}`),
  jobs: (limit = 20) => request<JobSummary[]>(`/api/v1/jobs?limit=${limit}`),
  /** 上传 DOCX 时让浏览器自行生成 multipart boundary，不能手动设置 Content-Type。 */
  extractWordText: async (file: File): Promise<WordTextResult> => {
    const formData = new FormData()
    formData.append('file', file)
    const response = await fetch('/api/v1/tools/word-to-text', { method: 'POST', body: formData })
    const body = (await response.json()) as CommonResult<WordTextResult>
    if (!response.ok || !body.success) throw new Error(body.message || '文件处理失败')
    return body.data
  },
  /** 上传 Excel 工作簿；服务端返回每个工作表 CSV 组成的 ZIP Blob。 */
  exportExcelToCsv: async (file: File): Promise<Blob> => {
    const formData = new FormData()
    formData.append('file', file)
    const response = await fetch('/api/v1/tools/excel-to-csv', { method: 'POST', body: formData })
    if (!response.ok) {
      const body = (await response.json()) as CommonResult<unknown>
      throw new Error(body.message || 'Excel 转 CSV 失败')
    }
    return response.blob()
  },
  /** 将多个 PDF 按 FormData 顺序上传；成功返回原始 PDF Blob 供本地下载。 */
  mergePdfs: async (files: File[]): Promise<Blob> => {
    const formData = new FormData()
    files.forEach((file) => formData.append('files', file))
    const response = await fetch('/api/v1/tools/pdf-merge', { method: 'POST', body: formData })
    if (!response.ok) {
      const body = (await response.json()) as CommonResult<unknown>
      throw new Error(body.message || 'PDF 合并失败')
    }
    return response.blob()
  },
}
