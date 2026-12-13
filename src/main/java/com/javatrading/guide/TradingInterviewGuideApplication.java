package com.javatrading.guide;

import com.javatrading.guide.config.ServerConfig;
import com.javatrading.guide.http.GuideHttpServer;
import com.javatrading.guide.render.GuideSectionRegistry;
import com.javatrading.guide.render.HtmlDocumentAssembler;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Application entry point for the pure-Java Trading Systems Interview Guide.
 */
public final class TradingInterviewGuideApplication {

    private TradingInterviewGuideApplication() {
    }

    public static void main(String[] args) {
        ServerConfig config;
        try {
            config = ServerConfig.fromArgs(args);
        } catch (IllegalArgumentException e) {
            System.err.println("Argument error: " + e.getMessage());
            printUsage();
            System.exit(1);
            return;
        }

        if (config.isHelpRequested()) {
            printUsage();
            return;
        }

        HtmlDocumentAssembler assembler = new HtmlDocumentAssembler(GuideSectionRegistry.defaultRegistry());
        byte[] htmlBytes = assembler.assembleUtf8Bytes();

        if (config.isExportMode()) {
            exportStandaloneHtml(config.exportPath(), htmlBytes);
            return;
        }

        GuideHttpServer server = new GuideHttpServer(config, htmlBytes);
        try {
            server.start();
            server.registerShutdownHook();
            server.printStartupBanner();
        } catch (IOException e) {
            System.err.println("Failed to start HTTP server: " + e.getMessage());
            e.printStackTrace(System.err);
            server.close();
            System.exit(1);
        }
    }

    private static void exportStandaloneHtml(Path exportPath, byte[] htmlBytes) {
        try {
            Path target = exportPath.toAbsolutePath();
            if (target.getParent() != null) {
                Files.createDirectories(target.getParent());
            }
            Files.write(target, htmlBytes);
            System.out.println("Exported standalone UTF-8 HTML guide: " + target);
            System.out.println("Size: " + htmlBytes.length + " bytes");
        } catch (IOException e) {
            System.err.println("Failed to export HTML guide: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void printUsage() {
        System.out.println("TradingInterviewGuideApplication - Senior Java Engineer (Trading Systems)");
        System.out.println("Options:");
        System.out.println("  --port <num> / -p <num>   HTTP server port (default 8080 or PORT env var)");
        System.out.println("  --host <addr>             Bind address (default 0.0.0.0)");
        System.out.println("  --export [file.html]      Write standalone UTF-8 HTML guide and exit");
        System.out.println("  --help / -h               Show this help message");
    }
}
