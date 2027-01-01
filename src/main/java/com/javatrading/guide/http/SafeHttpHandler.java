package com.javatrading.guide.http;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Objects;

/**
 * Decorator around a {@link RouteHandler} providing:
 * <ul>
 *   <li>HTTP method validation (GET, HEAD, OPTIONS)</li>
 *   <li>Unhandled exception recovery (500 response instead of dropping TCP socket)</li>
 *   <li>Request stream draining for clean HTTP keep-alive reuse</li>
 *   <li>Security &amp; no-cache response headers</li>
 * </ul>
 */
public final class SafeHttpHandler implements HttpHandler {

    private static final int DRAIN_BUFFER_SIZE = 1024;

    private final RouteHandler delegate;

    public SafeHttpHandler(RouteHandler delegate) {
        this.delegate = Objects.requireNonNull(delegate, "delegate must not be null");
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            if ("OPTIONS".equalsIgnoreCase(method)) {
                drainInputStream(exchange.getRequestBody());
                Headers headers = exchange.getResponseHeaders();
                headers.set("Allow", "GET, HEAD, OPTIONS");
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
                return;
            }
            if (!"GET".equalsIgnoreCase(method) && !"HEAD".equalsIgnoreCase(method)) {
                sendResponse(exchange, HttpResponse.text(405,
                        "Method Not Allowed (supported: GET, HEAD, OPTIONS)"));
                return;
            }
            HttpResponse response = delegate.handle(exchange);
            sendResponse(exchange, response);
        } catch (Exception t) {
            t.printStackTrace(System.err);
            try {
                sendResponse(exchange, HttpResponse.text(500, "Internal Server Error"));
            } catch (IOException ignored) {
                exchange.close();
            }
        }
    }

    private static void sendResponse(HttpExchange exchange, HttpResponse response) throws IOException {
        drainInputStream(exchange.getRequestBody());
        Headers headers = exchange.getResponseHeaders();
        headers.set("Content-Type", response.contentType());
        headers.set("X-Content-Type-Options", "nosniff");
        headers.set("Cache-Control", "no-cache, no-store, must-revalidate");
        headers.set("Pragma", "no-cache");
        if (response.contentDisposition() != null) {
            headers.set("Content-Disposition", response.contentDisposition());
        }

        byte[] body = response.body();
        if ("HEAD".equalsIgnoreCase(exchange.getRequestMethod())) {
            headers.set("Content-Length", String.valueOf(body.length));
            exchange.sendResponseHeaders(response.statusCode(), -1);
            exchange.close();
            return;
        }

        exchange.sendResponseHeaders(response.statusCode(), body.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(body);
            os.flush();
        }
    }

    private static void drainInputStream(InputStream is) {
        if (is == null) {
            return;
        }
        byte[] buffer = new byte[DRAIN_BUFFER_SIZE];
        try {
            while (is.read(buffer) != -1) {
                // Drain remaining request bytes for clean HTTP/1.1 keep-alive connections
            }
            is.close();
        } catch (IOException ignored) {
            // Client already closed the request stream
        }
    }
}
