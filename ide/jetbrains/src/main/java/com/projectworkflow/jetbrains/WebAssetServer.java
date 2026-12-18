package com.projectworkflow.jetbrains;

import com.intellij.openapi.Disposable;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

final class WebAssetServer implements Disposable {
    private static final String FALLBACK_URL = "http://127.0.0.1:3000/";

    private final HttpServer server;
    private final String url;

    WebAssetServer() {
        HttpServer started = null;

        try {
            if (WebAssetServer.class.getClassLoader().getResource("web/index.html") != null) {
                started = startServer();
            }
        } catch (IOException ignored) {
            started = null;
        }

        this.server = started;
        this.url = started == null
            ? FALLBACK_URL
            : "http://127.0.0.1:" + started.getAddress().getPort() + "/";
    }

    String getUrl() {
        return url;
    }

    @Override
    public void dispose() {
        if (server != null) {
            server.stop(0);
        }
    }

    private static HttpServer startServer() throws IOException {
        HttpServer httpServer = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        httpServer.createContext("/", WebAssetServer::handle);
        httpServer.start();
        return httpServer;
    }

    private static void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();

        if (!"GET".equals(method) && !"HEAD".equals(method)) {
            exchange.sendResponseHeaders(405, -1);
            exchange.close();
            return;
        }

        String requestPath = exchange.getRequestURI().getPath();

        if (requestPath == null || requestPath.isEmpty() || "/".equals(requestPath)) {
            requestPath = "/index.html";
        }

        if (requestPath.contains("..")) {
            sendText(exchange, 400, "Bad request");
            return;
        }

        String resourcePath = "web" + requestPath;
        InputStream stream = WebAssetServer.class.getClassLoader().getResourceAsStream(resourcePath);

        if (stream == null && !requestPath.contains(".")) {
            resourcePath = "web/index.html";
            stream = WebAssetServer.class.getClassLoader().getResourceAsStream(resourcePath);
        }

        if (stream == null) {
            sendText(exchange, 404, "Not found");
            return;
        }

        byte[] body;

        try (InputStream input = stream) {
            body = input.readAllBytes();
        }

        exchange.getResponseHeaders().set("Content-Type", contentType(resourcePath));
        exchange.getResponseHeaders().set("Cache-Control", "no-store");

        if ("HEAD".equals(method)) {
            exchange.sendResponseHeaders(200, -1);
        } else {
            exchange.sendResponseHeaders(200, body.length);

            try (OutputStream output = exchange.getResponseBody()) {
                output.write(body);
            }
        }

        exchange.close();
    }

    private static void sendText(HttpExchange exchange, int status, String text) throws IOException {
        byte[] body = text.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        exchange.sendResponseHeaders(status, body.length);

        try (OutputStream output = exchange.getResponseBody()) {
            output.write(body);
        }
    }

    private static String contentType(String resourcePath) {
        String path = resourcePath.toLowerCase(Locale.ROOT);

        if (path.endsWith(".html")) {
            return "text/html; charset=utf-8";
        }

        if (path.endsWith(".js") || path.endsWith(".mjs")) {
            return "text/javascript; charset=utf-8";
        }

        if (path.endsWith(".css")) {
            return "text/css; charset=utf-8";
        }

        if (path.endsWith(".json")) {
            return "application/json; charset=utf-8";
        }

        if (path.endsWith(".svg")) {
            return "image/svg+xml";
        }

        if (path.endsWith(".woff2")) {
            return "font/woff2";
        }

        return "application/octet-stream";
    }
}
