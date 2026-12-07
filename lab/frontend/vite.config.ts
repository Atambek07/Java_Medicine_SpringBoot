import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Адрес Spring Boot (lab/lr10). Другой порт: API_TARGET=http://localhost:8081 npm run dev
const target = process.env.API_TARGET ?? 'http://localhost:8080';

const proxy = {
  '/api': {
    target,
    changeOrigin: true,
    rewrite: (path: string) => path.replace(/^\/api/, ''),
  },
};

export default defineConfig({
  plugins: [react()],
  server: { port: 5173, proxy },
  preview: { port: 4173, proxy },
});
