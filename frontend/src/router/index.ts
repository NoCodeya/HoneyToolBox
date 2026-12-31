import { createRouter, createWebHistory } from 'vue-router'
import DashboardView from '../views/DashboardView.vue'
import CategoryView from '../views/CategoryView.vue'
import HistoryView from '../views/HistoryView.vue'
import ToolExecutionView from '../views/ToolExecutionView.vue'

// 页面按 URL 组织，分类共用一个组件并通过 category 路由参数决定内容。
const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'home', component: DashboardView },
    { path: '/tools/:category/:toolCode', name: 'tool-execution', component: ToolExecutionView },
    { path: '/tools/:category', name: 'category', component: CategoryView },
    { path: '/history', name: 'history', component: HistoryView },
  ],
  // 页面切换后回到顶部，避免新页面沿用上一页的滚动位置。
  scrollBehavior: () => ({ top: 0, behavior: 'smooth' }),
})

export default router
