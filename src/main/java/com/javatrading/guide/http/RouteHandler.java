package com.javatrading.guide.http;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;

/**
 * Strategy interface for handling routed HTTP requests.
 */
@FunctionalInterface
public interface RouteHandler {

    HttpResponse handle(HttpExchange exchange) throws IOException;
}
