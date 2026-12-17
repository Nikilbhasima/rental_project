import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";
import tailwindcss from "@tailwindcss/vite";

export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    port: 3000,
    proxy: {
      "/oauth2": "http://localhost:8081",
      "/userinfo": "http://localhost:8081",
      "/api": "http://localhost:8081",
      "/uploads": "http://localhost:8081",
    },
  },
});