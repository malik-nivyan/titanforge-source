import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    host: '127.0.0.1',
    // Private verification artifacts include backups and encrypted handoff files.
    // Ignore them to avoid Windows watcher locks and deny direct HTTP serving.
    watch: { ignored: ['**/.env.*/**', '**/verification/screenshots/**'] },
    fs: { deny: ['.env', '.env.*', '**/.env.*/**', '*.{crt,pem}', '**/.git/**'] },
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        // Preserve the browser-facing Host so same-origin POSTs remain same-origin
        // to Spring's CORS filter, including when Vite is opened through a LAN IP.
        changeOrigin: false
      }
    }
  }
})
