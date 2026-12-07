/*
 * Configures Vite for the storefront's React source files.
 * The automatic JSX transform supplies the runtime imports during compilation.
 * The same transform runs in development and production builds.
 * React components can import just the hooks and helpers they use directly.
 */
import { defineConfig } from "vite";

export default defineConfig({
  // Use React's JSX runtime in all JSX modules.
  esbuild: { jsx: "automatic" },
});
