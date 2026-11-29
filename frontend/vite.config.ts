import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

export default defineConfig({
  plugins: [react()],
  server: {
    // npm run dev 일 때도 운영과 같은 /api 경로로 로컬 Spring 앱을 부른다
    proxy: { '/api': 'http://localhost:8080' },
  },
})
