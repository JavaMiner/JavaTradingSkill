# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2026-12-13

### Added
- Modular pure-JDK 8+ architecture under `com.javatrading.guide` with zero external runtime dependencies, verified across all Java LTS releases (8, 11, 17, 21, 25).
- Design patterns: Builder (`ServerConfig`, `HtmlBuilder`), Strategy (`RouteHandler`, `GuideSection`), Decorator (`SafeHttpHandler`), Front Controller (`HttpRequestRouter`), Template Method (`HtmlDocumentAssembler`), Registry (`GuideSectionRegistry`), and Facade (`GuideHttpServer`).
- Embedded `HttpServer` with automatic port fallback, UTF-8 enforcement across all HTTP/HTML layers, `/health`, `/download`, and `/favicon.svg` endpoints, plus CLI `--export` offline HTML generation.
- Responsive educational guide covering Core Java & data structures, Multi-threading & JMM, Low-Latency JVM tuning, Front-Office trading systems (Equities, FX, OMS, SOR), Market Data / TSDB / Pricing, and the Vistulo recruitment process.
- Interactive Light/Dark theme persistence, `localStorage` progress checklist, live search/filtering, Q&A accordions, and client-side Java syntax highlighter.
- Pure-JDK unit and HTTP integration test suite (`TradingGuideTestSuite`), Maven project descriptor (`pom.xml`), and GitHub Actions CI & Release workflows.
