import { resolve } from "node:path";
import { defineConfig } from "vite";

export default defineConfig({
  server: {
    port: 4173,
    host: true
  },
  build: {
    rollupOptions: {
      input: {
        index: resolve(__dirname, "index.html"),
        todo: resolve(__dirname, "todo.html"),
        calendar: resolve(__dirname, "calendar.html"),
        quadrant: resolve(__dirname, "quadrant.html"),
        stats: resolve(__dirname, "stats.html"),
        profile: resolve(__dirname, "profile.html")
      }
    }
  }
});
