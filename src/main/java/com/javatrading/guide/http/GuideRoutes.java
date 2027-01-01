package com.javatrading.guide.http;

import com.javatrading.guide.config.ServerConfig;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

/**
 * Factory that builds the guide's HTTP route table.
 * <p>
 * Keeps {@link GuideHttpServer} focused on socket lifecycle (binding, executor,
 * shutdown) while the endpoint definitions live in a single, testable place.
 */
public final class GuideRoutes {

    private GuideRoutes() {
    }

    /**
     * Builds the front controller for the guide endpoints.
     *
     * @param guideHtmlBytes pre-rendered UTF-8 HTML document
     * @param faviconBytes   raw SVG favicon bytes
     * @param boundPort      actual bound port, reported by the {@code /health} endpoint
     * @return configured {@link RouteHandler} registry
     */
    public static RouteHandler create(byte[] guideHtmlBytes, byte[] faviconBytes, int boundPort) {
        byte[] healthBytes = ("{\"status\":\"UP\",\"charset\":\"UTF-8\",\"port\":" + boundPort
                + ",\"startedAt\":\"" + Instant.now().toString() + "\"}").getBytes(StandardCharsets.UTF_8);
        return HttpRequestRouter.builder()
                .register("/", exchange -> HttpResponse.html(200, guideHtmlBytes))
                .register("/index.html", exchange -> HttpResponse.html(200, guideHtmlBytes))
                .register("/download", exchange -> HttpResponse.attachmentHtml(guideHtmlBytes, ServerConfig.DEFAULT_EXPORT_FILENAME))
                .register("/favicon.svg", exchange -> HttpResponse.svg(faviconBytes))
                .register("/health", exchange -> HttpResponse.json(200, healthBytes))
                .build();
    }
}
