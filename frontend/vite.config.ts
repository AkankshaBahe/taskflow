import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// `base` is set to /taskflow/ when the app is published to GitHub Pages,
// because a project page is served from a sub-path.
export default defineConfig({
  plugins: [react()],
  base: process.env.VITE_BASE ?? '/',
});
