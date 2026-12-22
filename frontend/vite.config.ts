import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
export default defineConfig({
  plugins: [react()],
  server: {
    port: 3001,
    open: true,
    proxy: {
      '/api': { target: 'http://localhost:8080', changeOrigin: true, secure: false },
      '/oauth2': { target: 'http://localhost:8080', changeOrigin: true, secure: false },
      '/login/oauth2': { target: 'http://localhost:8080', changeOrigin: true, secure: false },
    },
  },
  build: { outDir: 'dist', sourcemap: false },
});
