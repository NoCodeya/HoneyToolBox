import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      // 开发时让浏览器请求同源 /api，由 Vite 转发到 Spring Boot，避免前端硬编码跨域地址。
      '/api': 'http://localhost:8080',
    },
  },
})
