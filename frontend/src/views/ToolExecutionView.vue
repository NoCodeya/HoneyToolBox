<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { api } from '../api/client'
import type { ToolCategory, ToolDefinition, WordTextResult } from '../types/api'

const route = useRoute()
const categories = ref<ToolCategory[]>([])
const tool = ref<ToolDefinition | null>(null)
const file = ref<File | null>(null)
const result = ref<WordTextResult | null>(null)
const loadingPage = ref(true)
const processing = ref(false)
const error = ref('')
const fileInput = ref<HTMLInputElement | null>(null)

/** 路由参数只携带稳定 code/key；展示名称始终以 API 元数据为准。 */
const category = computed(() => categories.value.find(
  (item) => item.routeKey === String(route.params.category),
))

/** 根据当前地址校验工具确实属于该分类，避免手动修改 URL 绕过目录状态。 */
async function loadTool() {
  loadingPage.value = true
  error.value = ''
  tool.value = null
  result.value = null
  try {
    categories.value = await api.categories()
    const currentCategory = category.value
    if (!currentCategory) throw new Error('未找到对应的工具分类')

    const tools = await api.tools(currentCategory.code)
    const selectedTool = tools.find((item) => item.code === String(route.params.toolCode))
    if (!selectedTool?.available || selectedTool.code !== 'WORD_TO_TEXT') {
      throw new Error('该工具暂不可用')
    }
    tool.value = selectedTool
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : '暂时无法读取工具信息'
  } finally {
    loadingPage.value = false
  }
}

/** 选择文件后清除旧处理结果，防止页面把上一个文件的文本误当成新结果。 */
function selectFile(event: Event) {
  const input = event.target as HTMLInputElement
  file.value = input.files?.[0] || null
  result.value = null
  error.value = ''
}

/** 提交一次 DOCX 处理请求；服务端再次验证扩展名、体积与文档结构。 */
async function processFile() {
  if (!file.value) {
    error.value = '请先选择一个 .docx 文件'
    return
  }

  processing.value = true
  error.value = ''
  result.value = null
  try {
    result.value = await api.extractWordText(file.value)
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : '文件处理失败，请稍后重试'
  } finally {
    processing.value = false
  }
}

/** 把返回的纯文本作为本地产物下载，不需要服务器保存用户文件或生成物。 */
function downloadText() {
  if (!result.value) return
  const blob = new Blob([result.value.text], { type: 'text/plain;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const anchor = document.createElement('a')
  anchor.href = url
  anchor.download = `${result.value.fileName.replace(/\.docx$/i, '')}.txt`
  anchor.click()
  // 等浏览器接管下载后再释放 blob URL，避免过早撤销导致部分浏览器下载失败。
  window.setTimeout(() => URL.revokeObjectURL(url), 0)
}

// 在同一执行页路由复用时重新加载元信息，避免继续显示上一个工具的状态。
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
      <div class="execution-icon">📄</div>
      <div>
        <h1>{{ tool?.name || 'Word 转文本' }}</h1>
        <p>{{ tool?.description || '提取 Word 文档中的文字。' }} 支持 .docx，单文件最大 20 MB。</p>
      </div>
    </header>

    <section class="execution-panel">
      <h2>选择 Word 文档</h2>
      <p>文档在本次请求中临时处理，不会保存到服务器磁盘。</p>
      <label class="file-picker">
        <input ref="fileInput" type="file" accept=".docx,application/vnd.openxmlformats-officedocument.wordprocessingml.document" @change="selectFile" />
        <span class="file-picker-icon">↑</span>
        <strong>{{ file?.name || '点击选择 .docx 文件' }}</strong>
        <small>{{ file ? `${(file.size / 1024 / 1024).toFixed(2)} MB` : '仅支持 Microsoft Word 文档（.docx）' }}</small>
      </label>
      <div class="execution-actions">
        <button class="primary-action" :disabled="loadingPage || processing || !tool" @click="processFile">
          {{ loadingPage ? '正在加载工具…' : processing ? '正在提取文字…' : '开始提取文字' }}
        </button>
        <button v-if="file" class="secondary-action" :disabled="processing" @click="fileInput?.click()">重新选择</button>
      </div>
      <p v-if="error" class="inline-error" role="alert">{{ error }}</p>
    </section>

    <section v-if="result" class="execution-panel result-panel" aria-live="polite">
      <div class="result-heading">
        <div><h2>提取完成</h2><p>{{ result.fileName }}</p></div>
        <button class="secondary-action" @click="downloadText">下载 TXT</button>
      </div>
      <textarea class="text-result" :value="result.text" readonly aria-label="提取出的文档文字"></textarea>
    </section>
  </div>
</template>
