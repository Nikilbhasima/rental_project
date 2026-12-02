import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  devtools: {
    // Remove this `apply` property to enable devtools for build as well
    apply: 'serve',
  },
  plugins: [react()],
   server: { port: 3000, strictPort: true, proxy: {
      '/oauth2': 'http://localhost:8080',
      '/userinfo': 'http://localhost:8080',
      '/.well-known': 'http://localhost:8080'
    } },
})
