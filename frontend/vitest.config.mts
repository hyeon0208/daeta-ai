import react from '@vitejs/plugin-react'
import { defineConfig } from 'vitest/config'

export default defineConfig({
  plugins: [react()],
  resolve: {
    // Next.js answers this import by itself while it builds. Vitest runs without that.
    alias: { 'server-only': import.meta.resolve('next/dist/compiled/server-only/empty.js') },
  },
  test: {
    environment: 'jsdom',
    setupFiles: './src/test/setup.ts',
  },
})
