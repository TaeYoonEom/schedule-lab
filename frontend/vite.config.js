import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/schedules': 'http://localhost:8080',
      '/routines': 'http://localhost:8080',
    },
  },
})
