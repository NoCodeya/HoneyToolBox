<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { api } from '../api/client'
import type { ToolCategory, ToolDefinition, WordTextResult } from '../types/api'

const route = useRoute()
const categories = ref<ToolCategory[]>([])
const tool = ref<ToolDefinition | null>(null)
const wordFile = ref<File | null>(null)
const excelFile = ref<File | null>(null)
const pdfFiles = ref<File[]>([])
const wordResult = ref<WordTextResult | null>(null)
const excelResult = ref<Blob | null>(null)
const pdfResult = ref<Blob | null>(null)
const loadingPage = ref(true)
const processing = ref(false)
const error = ref('')
const fileInput = ref<HTMLInputElement | null>(null)

/** 路由参数只携带稳定 code/key；展示名称始终以 API 元数据为准。 */
const category = computed(() => categories.value.find(
  (item) => item.routeKey === String(route.params.category),
))
const isPdfMerge = computed(() => String(route.params.toolCode) === 'PDF_MERGE')
const isExcelToCsv = computed(() => String(route.params.toolCode) === 'EXCEL_TO_CSV')
const selectedFilesSize = computed(() => pdfFiles.value.reduce((total, file) => total + file.size, 0))
const pdfSelectionValid = computed(() => pdfFiles.value.length >= 2
  && pdfFiles.value.length <= 10
  && pdfFiles.value.every((file) => file.size <= 10 * 1024 * 1024)
  && selectedFilesSize.value <= 20 * 1024 * 1024)

/** 分类页只开放后端确实实现的处理器，避免用 URL 手动进入未实现页面。 */
async function loadTool() {
  loadingPage.value = true
  error.value = ''
  tool.value = null
  wordFile.value = null
  excelFile.value = null
  pdfFiles.value = []
  wordResult.value = null
  excelResult.value = null
  pdfResult.value = null
  try {
    categories.value = await api.categories()
    const currentCategory = category.value
    if (!currentCategory) throw new Error('未找到对应的工具分类')

    const tools = await api.tools(currentCategory.code)
    const selectedTool = tools.find((item) => item.code === String(route.params.toolCode))
    if (!selectedTool?.available || !['WORD_TO_TEXT', 'PDF_MERGE', 'EXCEL_TO_CSV'].includes(selectedTool.code)) {
      throw new Error('该工具暂不可用')
    }
    tool.value = selectedTool
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : '暂时无法读取工具信息'
  } finally {
    loadingPage.value = false
  }
}

/** 选取一个 DOCX 文件时清除旧结果，避免下载上一次请求的文本。 */
function selectWordFile(event: Event) {
  const input = event.target as HTMLInputElement
  wordFile.value = input.files?.[0] || null
  wordResult.value = null
  error.value = ''
}

/** 选择 Excel 工作簿后清除上一次压缩包，避免下载过期结果。 */
function selectExcelFile(event: Event) {
  const input = event.target as HTMLInputElement
  excelFile.value = input.files?.[0] || null
  // 清空 input 本身，允许用户再次选中同一个工作簿并触发 change 事件。
  input.value = ''
  excelResult.value = null
  error.value = ''
}

/** 保留浏览器选择顺序作为初始合并顺序，用户也可在下方逐项调整。 */
function selectPdfFiles(event: Event) {
  const input = event.target as HTMLInputElement
  pdfFiles.value = Array.from(input.files || [])
  // 当前队列已复制 File 对象，因此清空 input 不影响状态，并允许再次选择同一批文件。
  input.value = ''
  pdfResult.value = null
  error.value = ''
}

/** 从队列中移除单个 PDF，便于用户修正超限或选错的文件集合。 */
function removePdf(index: number) {
  pdfFiles.value.splice(index, 1)
  pdfResult.value = null
}

/** PDF 的合并顺序会影响最终页序，因此提供简单的上移/下移操作。 */
function movePdf(index: number, offset: -1 | 1) {
  const targetIndex = index + offset
  if (targetIndex < 0 || targetIndex >= pdfFiles.value.length) return
  const reordered = [...pdfFiles.value]
  ;[reordered[index], reordered[targetIndex]] = [reordered[targetIndex], reordered[index]]
  pdfFiles.value = reordered
  pdfResult.value = null
}

