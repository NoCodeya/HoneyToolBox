<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { api } from '../api/client'
import type { DashboardData, ToolDefinition } from '../types/api'

const router = useRouter()
const dashboard = ref<DashboardData | null>(null)
const featuredTools = ref<ToolDefinition[]>([])
const loadError = ref('')
const slide = ref(0)
// 轮播文案和跳转分类同处一条配置，修改展示内容时不必再同步多个数组。
const slides = [
  { eyebrow: '你的小小效率搭子', title: ['把繁琐交给小杜，', '把时间留给自己。'], sub: '拆分、合并、转换，把重复的小事一次做好。', action: '从合并 PDF 开始', icon: '📕', category: 'pdf' },
  { eyebrow: '文件整理，也可以很轻松', title: ['图片、文档和表格，', '都能顺手处理。'], sub: '常用工具放在手边，少一点来回切换。', action: '看看图片工具', icon: '🖼️', category: 'image' },
  { eyebrow: '忙碌日常的小帮手', title: ['把零散步骤收起来，', '让效率慢慢加一点。'], sub: '从常用功能开始，逐步完善你的工具箱。', action: '查看全部工具', icon: '✨', category: 'ocr' },
]
const currentSlide = computed(() => slides[slide.value]!)
// 保存定时器句柄，以便组件离开时清理，防止后台计时器继续更新已销毁的页面。
let timer: ReturnType<typeof setInterval> | undefined

/** 后端返回的是语义图标键；首页只显示精选工具，因此映射表保持精简。 */
const toolIcons: Record<string, string> = {
  text: '🔎', 'image-pdf': '🖼️', merge: '📚', compress: '🗜️', word: '📄', 'image-compress': '🗜️',
}
const iconFor = (icon: string) => toolIcons[icon] || '✨'

/** 历史摘要图标按工具代码归类，Word、图片与其他文件工具各自使用清晰图标。 */
const jobIcon = (toolCode: string) => toolCode.startsWith('WORD_')
  ? '📄'
  : toolCode.includes('IMAGE')
    ? '🖼️'
    : '🔎'

/** 将后端 ISO 时间转换为首页列表的时分显示；无效日期回退到“刚刚”。 */
const timeLabel = (value: string) => {
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return '刚刚'
  return new Intl.DateTimeFormat('zh-CN', { hour: '2-digit', minute: '2-digit', hour12: false }).format(date)
}

/** 优先显示后端返回的日期；接口加载失败时用本机日期维持页面可读性。 */
const dateLabel = computed(() => {
  const date = dashboard.value?.today ? new Date(`${dashboard.value.today}T00:00:00`) : new Date()
  return new Intl.DateTimeFormat('zh-CN', { month: 'long', day: 'numeric', weekday: 'long' }).format(date)
})

/** 根据工具类别代码转成前端路由片段，供精选工具卡片跳转到分类页。 */
function openTool(tool: ToolDefinition) {
  const routeCategory: Record<string, string> = { OCR: 'ocr', IMAGE: 'image', PDF: 'pdf', WORD: 'word', EXCEL: 'excel', BATCH: 'batch' }
  const category = routeCategory[tool.category] || 'pdf'
  // 已实现的精选工具直达执行页，尚未开放的工具只进入分类目录查看。
  router.push(tool.available ? `/tools/${category}/${tool.code}` : `/tools/${category}`)
}

/** 并行读取首页摘要和工具目录；两者都完成后再统一填充页面状态。 */
async function loadDashboard() {
  try {
    const [overview, tools] = await Promise.all([api.dashboard(), api.tools()])
    dashboard.value = overview
    featuredTools.value = tools.filter((tool) => tool.featured)
  } catch (error) {
    loadError.value = error instanceof Error ? error.message : '暂时无法连接本地服务'
  }
}

/** 轮播索引使用取模环绕，正向和反向切换都不会越过边界。 */
function changeSlide(step: number) {
  slide.value = (slide.value + step + slides.length) % slides.length
}

onMounted(() => {
  void loadDashboard()
  timer = setInterval(() => changeSlide(1), 6500)
})
// 组件卸载时清除轮播，避免路由切换后仍有无用的定时回调。
onUnmounted(() => clearInterval(timer))
</script>

