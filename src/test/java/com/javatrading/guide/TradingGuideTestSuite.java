package com.javatrading.guide;

import com.javatrading.guide.config.ServerConfig;
import com.javatrading.guide.http.GuideHttpServer;
import com.javatrading.guide.render.GuideSectionRegistry;
import com.javatrading.guide.render.HtmlBuilder;
import com.javatrading.guide.render.HtmlDocumentAssembler;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

/**
 * Pure-JDK automated unit and integration test suite.
 * Runs with zero external testing frameworks via {@code java -ea}.
 */
public final class TradingGuideTestSuite {

    private static int passed = 0;

    private TradingGuideTestSuite() {
    }

    public static void main(String[] args) throws Exception {
        testServerConfigDefaultsAndParsing();
        testServerConfigValidationErrors();
        testHtmlEscaping();
        testDocumentAssemblyAndUtf8Content();
        testExportCliMode();
        testEmbeddedHttpServerEndpoints();
        System.out.println("ALL TESTS PASSED (" + passed + " test suites verified).");
    }

    private static void testServerConfigDefaultsAndParsing() {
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

    private static void testServerConfigValidationErrors() {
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

    private static void testHtmlEscaping() {
        String raw = "<script>alert('xss' & \"test\")</script>";
        String escaped = HtmlBuilder.escapeHtml(raw);
        assertTrue("&lt;script&gt;alert(&#39;xss&#39; &amp; &quot;test&quot;)&lt;/script&gt;".equals(escaped),
                "HTML escaping failed: " + escaped);
        passed++;
    }

    private static void testDocumentAssemblyAndUtf8Content() {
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

        // Verify Polish diacritics survive intact
        assertTrue(html.contains("Wielowątkowość"), "Missing Polish UTF-8 text");
        assertTrue(html.contains("Złożoność obliczeniowa"), "Missing Polish UTF-8 diacritics");
        assertTrue(html.contains("OrderStateMachine.java"), "Missing OMS code example");
        passed++;
    }

    private static void testExportCliMode() throws IOException {
        Path tempDir = Files.createTempDirectory("trading-guide-export-test");
        Path outputFile = tempDir.resolve("guide.html");
        try {
            TradingInterviewGuideApplication.main(new String[]{"--export", outputFile.toString()});
            assertTrue(Files.exists(outputFile), "Exported HTML file does not exist");
            String content = Files.readString(outputFile, StandardCharsets.UTF_8);
            assertTrue(content.contains("Senior Java Engineer (Trading Systems)"), "Exported content invalid");
        } finally {
            Files.deleteIfExists(outputFile);
            Files.deleteIfExists(tempDir);
        }
        passed++;
    }

    private static void testEmbeddedHttpServerEndpoints() throws Exception {
        HtmlDocumentAssembler assembler = new HtmlDocumentAssembler(GuideSectionRegistry.defaultRegistry());
        byte[] htmlBytes = assembler.assembleUtf8Bytes();
        ServerConfig config = ServerConfig.builder().host("127.0.0.1").port(0).build();

        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();

        try (GuideHttpServer server = new GuideHttpServer(config, htmlBytes)) {
            int port = server.start();
            assertTrue(port > 0, "Expected ephemeral bound port > 0");
            String baseUrl = "http://127.0.0.1:" + port;

            HttpResponse<byte[]> indexRes = client.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/")).GET().build(),
                    HttpResponse.BodyHandlers.ofByteArray());
            assertTrue(indexRes.statusCode() == 200, "GET / expected 200, got " + indexRes.statusCode());
            assertHeaderContains(indexRes, "Content-Type", "text/html; charset=UTF-8");
            assertTrue(indexRes.body().length == htmlBytes.length, "GET / body length mismatch");

            HttpResponse<Void> headRes = client.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/"))
                            .method("HEAD", HttpRequest.BodyPublishers.noBody()).build(),
                    HttpResponse.BodyHandlers.discarding());
            assertTrue(headRes.statusCode() == 200, "HEAD / expected 200");

            HttpResponse<String> healthRes = client.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/health")).GET().build(),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            assertTrue(healthRes.statusCode() == 200, "GET /health expected 200");
            assertHeaderContains(healthRes, "Content-Type", "application/json; charset=UTF-8");
            assertTrue(healthRes.body().contains("\"status\":\"UP\""), "Health payload invalid");

            HttpResponse<byte[]> dlRes = client.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/download")).GET().build(),
                    HttpResponse.BodyHandlers.ofByteArray());
            assertTrue(dlRes.statusCode() == 200, "GET /download expected 200");
            assertHeaderContains(dlRes, "Content-Disposition", "attachment");

            HttpResponse<String> svgRes = client.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/favicon.svg")).GET().build(),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            assertTrue(svgRes.statusCode() == 200, "GET /favicon.svg expected 200");
            assertHeaderContains(svgRes, "Content-Type", "image/svg+xml; charset=UTF-8");

            HttpResponse<String> notFoundRes = client.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/missing-route")).GET().build(),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            assertTrue(notFoundRes.statusCode() == 404, "GET /missing-route expected 404");

            HttpResponse<String> methodNotAllowedRes = client.send(
                    HttpRequest.newBuilder(URI.create(baseUrl + "/"))
                            .POST(HttpRequest.BodyPublishers.ofString("x")).build(),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            assertTrue(methodNotAllowedRes.statusCode() == 405, "POST / expected 405");
        }
        passed++;
    }

    private static void assertHeaderContains(HttpResponse<?> response, String headerName, String expectedSubstring) {
        String value = response.headers().firstValue(headerName).orElse("");
        assertTrue(value.contains(expectedSubstring),
                "Header " + headerName + " expected to contain '" + expectedSubstring + "', got '" + value + "'");
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
