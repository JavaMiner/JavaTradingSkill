# Contributing

Contributions that improve technical depth, code clarity, test coverage, or accessibility are welcome.

## Engineering Standards

1. **Zero External Runtime Dependencies**: Production code must rely exclusively on the standard JDK (`java.*`, `com.sun.net.httpserver.*`) targeting Java 8+ bytecode so every active Java LTS (8, 11, 17, 21, 25) is supported.
2. **Strict Compiler Hygiene**: All code must compile cleanly under `-encoding UTF-8 -Xlint:all -Werror` targeting Java 8.
3. **UTF-8 Everywhere**: Keep all source files, HTTP headers (`charset=UTF-8`), HTML `<meta charset='UTF-8'>`, and `StandardCharsets.UTF_8` byte conversions consistent.
4. **Testing**: Update or add test cases in `src/test/java/com/javatrading/guide/TradingGuideTestSuite.java` and verify `java -ea` passes before opening a pull request.
5. **Documentation**: Repository documentation, Javadocs, and commit messages should be written in English following Conventional Commits.

## Submitting a Pull Request

1. Fork the repository and create a feature branch from `main`.
2. Run the full compile, test, and `--export` checks locally.
3. Open a pull request against `main` with a clear summary of changes.
