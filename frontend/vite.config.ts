import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// https://vite.dev/config/
export default defineConfig(({ command }) => ({
  plugins: [react()],
  base: command === 'serve' ? '/' : '/mc-seed-platform/',
  server: {
    // Proxies /api/v1/* → GlassFish when VITE_API_ROOT is unset (default dev).
    // For WSO2 gateway, set VITE_API_ROOT in .env.local — see docs/wso2/WSO2_APIM_SETUP.md
    proxy: {
      '/api': {
        target: 'http://localhost:8080/mc-seed-platform',
        changeOrigin: true,
      },
    },
  },
}))
