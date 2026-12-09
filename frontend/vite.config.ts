import { defineConfig, type Plugin } from 'vite';
import vue from '@vitejs/plugin-vue';
import { isApprovedProxyRequest, resolveApprovedProxyTarget } from './src/config/proxyPolicy';

const apiProxyTarget = resolveApprovedProxyTarget(process.env.OA_LAB_API_PROXY_TARGET);

function labProxyAllowlistPlugin(): Plugin {
  return {
    name: 'oa-lab-proxy-allowlist',
    configureServer(server) {
      server.middlewares.use((req, res, next) => {
        const url = req.url;
        if (typeof url === 'string' && url.startsWith('/api/')) {
          if (!isApprovedProxyRequest(req.method, url)) {
            if (!res.headersSent) {
              res.writeHead(403, {
                'Content-Type': 'application/json',
                'X-Lab-Proxy-Error': 'UNAPPROVED_PROXY_REQUEST',
              });
              res.end(
                JSON.stringify({
                  success: false,
                  error: {
                    code: 'UNAPPROVED_PROXY_REQUEST',
                    message: 'Vite proxy rejected unapproved HTTP method or path.',
                    details: {},
                  },
                  traceId: null,
                })
              );
            }
            return;
          }
        }
        next();
      });
    },
    configurePreviewServer(server) {
      // Explicit preview isolation: static bundle verification never forwards /api/ to any backend.
      server.middlewares.use((req, res, next) => {
        const url = req.url;
        if (typeof url === 'string' && url.startsWith('/api/')) {
          if (!res.headersSent) {
            res.writeHead(404, {
              'Content-Type': 'application/json',
              'X-Lab-Preview-Isolation': 'NO_BACKEND_PROXY',
            });
            res.end(
              JSON.stringify({
                success: false,
                error: {
                  code: 'PREVIEW_PROXY_DISABLED',
                  message: 'Vite preview does not proxy /api/ requests.',
                  details: {},
                },
                traceId: null,
              })
            );
          }
          return;
        }
        next();
      });
    },
  };
}

export default defineConfig({
  plugins: [vue(), labProxyAllowlistPlugin()],
  server: {
    host: '127.0.0.1',
    port: 15173,
    strictPort: true,
    proxy: {
      '/api/lab/v1': {
        target: apiProxyTarget,
        changeOrigin: false,
        bypass(req) {
          if (!isApprovedProxyRequest(req.method, req.url)) {
            return false;
          }
          return undefined;
        },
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
    proxy: {},
  },
});
