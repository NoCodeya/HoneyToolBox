<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { api } from './api/client'
import type { ToolCategory } from './types/api'

const route = useRoute()
const categories = ref<ToolCategory[]>([])
const categoryLoadFailed = ref(false)

/** 数据库存储图标语义键，emoji 只在展示端映射，避免把 UI 字符写进业务表。 */
const categoryIcons: Record<string, string> = {
  pdf: '📕', word: '📄', excel: '📗', image: '🏞️', ocr: '🔎', rename: '📝',
}
const iconForCategory = (icon: string) => categoryIcons[icon] || '🧰'

/** 首页固定放在第一项，其余分类导航按数据库返回的 sortOrder 排列。 */
const navItems = computed(() => [
  { label: '首页', icon: '🏠', to: '/' },
  ...categories.value.map((category) => ({
    label: category.name,
    icon: iconForCategory(category.icon),
    to: `/tools/${category.routeKey}`,
  })),
])
// 由当前路由驱动激活态，分类子路由通过 startsWith 保持对应导航高亮。
const activePath = computed(() => route.path)

// 首次进入应用时读取数据库分类，后续新增、排序或停用导航项不需要修改前端代码。
onMounted(async () => {
  try {
    categories.value = await api.categories()
  } catch {
    categoryLoadFailed.value = true
  }
})
</script>

<template>
  <div class="app-shell">
    <aside class="sidebar">
      <RouterLink class="brand" to="/" aria-label="小杜工具箱首页">
        <span class="brand-avatar">👧🏻</span>
        <span>小杜工具箱</span>
      </RouterLink>

      <nav class="nav-list" aria-label="主导航">
        <RouterLink
          v-for="item in navItems"
          :key="item.to"
          :to="item.to"
          class="nav-item"
          :class="{ active: activePath === item.to || (item.to !== '/' && activePath.startsWith(item.to)) }"
        >
          <span class="nav-icon">{{ item.icon }}</span>
          <span>{{ item.label }}</span>
        </RouterLink>
      </nav>

      <div class="sidebar-bottom">
        <RouterLink to="/history" class="nav-item history-nav" :class="{ active: activePath === '/history' }">
          <span class="nav-icon">⏱️</span>
          <span>处理记录</span>
        </RouterLink>
        <div class="server-state"><i></i>{{ categoryLoadFailed ? '本地服务未连接' : '本地服务已连接' }}</div>
      </div>
    </aside>

    <main class="main-area">
      <RouterView />
    </main>
  </div>
</template>
