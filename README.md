# Java Trading Systems Interview Guide

[![CI](https://github.com/JavaMiner/JavaTradingSkill/actions/workflows/ci.yml/badge.svg)](https://github.com/JavaMiner/JavaTradingSkill/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/JavaMiner/JavaTradingSkill?include_prereleases&label=release)](https://github.com/JavaMiner/JavaTradingSkill/releases)
[![Java](https://img.shields.io/badge/Java_LTS-8%20%7C%2011%20%7C%2017%20%7C%2021%20%7C%2025-007396?logo=openjdk&logoColor=white)](https://adoptium.net/)
[![Dependencies](https://img.shields.io/badge/dependencies-zero%20(Pure%20JDK)-10b981)](pom.xml)
[![Encoding](https://img.shields.io/badge/encoding-UTF--8-blue)](#http-endpoints)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)

A **zero-dependency, pure-Java** embedded HTTP server and standalone offline HTML generator delivering an interactive study guide tailored for **Senior Java Engineer (Trading Systems)** interviews (equities, FX, options, OMS, order routing, and microsecond-level JVM performance).

> **Note:** Repository documentation, source Javadocs, and CI/CD pipelines are in English; the served educational curriculum is written in Polish with standard English capital-markets terminology and an EN→PL interview glossary.

---

## Key Features

- **100% Pure JDK (All Java LTS: 8, 11, 17, 21, 25)**: Built exclusively on standard JDK APIs (`com.sun.net.httpserver.HttpServer`, `java.nio`, `java.util.concurrent`) — zero Spring, Jackson, or external runtime libraries.
- **Resilient Embedded HTTP Server**: Binds to `0.0.0.0` (with automatic fallback scanning across ports `8080..8099`), prints local & LAN IPv4 URLs for smartphone testing, drains request streams for HTTP keep-alive, and shuts down gracefully.
- **Standalone Offline Export**: Generates a self-contained UTF-8 HTML file via `--export` or `GET /download`.
- **Responsive UI (RWD) + Light/Dark Mode**: Sticky desktop sidebar with scroll-spy, mobile drawer navigation, horizontal-overflow-safe code blocks, `localStorage` theme persistence (`prefers-color-scheme` aware), interactive progress checklist, live search/filters, expandable Q&A accordions, and a built-in Java syntax highlighter.

---

## Architecture & Design Patterns

The codebase follows SOLID principles and clean package boundaries under `src/main/java/com/javatrading/guide`:

```text
TradingInterviewGuideApplication (Entry Point)
 ├── config/
 │    └── ServerConfig                  [Builder + Immutable Value Object]
 ├── http/
 │    ├── GuideHttpServer               [Facade + AutoCloseable Lifecycle]
 │    ├── SafeHttpHandler               [Decorator: method guard, error boundary, headers]
 │    ├── HttpRequestRouter             [Front Controller / Command Registry]
 │    ├── RouteHandler                  [Strategy]
 │    └── HttpResponse                  [Immutable Value Object + Static Factory]
 └── render/
      ├── HtmlDocumentAssembler         [Template Method + Pre-encoded Flyweight bytes]
      ├── GuideSectionRegistry          [Registry]
      ├── GuideSection                  [Strategy / Composite Component]
      ├── HtmlBuilder                   [Fluent Builder + XSS/HTML escaping]
      ├── HtmlStylesAndScripts          [Embedded CSS & Pure-JS UI Module]
      └── sections/
           ├── CoreJavaSection          (Section 1)
           ├── ConcurrencySection       (Section 2)
           ├── LowLatencySection        (Section 3)
           ├── TradingSystemsSection    (Section 4)
           ├── NiceToHaveSection        (Section 5)
           └── RecruitmentSection       (Section 6)
```

### Design Patterns Applied

| Pattern | Class(es) | Responsibility |
| :--- | :--- | :--- |
| **Builder** | `ServerConfig.Builder`, `HtmlBuilder`, `HttpRequestRouter.Builder` | Fluent, validated construction of immutable configuration, routing tables, and escaped HTML markup. |
| **Strategy** | `RouteHandler`, `GuideSection` | Decouples HTTP route handling and curriculum section rendering into interchangeable, testable units. |
| **Decorator** | `SafeHttpHandler` | Wraps `RouteHandler` with HTTP method validation (`405`), unhandled error recovery (`500`), stream draining, and UTF-8 security headers. |
| **Front Controller** | `HttpRequestRouter` | Centralizes path dispatching with a clean `404` fallback. |
| **Template Method** | `HtmlDocumentAssembler` | Defines the invariant HTML skeleton (`<head>`, topbar, sidebar, hero, sections, checklist, scripts) while delegating section content to `GuideSection`. |
| **Registry** | `GuideSectionRegistry` | Maintains the ordered curriculum sections used both for rendering and dynamic table-of-contents generation. |
| **Static Factory** | `HttpResponse` | Expressive factory methods (`html`, `attachmentHtml`, `json`, `svg`, `text`) enforcing explicit `charset=UTF-8` content types. |
| **Facade** | `GuideHttpServer` | Hides `HttpServer` socket binding, port fallback, thread-pool management, and shutdown hooks behind `start()` and `close()`. |
| **Flyweight** | `HtmlDocumentAssembler.assembleUtf8Bytes()` | Pre-encodes the entire HTML document into immutable UTF-8 `byte[]` once at startup for zero-allocation request serving. |

---

## Quick Start

### 1. Compile & Run with Pure JDK (`javac` / `java`)

```text
javac -encoding UTF-8 -d out/main src/main/java/com/javatrading/guide/config/*.java src/main/java/com/javatrading/guide/http/*.java src/main/java/com/javatrading/guide/render/*.java src/main/java/com/javatrading/guide/render/sections/*.java src/main/java/com/javatrading/guide/*.java
java -Dfile.encoding=UTF-8 -cp out/main com.javatrading.guide.TradingInterviewGuideApplication
```

### 2. Build & Run with Maven

```text
mvn clean package
java -Dfile.encoding=UTF-8 -jar target/trading-interview-guide-1.0.0.jar
```

### 3. CLI Options

| Flag | Default | Description |
| :--- | :--- | :--- |
| `--port <num>` / `-p <num>` | `8080` (or `PORT` env) | Listening port (automatically scans `+1..+20` if busy). |
| `--host <addr>` | `0.0.0.0` | Network interface bind address. |
| `--export [file.html]` / `-e` | `vistulo-senior-java-trading-guide.html` | Exports standalone UTF-8 HTML to disk and exits. |
| `--help` / `-h` | — | Prints CLI usage information. |

---

## HTTP Endpoints

| Method | Path | Content-Type | Description |
| :--- | :--- | :--- | :--- |
| `GET` / `HEAD` | `/` or `/index.html` | `text/html; charset=UTF-8` | Interactive interview study guide. |
| `GET` | `/download` | `text/html; charset=UTF-8` | Downloads the standalone offline HTML file (`Content-Disposition: attachment`). |
| `GET` | `/health` | `application/json; charset=UTF-8` | Health status JSON (`status`, `charset`, `port`, `startedAt`). |
| `GET` | `/favicon.svg` | `image/svg+xml; charset=UTF-8` | Vector favicon. |

---

## Curriculum Overview

1. **Core Java & Data Structures**: Big-O vs amortized resize pauses, `ArrayList` vs `LinkedList` cache locality, `HashMap` internals (power-of-two masking, treeification), `TreeMap` + `ArrayDeque` order books, fixed-point `long` prices, and primitive open-addressing maps.
2. **Multi-threading & JMM**: `volatile` vs `synchronized` vs `AtomicLong`, *happens-before*, `VarHandle` acquire/release, `ConcurrentHashMap`, `LongAdder`, `StampedLock`, False Sharing (64B cache-line padding), SPSC lock-free Ring Buffer, and Single-Writer Event Loop.
3. **Low-Latency (µs) & JVM Tuning**: Tail latency (`p99.9`), Coordinated Omission, TLAB & Escape Analysis, Flyweight zero-allocation over off-heap `ByteBuffer`, G1GC vs Generational ZGC vs EpsilonGC, `AlwaysPreTouch`, Time-To-Safepoint, `async-profiler`, JFR, and JMH.
4. **Front-Office Trading Systems**: Market basics (Bid/Ask, Spread, Maker/Taker, Slippage), Equities (`CLOB`) vs FX (`OTC`, `RFQ`, `Last Look`), Front-Office E2E workflow, Pre-Trade Risk, OMS State Machine (`Cancel` vs `Fill` race), FIX protocol tags, Smart Order Routing, and execution algos (`TWAP`, `VWAP`, `POV`).
5. **Nice-to-Have Topics**: L1/L2/L3 Market Data, UDP Multicast A/B arbitration, Snapshot + Incremental sync, Time-Series DBs (`kdb+/q`, `QuestDB`, `Chronicle Queue`, `AS-OF JOIN`), and FX Inventory-Skew Pricing Engines.
6. **Vistulo Recruitment Strategy**: 5-stage process breakdown, O(1) sliding-window VWAP coding exercise, EN→PL trading vocabulary, and a 14-day preparation sprint.

---

## Testing & CI/CD Pipeline

The pure-JDK test suite (`TradingGuideTestSuite`) exercises CLI validation, XSS/HTML escaping, UTF-8 document integrity, `--export` file generation, and live HTTP endpoint integration tests (`200`, `404`, `405`, `HEAD`, headers) using `java.net.HttpURLConnection`.

Run tests locally (using any Java LTS: 8, 11, 17, 21, or 25):

```text
javac -encoding UTF-8 -cp out/main -d out/test src/test/java/com/javatrading/guide/TradingGuideTestSuite.java
java -ea -Dfile.encoding=UTF-8 -cp out/main:out/test com.javatrading.guide.TradingGuideTestSuite
```

### GitHub Actions Workflows
- **CI (`.github/workflows/ci.yml`)**: Runs on every push/PR to `main` across **all Java LTS versions: JDK 8, 11, 17, 21, and 25** with strict `-Xlint:all -Werror`, executes `TradingGuideTestSuite`, verifies `--export` and runnable JAR packaging, and checks `mvn clean package`.
- **Release (`.github/workflows/release.yml`)**: Triggered by `v*` tags or manual workflow dispatch; builds and publishes `trading-interview-guide.jar`, `vistulo-senior-java-trading-guide.html`, and `SHA256SUMS.txt` to GitHub Releases.

---

## Contributing & License

See [CONTRIBUTING.md](CONTRIBUTING.md) and [CHANGELOG.md](CHANGELOG.md). Licensed under the [GNU General Public License v3.0](LICENSE).
