# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.1.0] - 2027-01-01

### Added
- Full compatibility across **all active Java LTS releases: 8, 11, 17, 21, and 25**.
- New guide section **1.4 Ewolucja wszystkich wersji Java LTS (8 → 11 → 17 → 21 → 25) w Trading Systems** in the interactive curriculum.
- CI matrix across JDK 8, 11, 17, 21, and 25 with strict `-Xlint:all -Werror`.

### Changed
- `TradingGuideTestSuite` migrated to pure Java 8+ APIs (`HttpURLConnection`, `Files.readAllBytes`) so unit and HTTP integration tests run on JDK 8 through JDK 25.
- `pom.xml` now targets `maven.compiler.release=8`; the Release workflow builds and publishes artifacts on JDK 25 LTS.

## [1.0.0] - 2026-12-13

### Added
- Modular pure-JDK 8+ architecture under `com.javatrading.guide` with zero external runtime dependencies, verified across all Java LTS releases (8, 11, 17, 21, 25).
- Design patterns: Builder (`ServerConfig`, `HtmlBuilder`), Strategy (`RouteHandler`, `GuideSection`), Decorator (`SafeHttpHandler`), Front Controller (`HttpRequestRouter`), Template Method (`HtmlDocumentAssembler`), Registry (`GuideSectionRegistry`), and Facade (`GuideHttpServer`).
- Embedded `HttpServer` with automatic port fallback, UTF-8 enforcement across all HTTP/HTML layers, `/health`, `/download`, and `/favicon.svg` endpoints, plus CLI `--export` offline HTML generation.
- Responsive educational guide covering Core Java & data structures, Multi-threading & JMM, Low-Latency JVM tuning, Front-Office trading systems (Equities, FX, OMS, SOR), Market Data / TSDB / Pricing, and the Vistulo recruitment process.
- Interactive Light/Dark theme persistence, `localStorage` progress checklist, live search/filtering, Q&A accordions, and client-side Java syntax highlighter.
- Pure-JDK unit and HTTP integration test suite (`TradingGuideTestSuite`), Maven project descriptor (`pom.xml`), and GitHub Actions CI & Release workflows.

[1.1.0]: https://github.com/JavaMiner/JavaTradingSkill/compare/v1.0.0...v1.1.0
[1.0.0]: https://github.com/JavaMiner/JavaTradingSkill/releases/tag/v1.0.0
