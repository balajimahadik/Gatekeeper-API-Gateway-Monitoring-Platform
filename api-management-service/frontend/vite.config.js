import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
export default defineConfig({
  plugins: [react()],
  base: './',
  build: { outDir: 'dist', emptyOutDir: true, assetsDir: 'assets', rollupOptions: { output: {
    entryFileNames: 'app.js',
    chunkFileNames: 'assets/[name]-[hash].js',
    assetFileNames: asset => asset.names?.some(name=>name.endsWith('.css')) ? 'styles.css' : 'assets/[name]-[hash][extname]'
  } } },
  server: { proxy: { '/api': { target: process.env.GATEKEEPER_BACKEND || 'http://localhost:8081', changeOrigin: true } } }
});