<template>
  <div class="page dashboard-page">
    <header class="welcome-row">
      <div>
        <h1>中午好，忙碌之余也要好好吃饭。</h1>
        <p>欢迎回到小杜工具箱，今天也陪你把小事做好。</p>
      </div>
      <div class="today-label"><span>▦</span>{{ dateLabel }}</div>
    </header>

    <section class="hero-panel" aria-label="工具箱介绍">
      <div class="hero-copy">
        <div class="hero-eyebrow"><span>✧</span>{{ currentSlide.eyebrow }}</div>
        <h2>{{ currentSlide.title[0] }}<br />{{ currentSlide.title[1] }}</h2>
        <p>{{ currentSlide.sub }}</p>
        <button class="hero-button" @click="router.push(`/tools/${currentSlide.category}`)">
          {{ currentSlide.action }} <span>→</span>
        </button>
      </div>
      <div class="hero-art" aria-hidden="true">
        <div class="art-orbit orbit-one"></div>
        <div class="art-orbit orbit-two"></div>
        <span class="spark spark-one">✦</span>
        <span class="spark spark-two">✧</span>
        <div class="mascot-card"><span>👧🏻</span><i class="mascot-cheek cheek-left"></i><i class="mascot-cheek cheek-right"></i></div>
        <div class="floating-file">{{ currentSlide.icon }}<small>PDF</small></div>
        <div class="done-badge">✓</div>
        <span class="art-caption">少一点重复，多一点自在</span>
      </div>
      <!-- 圆点可直接跳页，左右按钮则复用带边界处理的 changeSlide。 -->
      <div class="hero-controls">
        <div class="hero-dots"><button v-for="(_, index) in slides" :key="index" :class="{ selected: slide === index }" :aria-label="`第 ${index + 1} 张`" @click="slide = index"></button></div>
        <div class="slide-actions"><span>0{{ slide + 1 }} / 0{{ slides.length }}</span><button aria-label="上一张" @click="changeSlide(-1)">‹</button><button aria-label="下一张" @click="changeSlide(1)">›</button></div>
      </div>
    </section>

    <section class="section-block">
      <div class="section-heading">
        <div class="heading-title"><h2>常用工具</h2><span>日常高频，一点就到</span></div>
        <span class="muted-count">{{ dashboard?.categoryCount ?? 6 }} 类工具 · {{ dashboard?.toolCount ?? 23 }} 项功能</span>
      </div>
      <p v-if="loadError" class="inline-error">{{ loadError }} · 当前显示基础界面</p>
      <!-- 工具目录由 API 提供；只展示 featured=true 的高频入口。 -->
      <div class="tool-grid">
        <button v-for="tool in featuredTools" :key="tool.code" class="tool-card" @click="openTool(tool)">
          <span class="tool-emoji">{{ iconFor(tool.icon) }}</span>
          <span class="tool-copy"><strong>{{ tool.name }}</strong><small>{{ tool.description }}</small></span>
          <span class="card-arrow">↗</span>
        </button>
      </div>
    </section>

    <section class="section-block recent-section">
      <div class="section-heading">
        <div class="heading-title"><h2>最近处理</h2><span>完成的工作，都有迹可循</span></div>
        <RouterLink class="all-link" to="/history">全部记录 <span>›</span></RouterLink>
      </div>
      <!-- 空状态只在摘要已成功加载且列表为空时显示，避免与加载态冲突。 -->
      <div class="recent-list">
        <div v-for="job in dashboard?.recentJobs || []" :key="job.id" class="recent-row">
          <span class="recent-icon">{{ jobIcon(job.toolCode) }}</span>
          <strong class="recent-tool">{{ job.toolName }}</strong>
          <span class="recent-file" :title="job.fileName">{{ job.fileName }}<small v-if="job.demo">演示记录</small></span>
          <span class="folder-glyph">▱</span>
          <span class="job-status" :class="job.status.toLowerCase()">{{ job.status === 'COMPLETED' ? `完成 ${job.outputCount} 项` : job.status }}</span>
          <time>{{ timeLabel(job.createdAt) }}</time>
        </div>
        <div v-if="dashboard && dashboard.recentJobs.length === 0" class="empty-state">还没有处理记录，选一个工具开始吧 ✨</div>
        <div v-if="!dashboard && !loadError" class="empty-state">正在读取最近处理记录…</div>
      </div>
    </section>
  </div>
</template>
