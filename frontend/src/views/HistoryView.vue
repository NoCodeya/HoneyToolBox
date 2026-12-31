<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { api } from '../api/client'
import type { JobSummary } from '../types/api'

const jobs = ref<JobSummary[]>([])
const loading = ref(true)
const error = ref('')
// 后端保存完整时间；历史页只显示月日和时分，统一使用 zh-CN 本地化格式。
const displayTime = (value: string) => new Intl.DateTimeFormat('zh-CN', { month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit', hour12: false }).format(new Date(value))

/** 依据处理工具类型选择记录图标，让新接入的 Word 任务与 OCR 历史区分。 */
const jobIcon = (toolCode: string) => toolCode.startsWith('WORD_')
  ? '📄'
  : toolCode.includes('IMAGE')
    ? '🖼️'
    : '🔎'
onMounted(async () => {
  // 页面最多请求 50 条；即使请求失败也在 finally 里结束加载状态，展示错误提示。
  try { jobs.value = await api.jobs(50) }
  catch (cause) { error.value = cause instanceof Error ? cause.message : '无法读取处理记录' }
  finally { loading.value = false }
})
</script>

<template>
  <div class="page history-page">
    <div class="page-topline"><RouterLink to="/">首页</RouterLink><span>›</span>处理记录</div>
    <header class="history-header"><div><h1>处理记录</h1><p>最近完成的工作，都帮你收在这里。</p></div><span class="history-count">{{ jobs.length }} 条记录</span></header>
    <p v-if="error" class="inline-error">{{ error }}</p>
    <div class="history-panel">
      <div class="history-table-head"><span>工具</span><span>文件</span><span>结果</span><span>时间</span></div>
      <!-- 加载中、成功但无数据、成功有数据三种状态互斥呈现。 -->
      <div v-if="loading" class="empty-state">正在加载记录…</div>
      <div v-else-if="jobs.length === 0" class="empty-state">这里还空空的，处理完成后会显示在这里。</div>
      <div v-for="job in jobs" :key="job.id" class="history-row">
        <span class="history-tool"><i>{{ jobIcon(job.toolCode) }}</i>{{ job.toolName }}</span>
        <span class="history-file">{{ job.fileName }} <small v-if="job.demo">演示记录</small></span>
        <span class="job-status" :class="job.status.toLowerCase()">{{ job.status === 'COMPLETED' ? `完成 ${job.outputCount} 项` : job.status }}</span>
        <time>{{ displayTime(job.createdAt) }}</time>
      </div>
    </div>
  </div>
</template>
