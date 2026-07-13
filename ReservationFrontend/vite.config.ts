import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  base: '/ui/',
  server: {
    proxy: {
      '/serverLogin': 'http://localhost:8085',
      '/me': 'http://localhost:8085',
      '/logout': 'http://localhost:8085',
      '/api': 'http://localhost:8085',
    }
  }
})
