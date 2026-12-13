package com.javatrading.guide.http;

import com.javatrading.guide.config.ServerConfig;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.BindException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Facade managing the embedded {@link HttpServer} lifecycle, port fallback,
 * thread pool execution, and graceful shutdown.
 */
public final class GuideHttpServer implements AutoCloseable {

    private static final int MAX_PORT_FALLBACK_TRIES = 20;
    private static final int SOCKET_BACKLOG = 128;

    private static final String FAVICON_SVG =
            "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 64 64'>"
            + "<rect width='64' height='64' rx='14' fill='#0f172a'/>"
            + "<path d='M12 44 L24 30 L34 36 L52 16' stroke='#10b981' stroke-width='5' fill='none' stroke-linecap='round' stroke-linejoin='round'/>"
            + "<circle cx='52' cy='16' r='4.5' fill='#38bdf8'/>"
            + "<text x='12' y='24' fill='#e2e8f0' font-family='monospace' font-size='13' font-weight='bold'>JAVA</text>"
            + "</svg>";

    private final ServerConfig config;
    private final byte[] guideHtmlBytes;
    private HttpServer server;
    private ExecutorService executor;
    private int boundPort = -1;

    public GuideHttpServer(ServerConfig config, byte[] guideHtmlBytes) {
        this.config = Objects.requireNonNull(config, "config must not be null");
        this.guideHtmlBytes = Objects.requireNonNull(guideHtmlBytes, "guideHtmlBytes must not be null");
    }

    public int start() throws IOException {
        if (server != null) {
            return boundPort;
        }
        int requestedPort = config.port();
        IOException lastBindError = null;
        int maxAttempts = (requestedPort == 0) ? 1 : MAX_PORT_FALLBACK_TRIES;

        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            int candidatePort = (requestedPort == 0) ? 0 : (requestedPort + attempt);
            if (candidatePort > 65535) {
                break;
            }
            try {
                InetSocketAddress address = new InetSocketAddress(config.host(), candidatePort);
                server = HttpServer.create(address, SOCKET_BACKLOG);
                boundPort = server.getAddress().getPort();
                break;
            } catch (BindException e) {
                lastBindError = e;
                if (attempt == 0) {
                    System.out.println("Notice: port " + candidatePort + " is busy, scanning next available port...");
                }
            }
        }

        if (server == null) {
            throw new IOException("Unable to bind any port starting from " + requestedPort, lastBindError);
        }

        final byte[] faviconBytes = FAVICON_SVG.getBytes(StandardCharsets.UTF_8);
        final byte[] healthBytes = ("{\"status\":\"UP\",\"charset\":\"UTF-8\",\"port\":" + boundPort
                + ",\"startedAt\":\"" + Instant.now().toString() + "\"}").getBytes(StandardCharsets.UTF_8);

        HttpRequestRouter router = HttpRequestRouter.builder()
                .register("/", exchange -> HttpResponse.html(200, guideHtmlBytes))
                .register("/index.html", exchange -> HttpResponse.html(200, guideHtmlBytes))
                .register("/download", exchange -> HttpResponse.attachmentHtml(guideHtmlBytes, ServerConfig.DEFAULT_EXPORT_FILENAME))
                .register("/favicon.svg", exchange -> HttpResponse.svg(faviconBytes))
                .register("/favicon.ico", exchange -> HttpResponse.svg(faviconBytes))
                .register("/health", exchange -> HttpResponse.json(200, healthBytes))
                .build();

        server.createContext("/", new SafeHttpHandler(router));
        int threads = Math.max(4, Runtime.getRuntime().availableProcessors());
        executor = Executors.newFixedThreadPool(threads);
        server.setExecutor(executor);
        server.start();
        return boundPort;
    }

    public int boundPort() {
        return boundPort;
    }

    public void printStartupBanner() {
        System.out.println("=================================================================");
        System.out.println("  Senior Java Engineer (Trading Systems) - Interview Guide");
        System.out.println("  Pure JDK HTTP Server running (UTF-8, zero dependencies)");
        System.out.println("=================================================================");
        System.out.println("  Bind:        " + config.host() + ":" + boundPort);
        System.out.println("  Local:       http://localhost:" + boundPort + "/");
        System.out.println("  Loopback:    http://127.0.0.1:" + boundPort + "/");
        if ("0.0.0.0".equals(config.host()) || "::".equals(config.host())) {
            for (String ip : getLocalIpv4Addresses()) {
                System.out.println("  LAN:         http://" + ip + ":" + boundPort + "/");
            }
        }
        System.out.println("  Offline DL:  http://localhost:" + boundPort + "/download");
        System.out.println("  Healthcheck: http://localhost:" + boundPort + "/health");
        System.out.println("  Press Ctrl+C to stop the server.");
        System.out.println("=================================================================");
    }

    public void registerShutdownHook() {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nShutting down HTTP server...");
            close();
        }, "http-shutdown-hook"));
    }

    @Override
    public void close() {
        if (server != null) {
            server.stop(1);
            server = null;
        }
        if (executor != null) {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(3, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException ignored) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
            executor = null;
        }
    }

    private static List<String> getLocalIpv4Addresses() {
        List<String> addresses = new ArrayList<>();
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces != null && interfaces.hasMoreElements()) {
                NetworkInterface nif = interfaces.nextElement();
                if (!nif.isUp() || nif.isLoopback() || nif.isVirtual()) {
                    continue;
                }
                Enumeration<InetAddress> inetAddresses = nif.getInetAddresses();
                while (inetAddresses.hasMoreElements()) {
                    InetAddress addr = inetAddresses.nextElement();
                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress()) {
                        addresses.add(addr.getHostAddress());
                    }
                }
            }
        } catch (Exception ignored) {
            // Skip if network enumeration is restricted
        }
        return addresses;
    }
}
