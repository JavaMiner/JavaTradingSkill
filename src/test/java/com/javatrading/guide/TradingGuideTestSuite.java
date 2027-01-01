package com.javatrading.guide;

import com.javatrading.guide.config.ServerConfig;
import com.javatrading.guide.http.GuideHttpServer;
import com.javatrading.guide.render.GuideSectionRegistry;
import com.javatrading.guide.render.HtmlBuilder;
import com.javatrading.guide.render.HtmlDocumentAssembler;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Pure-JDK (Java 8+) automated unit and integration test suite.
 * Runs with zero external testing frameworks via {@code java -ea}.
 */
public final class TradingGuideTestSuite {

    private static final int READ_BUFFER_SIZE = 4096;

    private int passed = 0;

    public static void main(String[] args) throws Exception {
        TradingGuideTestSuite suite = new TradingGuideTestSuite();
        suite.testServerConfigDefaultsAndParsing();
        suite.testServerConfigValidationErrors();
        suite.testHtmlEscaping();
        suite.testDocumentAssemblyAndUtf8Content();
        suite.testExportCliMode();
        suite.testEmbeddedHttpServerEndpoints();
        System.out.println("ALL TESTS PASSED (" + suite.passed + " test suites verified).");
    }

    private void testServerConfigDefaultsAndParsing() {
        ServerConfig defaults = ServerConfig.fromArgs(new String[0]);
        assertTrue(ServerConfig.DEFAULT_HOST.equals(defaults.host()), "Default host mismatch");
        assertTrue(defaults.port() == ServerConfig.DEFAULT_PORT, "Default port mismatch");
        assertTrue(!defaults.isExportMode(), "Should not be export mode by default");
        assertTrue(!defaults.isHelpRequested(), "Should not request help by default");

        ServerConfig custom = ServerConfig.fromArgs(new String[]{
                "--host", "127.0.0.1", "--port=9095", "--export", "out/guide.html"
        });
        assertTrue("127.0.0.1".equals(custom.host()), "Custom host mismatch");
        assertTrue(custom.port() == 9095, "Custom port mismatch");
        assertTrue(custom.isExportMode(), "Export mode should be enabled");
        assertTrue(custom.exportPath().toString().endsWith("guide.html"), "Export path mismatch");
        passed++;
    }

    private void testServerConfigValidationErrors() {
        boolean threwInvalidPort = false;
        try {
            ServerConfig.fromArgs(new String[]{"--port", "70000"});
        } catch (IllegalArgumentException expected) {
            threwInvalidPort = true;
        }
        assertTrue(threwInvalidPort, "Expected IllegalArgumentException for port 70000");

        boolean threwUnknownArg = false;
        try {
            ServerConfig.fromArgs(new String[]{"--nonexistent"});
        } catch (IllegalArgumentException expected) {
            threwUnknownArg = true;
        }
        assertTrue(threwUnknownArg, "Expected IllegalArgumentException for unknown argument");
        passed++;
    }

    private void testHtmlEscaping() {
        String raw = "<script>alert('xss' & \"test\")</script>";
        String escaped = HtmlBuilder.escapeHtml(raw);
        assertTrue("&lt;script&gt;alert(&#39;xss&#39; &amp; &quot;test&quot;)&lt;/script&gt;".equals(escaped),
                "HTML escaping failed: " + escaped);
        passed++;
    }

    private void testDocumentAssemblyAndUtf8Content() {
        HtmlDocumentAssembler assembler = new HtmlDocumentAssembler(GuideSectionRegistry.defaultRegistry());
        String html = assembler.assembleHtml();

        assertTrue(html.startsWith("<!DOCTYPE html>"), "Missing DOCTYPE");
        assertTrue(html.contains("<meta charset='UTF-8'>"), "Missing UTF-8 meta tag");
        assertTrue(html.contains("data-theme"), "Missing Light/Dark theme switcher support");
        assertTrue(html.contains("localStorage"), "Missing localStorage persistence");

        String[] requiredIds = {"sec-1", "sec-2", "sec-3", "sec-4", "sec-5", "sec-6", "sec-checklist"};
        for (String id : requiredIds) {
            assertTrue(html.contains("id='" + id + "'"), "Missing section id: " + id);
        }

        // Verify Polish diacritics and Java LTS overview survive intact
        assertTrue(html.contains("Wielowątkowość"), "Missing Polish UTF-8 text");
        assertTrue(html.contains("Złożoność obliczeniowa"), "Missing Polish UTF-8 diacritics");
        assertTrue(html.contains("Java 25 (LTS)"), "Missing Java 25 LTS section");
        assertTrue(html.contains("OrderStateMachine.java"), "Missing OMS code example");
        passed++;
    }

