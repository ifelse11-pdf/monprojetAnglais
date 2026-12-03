import { defineConfig } from 'vite';
import { svelte } from '@sveltejs/vite-plugin-svelte';

export default defineConfig({
  plugins: [svelte()],
  server: {
    port: 5173,
    proxy: {
      // En developpement, les appels /api sont envoyes au backend Spring Boot.
      '/api': 'http://localhost:8081',
    },
  },
});
