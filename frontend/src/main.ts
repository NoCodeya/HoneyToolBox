import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import './styles.css'

// SPA 唯一挂载入口：先安装路由，再将根组件挂载到 index.html 的 #app 节点。
createApp(App).use(router).mount('#app')
