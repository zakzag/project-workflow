import { stat, readFile } from "node:fs/promises";
import { createServer, type IncomingMessage, type ServerResponse } from "node:http";
import path from "node:path";
import { fileURLToPath } from "node:url";
import { coreInfo } from "@project-workflow/core";

const host = process.env.HOST ?? "127.0.0.1";
const port = Number.parseInt(process.env.PORT ?? "3000", 10);
const moduleDir = path.dirname(fileURLToPath(import.meta.url));
const webDistDir = process.env.WEB_DIST_DIR
  ? path.resolve(process.env.WEB_DIST_DIR)
  : path.resolve(moduleDir, "../../web/dist");

const contentTypes: Record<string, string> = {
  ".css": "text/css; charset=utf-8",
  ".html": "text/html; charset=utf-8",
  ".js": "text/javascript; charset=utf-8",
  ".json": "application/json; charset=utf-8",
  ".svg": "image/svg+xml",
  ".woff2": "font/woff2"
};

function sendJson(response: ServerResponse, status: number, body: unknown): void {
  const data = JSON.stringify(body);
  response.writeHead(status, {
    "content-type": "application/json; charset=utf-8",
    "content-length": Buffer.byteLength(data)
  });
  response.end(data);
}

async function resolveStaticFile(relativePath: string): Promise<string | null> {
  const requestedPath = path.resolve(webDistDir, relativePath || "index.html");

  if (requestedPath !== webDistDir && !requestedPath.startsWith(`${webDistDir}${path.sep}`)) {
    return null;
  }

  const fileStat = await stat(requestedPath).catch(() => null);

  if (fileStat?.isFile()) {
    return requestedPath;
  }

  if (path.extname(relativePath) === "") {
    const fallbackPath = path.join(webDistDir, "index.html");
    const fallbackStat = await stat(fallbackPath).catch(() => null);
    return fallbackStat?.isFile() ? fallbackPath : null;
  }

  return null;
}

async function handleRequest(request: IncomingMessage, response: ServerResponse): Promise<void> {
  const url = new URL(request.url ?? "/", `http://${request.headers.host ?? host}`);

  if (url.pathname === "/api/health") {
    sendJson(response, 200, { status: "ok", core: coreInfo });
    return;
  }

  if (request.method !== "GET" && request.method !== "HEAD") {
    sendJson(response, 405, { error: "Method not allowed" });
    return;
  }

  let relativePath: string;
  try {
    relativePath = decodeURIComponent(url.pathname).replace(/^\/+/, "");
  } catch {
    sendJson(response, 400, { error: "Bad request" });
    return;
  }

  const filePath = await resolveStaticFile(relativePath);

  if (!filePath) {
    sendJson(response, 404, { error: "Not found" });
    return;
  }

  const data = await readFile(filePath);
  response.writeHead(200, {
    "content-type": contentTypes[path.extname(filePath).toLowerCase()] ?? "application/octet-stream",
    "content-length": data.length
  });
  response.end(request.method === "HEAD" ? undefined : data);
}

const server = createServer((request, response) => {
  void handleRequest(request, response).catch((error: unknown) => {
    console.error(error);

    if (response.headersSent) {
      response.end();
      return;
    }

    sendJson(response, 500, { error: "Internal server error" });
  });
});

server.listen(port, host, () => {
  console.log(`Project Workflow server listening on http://${host}:${port}`);
});
