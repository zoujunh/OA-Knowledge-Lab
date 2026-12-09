import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';
import { resolveApprovedProxyTarget } from './src/config/proxyPolicy';

const apiProxyTarget = resolveApprovedProxyTarget(process.env.OA_LAB_API_PROXY_TARGET);

export default defineConfig({
  plugins: [vue()],
  server: {
    host: '127.0.0.1',
    port: 15173,
    strictPort: true,
    proxy: {
      '/api/lab/v1': {
        target: apiProxyTarget,
        changeOrigin: false,
        configure: (proxy) => {
          proxy.on('error', (_err, _req, res) => {
            if ('writeHead' in res && !res.headersSent) {
              res.writeHead(503, {
                'Content-Type': 'application/json',
                'X-Lab-Proxy-Error': 'BACKEND_UNAVAILABLE',
              });
              res.end(JSON.stringify({ proxyError: 'BACKEND_UNAVAILABLE' }));
            }
          });
        },
      },
    },
  },
  // Preview is for local static bundle verification only, never an approved production deployment.
  preview: {
    host: '127.0.0.1',
    port: 15173,
    strictPort: true,
  },
});
