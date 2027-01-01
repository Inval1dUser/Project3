import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    // Sends API calls to the Spring backend, so the browser sees a single origin
    proxy: {
      '/auth': { target: 'http://localhost:8005' },
    },
  },
})
