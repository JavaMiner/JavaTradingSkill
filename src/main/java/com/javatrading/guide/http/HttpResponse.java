package com.javatrading.guide.http;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * Immutable HTTP response value object with static factory methods
 * enforcing explicit UTF-8 content types.
 */
public final class HttpResponse {

    private final int statusCode;
    private final String contentType;
    private final byte[] body;
    private final String contentDisposition;

    private HttpResponse(int statusCode, String contentType, byte[] body, String contentDisposition) {
        this.statusCode = statusCode;
        this.contentType = Objects.requireNonNull(contentType, "contentType must not be null");
        this.body = Objects.requireNonNull(body, "body must not be null").clone();
        this.contentDisposition = contentDisposition;
    }

    /**
     * Creates an HTML response with {@code text/html; charset=UTF-8}.
     *
     * @param statusCode HTTP status code
     * @param utf8Bytes  pre-encoded UTF-8 body
     */
    public static HttpResponse html(int statusCode, byte[] utf8Bytes) {
        return new HttpResponse(statusCode, "text/html; charset=UTF-8", utf8Bytes, null);
    }

    /**
     * Creates a downloadable HTML attachment. The filename is sanitized to prevent
     * HTTP response header injection: double quotes and CR/LF characters are stripped.
     *
     * @param utf8Bytes pre-encoded UTF-8 body
     * @param filename  attachment filename (sanitized before use)
     */
    public static HttpResponse attachmentHtml(byte[] utf8Bytes, String filename) {
        String safeFilename = Objects.requireNonNull(filename, "filename must not be null")
                .replace("\"", "")
                .replace("\r", "")
                .replace("\n", "");
        return new HttpResponse(200, "text/html; charset=UTF-8", utf8Bytes,
                "attachment; filename=\"" + safeFilename + "\"");
    }

    /**
     * Creates a JSON response with {@code application/json; charset=UTF-8}.
     *
     * @param statusCode HTTP status code
     * @param utf8Bytes  pre-encoded UTF-8 body
     */
    public static HttpResponse json(int statusCode, byte[] utf8Bytes) {
        return new HttpResponse(statusCode, "application/json; charset=UTF-8", utf8Bytes, null);
    }

    /**
     * Creates an SVG response with {@code image/svg+xml; charset=UTF-8}.
     *
     * @param utf8Bytes pre-encoded UTF-8 body
     */
    public static HttpResponse svg(byte[] utf8Bytes) {
        return new HttpResponse(200, "image/svg+xml; charset=UTF-8", utf8Bytes, null);
    }

    /**
     * Creates a plain-text response with {@code text/plain; charset=UTF-8}.
     *
     * @param statusCode HTTP status code
     * @param message    UTF-8 message body
     */
    public static HttpResponse text(int statusCode, String message) {
        byte[] bytes = Objects.requireNonNull(message, "message must not be null").getBytes(StandardCharsets.UTF_8);
        return new HttpResponse(statusCode, "text/plain; charset=UTF-8", bytes, null);
    }

    public int statusCode() {
        return statusCode;
    }

    public String contentType() {
        return contentType;
    }

    /**
     * Returns a defensive copy of the response body so the value object stays immutable.
     */
    public byte[] body() {
        return body.clone();
    }

    public String contentDisposition() {
        return contentDisposition;
    }
}
