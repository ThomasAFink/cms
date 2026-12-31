import type { Plugin } from "vite";

const healthPaths = new Set([
  "/admin/actuator/health",
  "/admin/actuator/health/liveness",
  "/admin/actuator/health/readiness",
]);

/// Serves admin readiness on the Vite dev server under the /admin base path.
export function AdminHealthPlugin(): Plugin {
  return {
    name: "vite-plugin-admin-health",
    configureServer(server) {
      server.middlewares.use((req, res, next) => {
        const path = req.url?.split("?")[0] ?? "";
        if (
          (req.method === "GET" || req.method === "HEAD") &&
          healthPaths.has(path)
        ) {
          res.statusCode = 200;
          res.setHeader("Content-Type", "application/json");
          res.setHeader("Cache-Control", "no-cache");
          if (req.method === "HEAD") {
            res.end();
            return;
          }
          res.end('{"status":"UP"}');
          return;
        }
        next();
      });
    },
  };
}
