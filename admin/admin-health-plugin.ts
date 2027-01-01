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
        const rawUrl = req.url ?? "";
        const path = rawUrl.split("?")[0] ?? "";
        if (
          (req.method === "GET" || req.method === "HEAD") &&
          path === "/admin/signed-out"
        ) {
          // The RefArch gateway has no logout route. Drop the browser session
          // cookie so leftover gateway authentication cannot keep calling /api.
          res.setHeader(
            "Set-Cookie",
            "SESSION=; Path=/; Max-Age=0; HttpOnly; SameSite=Lax"
          );
        }
        if (
          (req.method === "GET" || req.method === "HEAD") &&
          path === "/admin"
        ) {
          const query = rawUrl.includes("?")
            ? rawUrl.slice(rawUrl.indexOf("?"))
            : "";
          res.statusCode = 302;
          res.setHeader("Location", `/admin/${query}`);
          res.end();
          return;
        }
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
