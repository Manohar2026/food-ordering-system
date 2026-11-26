import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// The backend is a separate Spring Boot app (default port 8080).
// Proxying /api during dev means the browser only ever talks to one
// origin, so no CORS configuration is needed on the backend for now.
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
})
