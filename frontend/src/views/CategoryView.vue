<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api } from '../api/client'
import type { ToolCategory, ToolDefinition } from '../types/api'

const route = useRoute()
const router = useRouter()
const categories = ref<ToolCategory[]>([])
const tools = ref<ToolDefinition[]>([])
const loading = ref(false)
const error = ref('')

// 路由参数使用数据库中的 routeKey；分类业务 code 则用于查询工具清单。
const current = computed(() => categories.value.find(
  (category) => category.routeKey === String(route.params.category),
))

/** 分类 icon 字段保存语义键，emoji 由展示层统一映射。 */
const categoryAndToolIcons: Record<string, string> = {
  text: '🔎',
  'image-pdf': '🖼️',
  merge: '📚',
  compress: '🗜️',
  word: '📄',
  excel: '📗',
  split: '✂️',
  rotate: '🔄',
  image: '🖼️',
  watermark: '💧',
  number: '🔢',
  ocr: '✨',
  rename: '📝',
  'image-compress': '🗜️',
  pdf: '📕',
}
const iconFor = (icon?: string) => categoryAndToolIcons[icon || ''] || '🧰'

/** 只有服务端标记为 available 的工具才进入执行页，其余入口保持禁用。 */
function openTool(tool: ToolDefinition) {
  if (!tool.available || !current.value) return
  void router.push({
    name: 'tool-execution',
    params: { category: current.value.routeKey, toolCode: tool.code },
  })
}

/**
 * 首次进入时先读数据库分类，按 URL routeKey 找到业务 code 后再查询该分类的工具。
 * 每个阶段都通过统一状态呈现加载结果，避免分类元数据与工具列表各自硬编码。
 */
async function loadTools() {
  loading.value = true
  error.value = ''
  try {
    if (categories.value.length === 0) categories.value = await api.categories()
    const category = current.value
    if (!category) throw new Error('未找到对应的工具分类')
    tools.value = await api.tools(category.code)
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : '暂时无法连接本地服务'
    tools.value = []
  } finally {
    loading.value = false
  }
}

// 同一组件会被不同 routeKey 复用；参数变化时重新加载工具，但分类元数据可复用。
watch(() => route.params.category, () => void loadTools())
onMounted(() => void loadTools())
</script>

<template>
  <div class="page category-page">
    <div class="page-topline">
      <RouterLink to="/">首页</RouterLink><span>›</span>{{ current?.name || '工具分类' }}
    </div>
    <header class="category-header">
      <div class="category-icon">{{ iconFor(current?.icon) }}</div>
      <div>
        <h1>{{ current?.name || '工具分类' }}</h1>
        <p>{{ current?.description || '分类信息正在加载。' }}</p>
      </div>
    </header>
    <div class="category-info">
      <strong>工具列表</strong>
      <span>已接入功能可以直接使用，其他工具会随着模块逐步开放。</span>
    </div>
    <p v-if="error" class="inline-error">{{ error }}</p>
    <!-- available 项可点击进入执行页；未开放项显示开发中并保持禁用状态。 -->
    <div v-if="loading" class="empty-state">正在加载工具…</div>
    <div v-else class="category-grid">
      <button
        v-for="tool in tools"
        :key="tool.code"
        class="category-tool-card"
        :disabled="!tool.available"
        :aria-label="`${tool.name}，${tool.available ? '可使用' : '开发中'}`"
        @click="openTool(tool)"
      >
        <span class="category-tool-icon">{{ iconFor(tool.icon) }}</span>
        <span class="category-tool-copy">
          <strong>{{ tool.name }}</strong>
          <small>{{ tool.description }}</small>
        </span>
        <span class="coming-tag">{{ tool.available ? '开始使用 →' : '开发中' }}</span>
      </button>
    </div>
  </div>
</template>