    private void testExportCliMode() throws IOException {
        Path tempDir = Files.createTempDirectory("trading-guide-export-test");
        Path outputFile = tempDir.resolve("guide.html");
        try {
            int exitCode = TradingInterviewGuideApplication.run(new String[]{"--export", outputFile.toString()});
            assertTrue(exitCode == 0, "Export run() expected exit code 0, got " + exitCode);
            assertTrue(Files.exists(outputFile), "Exported HTML file does not exist");
            String content = new String(Files.readAllBytes(outputFile), StandardCharsets.UTF_8);
            assertTrue(content.contains("Senior Java Engineer (Trading Systems)"), "Exported content invalid");
        } finally {
            Files.deleteIfExists(outputFile);
            Files.deleteIfExists(tempDir);
        }
        passed++;
    }

    private void testEmbeddedHttpServerEndpoints() throws Exception {
        HtmlDocumentAssembler assembler = new HtmlDocumentAssembler(GuideSectionRegistry.defaultRegistry());
        byte[] htmlBytes = assembler.assembleUtf8Bytes();
        ServerConfig config = ServerConfig.builder().host("127.0.0.1").port(0).build();

        try (GuideHttpServer server = new GuideHttpServer(config, htmlBytes)) {
            int port = server.start();
            assertTrue(port > 0, "Expected ephemeral bound port > 0");
            String baseUrl = "http://127.0.0.1:" + port;

            HttpResult indexRes = sendRequest("GET", baseUrl + "/", null);
            assertTrue(indexRes.status == 200, "GET / expected 200, got " + indexRes.status);
            assertContains(indexRes.contentType, "text/html; charset=UTF-8", "GET / Content-Type");
            assertTrue(indexRes.body.length == htmlBytes.length, "GET / body length mismatch");

            HttpResult headRes = sendRequest("HEAD", baseUrl + "/", null);
            assertTrue(headRes.status == 200, "HEAD / expected 200, got " + headRes.status);

            HttpResult healthRes = sendRequest("GET", baseUrl + "/health", null);
            assertTrue(healthRes.status == 200, "GET /health expected 200");
            assertContains(healthRes.contentType, "application/json; charset=UTF-8", "GET /health Content-Type");
            assertContains(new String(healthRes.body, StandardCharsets.UTF_8), "\"status\":\"UP\"", "Health payload");

            HttpResult dlRes = sendRequest("GET", baseUrl + "/download", null);
            assertTrue(dlRes.status == 200, "GET /download expected 200");
            assertContains(dlRes.contentDisposition, "attachment", "GET /download Content-Disposition");

            HttpResult svgRes = sendRequest("GET", baseUrl + "/favicon.svg", null);
            assertTrue(svgRes.status == 200, "GET /favicon.svg expected 200");
            assertContains(svgRes.contentType, "image/svg+xml; charset=UTF-8", "GET /favicon.svg Content-Type");

            HttpResult notFoundRes = sendRequest("GET", baseUrl + "/missing-route", null);
            assertTrue(notFoundRes.status == 404, "GET /missing-route expected 404");

            HttpResult methodNotAllowedRes = sendRequest("POST", baseUrl + "/", "x");
            assertTrue(methodNotAllowedRes.status == 405, "POST / expected 405");
        }
        passed++;
    }

    private static HttpResult sendRequest(String method, String urlString, String requestBody) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) URI.create(urlString).toURL().openConnection();
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);
        conn.setRequestMethod(method);
        if (requestBody != null) {
            conn.setDoOutput(true);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(requestBody.getBytes(StandardCharsets.UTF_8));
            }
        }
        int status = conn.getResponseCode();
        String contentType = conn.getHeaderField("Content-Type");
        String contentDisposition = conn.getHeaderField("Content-Disposition");
        byte[] bodyBytes = new byte[0];
        if (!"HEAD".equalsIgnoreCase(method)) {
            InputStream stream = (status >= 400) ? conn.getErrorStream() : conn.getInputStream();
            if (stream != null) {
                bodyBytes = readAll(stream);
            }
        }
        conn.disconnect();
        return new HttpResult(status, contentType == null ? "" : contentType,
                contentDisposition == null ? "" : contentDisposition, bodyBytes);
    }

    private static byte[] readAll(InputStream is) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buf = new byte[READ_BUFFER_SIZE];
        int read;
        try (InputStream in = is) {
            while ((read = in.read(buf)) != -1) {
                baos.write(buf, 0, read);
            }
        }
        return baos.toByteArray();
    }

    private static final class HttpResult {
        final int status;
        final String contentType;
        final String contentDisposition;
        final byte[] body;

        HttpResult(int status, String contentType, String contentDisposition, byte[] body) {
            this.status = status;
            this.contentType = contentType;
            this.contentDisposition = contentDisposition;
            this.body = body;
        }
    }

    private void assertContains(String actual, String expectedSubstring, String label) {
        assertTrue(actual != null && actual.contains(expectedSubstring),
                label + " expected to contain '" + expectedSubstring + "', got '" + actual + "'");
    }

    private void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
