package com.javatrading.guide.http;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Front Controller / Command Registry dispatching request paths
 * to pre-registered {@link RouteHandler} strategies.
 */
public final class HttpRequestRouter implements RouteHandler {

    private final Map<String, RouteHandler> routes;
    private final byte[] notFoundBody;

    private HttpRequestRouter(Map<String, RouteHandler> routes) {
        this.routes = Collections.unmodifiableMap(new HashMap<>(routes));
        this.notFoundBody = ("<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'>"
                + "<title>404 - Not Found</title></head>"
                + "<body style='font-family:sans-serif;padding:2rem;'>"
                + "<h1>404 - Page Not Found</h1>"
                + "<p><a href='/'>Back to the Senior Java Trading Systems guide</a></p>"
                + "</body></html>").getBytes(StandardCharsets.UTF_8);
    }

    public static Builder builder() {
        return new Builder();
    }

    @Override
    public HttpResponse handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        RouteHandler handler = routes.get(path);
        if (handler != null) {
            return handler.handle(exchange);
        }
        return HttpResponse.html(404, notFoundBody);
    }

    public static final class Builder {
        private final Map<String, RouteHandler> routes = new HashMap<>();

        private Builder() {
        }

        public Builder register(String path, RouteHandler handler) {
            Objects.requireNonNull(path, "path must not be null");
            Objects.requireNonNull(handler, "handler must not be null");
            if (routes.containsKey(path)) {
                throw new IllegalArgumentException("Duplicate route registered: " + path);
            }
            routes.put(path, handler);
            return this;
        }

        public HttpRequestRouter build() {
            return new HttpRequestRouter(routes);
        }
    }
}
