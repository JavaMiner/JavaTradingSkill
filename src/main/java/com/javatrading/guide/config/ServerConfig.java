package com.javatrading.guide.config;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;

/**
 * Immutable server configuration parsed from CLI arguments and environment variables.
 * Uses the Builder pattern for clear, validated construction.
 */
public final class ServerConfig {

    public static final int DEFAULT_PORT = 8080;
    public static final String DEFAULT_HOST = "0.0.0.0";
    public static final String DEFAULT_EXPORT_FILENAME = "vistulo-senior-java-trading-guide.html";

    private final String host;
    private final int port;
    private final Path exportPath;
    private final boolean helpRequested;

    private ServerConfig(Builder builder) {
        this.host = builder.host;
        this.port = builder.port;
        this.exportPath = builder.exportPath;
        this.helpRequested = builder.helpRequested;
    }

    /**
     * Returns the bind address.
     */
    public String host() {
        return host;
    }

    /**
     * Returns the bind port ({@code 0} means an ephemeral port chosen by the OS).
     */
    public int port() {
        return port;
    }

    /**
     * Returns the export target path, or {@code null} when not in export mode.
     */
    public Path exportPath() {
        return exportPath;
    }

    /**
     * Returns {@code true} when an export path was configured.
     */
    public boolean isExportMode() {
        return exportPath != null;
    }

    /**
     * Returns {@code true} when {@code --help}/{@code -h} was requested.
     */
    public boolean isHelpRequested() {
        return helpRequested;
    }

    /**
     * Returns a new {@link Builder} with default host/port.
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Parses CLI arguments (and the {@code PORT} environment variable) into a validated config.
     *
     * @param args CLI arguments, or {@code null} for defaults
     * @return the parsed configuration
     * @throws IllegalArgumentException on unknown arguments or invalid values
     */
    public static ServerConfig fromArgs(String[] args) {
        Builder builder = builder().port(resolveInitialPort());
        if (args == null) {
            return builder.build();
        }

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if ("--help".equals(arg) || "-h".equals(arg)) {
                builder.helpRequested(true);
            } else if ("--port".equals(arg) || "-p".equals(arg)) {
                if (i + 1 >= args.length) {
                    throw new IllegalArgumentException("Missing value after " + arg);
                }
                builder.port(parsePort(args[++i]));
            } else if (arg.startsWith("--port=")) {
                builder.port(parsePort(arg.substring("--port=".length())));
            } else if ("--host".equals(arg)) {
                if (i + 1 >= args.length) {
                    throw new IllegalArgumentException("Missing value after --host");
                }
                builder.host(args[++i]);
            } else if (arg.startsWith("--host=")) {
                builder.host(arg.substring("--host=".length()));
            } else if ("--export".equals(arg) || "-e".equals(arg)) {
                if (i + 1 >= args.length || args[i + 1].startsWith("-")) {
                    builder.exportPath(Paths.get(DEFAULT_EXPORT_FILENAME));
                } else {
                    builder.exportPath(Paths.get(args[++i]));
                }
            } else if (arg.startsWith("--export=")) {
                String pathValue = arg.substring("--export=".length()).trim();
                builder.exportPath(Paths.get(pathValue.isEmpty() ? DEFAULT_EXPORT_FILENAME : pathValue));
            } else {
                throw new IllegalArgumentException("Unknown argument: " + arg);
            }
        }
        return builder.build();
    }

    private static int resolveInitialPort() {
        String envPort = System.getenv("PORT");
        if (envPort != null && !envPort.trim().isEmpty()) {
            try {
                return parsePort(envPort);
            } catch (IllegalArgumentException ignored) {
                return DEFAULT_PORT;
            }
        }
        return DEFAULT_PORT;
    }

    private static int parsePort(String raw) {
        try {
            return validatePort(Integer.parseInt(raw.trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid port number: " + raw, e);
        }
    }

    private static int validatePort(int port) {
        if (port < 0 || port > 65535) {
            throw new IllegalArgumentException("Port out of range (0-65535): " + port);
        }
        return port;
    }

    /**
     * Builder for {@link ServerConfig} with validated setters.
     */
    public static final class Builder {
        private String host = DEFAULT_HOST;
        private int port = DEFAULT_PORT;
        private Path exportPath;
        private boolean helpRequested;

        private Builder() {
        }

        public Builder host(String host) {
            Objects.requireNonNull(host, "host must not be null");
            String trimmed = host.trim();
            if (trimmed.isEmpty()) {
                throw new IllegalArgumentException("host must not be blank");
            }
            this.host = trimmed;
            return this;
        }

        public Builder port(int port) {
            this.port = validatePort(port);
            return this;
        }

        public Builder exportPath(Path exportPath) {
            this.exportPath = Objects.requireNonNull(exportPath, "exportPath must not be null");
            return this;
        }

        public Builder helpRequested(boolean helpRequested) {
            this.helpRequested = helpRequested;
            return this;
        }

        public ServerConfig build() {
            return new ServerConfig(this);
        }
    }
}