/** 按当前工具路由调用对应 API；前端提示不替代服务端的文件内容校验。 */
async function processFiles() {
  processing.value = true
  error.value = ''
  wordResult.value = null
  excelResult.value = null
  pdfResult.value = null
  try {
    if (isPdfMerge.value) {
      if (!pdfSelectionValid.value) {
        throw new Error('请选择 2–10 个 PDF；单个不超过 10 MB，合计不超过 20 MB')
      }
      pdfResult.value = await api.mergePdfs(pdfFiles.value)
      return
    }
    if (isExcelToCsv.value) {
      if (!excelFile.value) throw new Error('请先选择一个 .xls 或 .xlsx 文件')
      excelResult.value = await api.exportExcelToCsv(excelFile.value)
      return
    }
    if (!wordFile.value) throw new Error('请先选择一个 .docx 文件')
    wordResult.value = await api.extractWordText(wordFile.value)
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : '文件处理失败，请稍后重试'
  } finally {
    processing.value = false
  }
}

/** 生成浏览器临时下载链接；服务端不会长期保存合并产物。 */
function downloadPdf() {
  if (!pdfResult.value) return
  downloadBlob(pdfResult.value, 'merged.pdf')
}

/** Excel 导出包在浏览器端下载，服务端不会长期保存转换产物。 */
function downloadExcel() {
  if (!excelResult.value || !excelFile.value) return
  const fileName = excelFile.value.name.replace(/\.(xlsx|xls)$/i, '') + '.zip'
  downloadBlob(excelResult.value, fileName)
}

/** 将提取文本作为本地产物下载，不需要服务器保存用户文件或生成物。 */
function downloadText() {
  if (!wordResult.value) return
  const name = `${wordResult.value.fileName.replace(/\.docx$/i, '')}.txt`
  downloadBlob(new Blob([wordResult.value.text], { type: 'text/plain;charset=utf-8' }), name)
}

/** 下载后释放对象 URL，避免页面反复处理文件造成浏览器内存长期占用。 */
function downloadBlob(blob: Blob, fileName: string) {
  const url = URL.createObjectURL(blob)
  const anchor = document.createElement('a')
  anchor.href = url
  anchor.download = fileName
  anchor.click()
  window.setTimeout(() => URL.revokeObjectURL(url), 0)
}

// 同一执行页路由复用时重新读取元信息并清空旧文件与结果状态。
watch(() => [route.params.category, route.params.toolCode], () => void loadTool(), { immediate: true })
</script>

<template>
  <div class="page tool-execution-page">
    <div class="page-topline">
      <RouterLink to="/">首页</RouterLink><span>›</span>
      <RouterLink v-if="category" :to="`/tools/${category.routeKey}`">{{ category.name }}</RouterLink>
      <span v-else>工具分类</span><span>›</span>{{ tool?.name || '工具处理' }}
    </div>

    <header class="execution-header">
      <div class="execution-icon">{{ isPdfMerge ? '📚' : isExcelToCsv ? '📊' : '📄' }}</div>
      <div>
        <h1>{{ tool?.name || (isPdfMerge ? '合并 PDF' : isExcelToCsv ? 'Excel 转 CSV' : 'Word 转文本') }}</h1>
        <p v-if="isPdfMerge">{{ tool?.description || '按指定顺序合并多个 PDF 文件。' }} 支持 2–10 个文件，单个最大 10 MB，合计最大 20 MB。</p>
        <p v-else-if="isExcelToCsv">{{ tool?.description || '将工作簿各工作表导出为 CSV。' }} 支持 .xls 和 .xlsx，单文件最大 20 MB。</p>
        <p v-else>{{ tool?.description || '提取 Word 文档中的文字。' }} 支持 .docx，单文件最大 20 MB。</p>
      </div>
    </header>

    <section class="execution-panel">
      <template v-if="isPdfMerge">
        <h2>选择 PDF 文件</h2>
        <p>文件按下方顺序合并；本次请求结束后，服务端不会保留上传文件或合并结果。</p>
        <label class="file-picker">
          <input ref="fileInput" type="file" accept=".pdf,application/pdf" multiple @change="selectPdfFiles" />
          <span class="file-picker-icon">↑</span>
          <strong>点击选择多个 PDF 文件</strong>
          <small>当前 {{ pdfFiles.length }} 个文件 · {{ (selectedFilesSize / 1024 / 1024).toFixed(2) }} / 20 MB</small>
        </label>
        <ol v-if="pdfFiles.length" class="selected-files" aria-label="PDF 合并顺序">
          <li v-for="(item, index) in pdfFiles" :key="`${item.name}-${item.size}-${index}`">
            <span class="selected-file-index">{{ index + 1 }}</span>
            <span class="selected-file-name" :title="item.name">{{ item.name }}</span>
            <small>{{ (item.size / 1024 / 1024).toFixed(2) }} MB</small>
            <button class="list-action" :disabled="index === 0 || processing" :aria-label="`将${item.name}上移`" @click="movePdf(index, -1)">↑</button>
            <button class="list-action" :disabled="index === pdfFiles.length - 1 || processing" :aria-label="`将${item.name}下移`" @click="movePdf(index, 1)">↓</button>
            <button class="list-action remove-action" :disabled="processing" :aria-label="`移除${item.name}`" @click="removePdf(index)">×</button>
          </li>
        </ol>
      </template>
      <template v-else-if="isExcelToCsv">
        <h2>选择 Excel 工作簿</h2>
        <p>工作簿中的每个工作表会单独导出为 UTF-8 CSV，并打包成 ZIP 下载；文件只在本次请求中处理。</p>
        <label class="file-picker">
          <input ref="fileInput" type="file" accept=".xls,.xlsx,application/vnd.ms-excel,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" @change="selectExcelFile" />
          <span class="file-picker-icon">↑</span>
          <strong>{{ excelFile?.name || '点击选择 .xls 或 .xlsx 文件' }}</strong>
          <small>{{ excelFile ? `${(excelFile.size / 1024 / 1024).toFixed(2)} MB` : '支持 Excel 97–2003 和 Excel 工作簿，最大 20 MB' }}</small>
        </label>
      </template>
      <template v-else>
        <h2>选择 Word 文档</h2>
        <p>文档在本次请求中临时处理，不会保存到服务器磁盘。</p>
        <label class="file-picker">
          <input ref="fileInput" type="file" accept=".docx,application/vnd.openxmlformats-officedocument.wordprocessingml.document" @change="selectWordFile" />
          <span class="file-picker-icon">↑</span>
          <strong>{{ wordFile?.name || '点击选择 .docx 文件' }}</strong>
          <small>{{ wordFile ? `${(wordFile.size / 1024 / 1024).toFixed(2)} MB` : '仅支持 Microsoft Word 文档（.docx）' }}</small>
        </label>
      </template>

      <div class="execution-actions">
        <button class="primary-action" :disabled="loadingPage || processing || !tool" @click="processFiles">
          {{ loadingPage ? '正在加载工具…' : processing ? '正在处理文件…' : isPdfMerge ? '开始合并 PDF' : isExcelToCsv ? '转换并下载 CSV' : '开始提取文字' }}
        </button>
        <button v-if="pdfFiles.length || wordFile || excelFile" class="secondary-action" :disabled="processing" @click="fileInput?.click()">重新选择</button>
      </div>
      <p v-if="error" class="inline-error" role="alert">{{ error }}</p>
    </section>

    <section v-if="wordResult" class="execution-panel result-panel" aria-live="polite">
      <div class="result-heading">
        <div><h2>提取完成</h2><p>{{ wordResult.fileName }}</p></div>
        <button class="secondary-action" @click="downloadText">下载 TXT</button>
      </div>
      <textarea class="text-result" :value="wordResult.text" readonly aria-label="提取出的文档文字"></textarea>
    </section>

    <section v-if="excelResult" class="execution-panel result-panel" aria-live="polite">
      <div class="result-heading">
        <div><h2>Excel 转换完成</h2><p>每个工作表已单独导出为 CSV，并打包为 ZIP 文件。</p></div>
        <button class="secondary-action" @click="downloadExcel">下载 CSV 压缩包</button>
      </div>
    </section>

    <section v-if="pdfResult" class="execution-panel result-panel" aria-live="polite">
      <div class="result-heading">
        <div><h2>PDF 合并完成</h2><p>{{ pdfFiles.length }} 个文件已按顺序合并，可重新下载结果。</p></div>
        <button class="secondary-action" @click="downloadPdf">下载 PDF</button>
      </div>
    </section>
  </div>
</template>
