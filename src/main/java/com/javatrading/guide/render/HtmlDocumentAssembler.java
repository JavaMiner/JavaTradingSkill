package com.javatrading.guide.render;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

/**
 * Template Method assembler that composes the full standalone UTF-8 HTML guide
 * from modular {@link GuideSection} components.
 */
public final class HtmlDocumentAssembler {

    private static final int INITIAL_CAPACITY = 160_000;

    private final GuideSectionRegistry registry;

    public HtmlDocumentAssembler(GuideSectionRegistry registry) {
        this.registry = Objects.requireNonNull(registry, "registry must not be null");
    }

    /**
     * Assembles the complete standalone UTF-8 HTML document from all registered sections.
     *
     * @return the full HTML document as a string
     */
    public String assembleHtml() {
        HtmlBuilder html = new HtmlBuilder(INITIAL_CAPACITY);
        html.raw("<!DOCTYPE html>\n<html lang='pl'>\n");
        appendHead(html);
        html.raw("<body>\n");
        appendTopBarAndDrawer(html);
        html.raw("<div class='app-shell'>\n");
        appendSidebar(html, registry.sections());
        html.raw("<main class='main-content' id='mainContent'>\n");
        appendHeroAndToolbar(html);
        for (GuideSection section : registry.sections()) {
            section.render(html);
        }
        appendChecklistAndFooter(html);
        html.raw("</main>\n</div>\n");
        html.raw("<button class='back-to-top' id='backToTop' type='button' aria-label='Wróć na górę' "
                + "title='Wróć na górę'>↑</button>\n");
        HtmlStylesAndScripts.appendScripts(html);
        html.raw("</body>\n</html>\n");
        return html.toString();
    }

    /**
     * Assembles the HTML document and encodes it as UTF-8 bytes ready for HTTP serving or file export.
     *
     * @return the full HTML document encoded in UTF-8
     */
    public byte[] assembleUtf8Bytes() {
        return assembleHtml().getBytes(StandardCharsets.UTF_8);
    }

    private static void appendHead(HtmlBuilder html) {
        html.raw("<head>\n");
        html.raw("  <meta charset='UTF-8'>\n");
        html.raw("  <meta name='viewport' content='width=device-width, initial-scale=1.0, viewport-fit=cover'>\n");
        html.raw("  <meta name='color-scheme' content='light dark'>\n");
        html.raw("  <title>Senior Java Engineer (Trading Systems) – Przewodnik Rekrutacyjny | Vistulo</title>\n");
        html.raw("  <link rel='icon' type='image/svg+xml' href='/favicon.svg'>\n");
        html.raw("  <script>\n");
        html.raw("    (function() {\n");
        html.raw("      try {\n");
        html.raw("        var saved = localStorage.getItem('trading_guide_theme');\n");
        html.raw("        var prefersDark = window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches;\n");
        html.raw("        var theme = saved ? saved : (prefersDark ? 'dark' : 'light');\n");
        html.raw("        document.documentElement.setAttribute('data-theme', theme);\n");
        html.raw("      } catch (e) {\n");
        html.raw("        document.documentElement.setAttribute('data-theme', 'light');\n");
        html.raw("      }\n");
        html.raw("    })();\n");
        html.raw("  </script>\n");
        html.raw("  <style>\n");
        HtmlStylesAndScripts.appendCss(html);
        html.raw("  </style>\n");
        html.raw("</head>\n");
    }

    private static void appendTopBarAndDrawer(HtmlBuilder html) {
        html.raw("<header class='topbar'>\n");
        html.raw("  <div class='topbar-inner'>\n");
        html.raw("    <div class='brand'>\n");
        html.raw("      <button class='btn btn-icon menu-btn' id='menuToggleBtn' type='button' aria-label='Otwórz spis treści'>☰</button>\n");
        html.raw("      <div class='brand-badge'>JVM</div>\n");
        html.raw("      <div style='min-width:0'>\n");
        html.raw("        <div class='brand-title'>Java Trading Systems · Przewodnik</div>\n");
        html.raw("        <div class='brand-sub'>Vistulo (N. American Bank) · Core Java · Low-Latency</div>\n");
        html.raw("      </div>\n");
        html.raw("    </div>\n");
        html.raw("    <div class='topbar-actions'>\n");
        html.raw("      <a class='btn' href='/download' title='Pobierz jako samodzielny plik HTML offline'>⬇ <span class='hide-mobile'>Offline HTML</span></a>\n");
        html.raw("      <button class='btn' id='themeToggleBtn' type='button' aria-label='Przełącz motyw dzienny lub nocny'>"
                + "<span id='themeIcon'>🌙</span> <span class='hide-mobile' id='themeLabel'>Tryb nocny</span></button>\n");
        html.raw("    </div>\n");
        html.raw("  </div>\n");
        html.raw("</header>\n");
        html.raw("<div class='drawer-backdrop' id='drawerBackdrop'></div>\n");
    }

    private static void appendSidebar(HtmlBuilder html, List<GuideSection> sections) {
        html.raw("<aside class='sidebar' id='sidebar' aria-label='Spis treści'>\n");
        html.raw("  <div class='sidebar-head'>\n");
        html.raw("    <strong>Spis treści</strong>\n");
        html.raw("    <button class='btn btn-icon sidebar-close-btn' id='sidebarCloseBtn' type='button' aria-label='Zamknij spis treści'>✕</button>\n");
        html.raw("  </div>\n");
        html.raw("  <ul class='toc-list' id='tocList'>\n");
        boolean first = true;
        for (GuideSection sec : sections) {
            String activeClass = first ? " active" : "";
            first = false;
            html.raw("    <li><a class='toc-link")
                    .raw(activeClass)
                    .raw("' href='#")
                    .escaped(sec.id())
                    .raw("' data-sec='")
                    .escaped(sec.id())
                    .raw("'><span>")
                    .escaped(sec.navLabel())
                    .raw("</span><span class='toc-pct' data-sec-pct='")
                    .escaped(sec.id())
                    .raw("'>0%</span></a></li>\n");
        }
        html.raw("    <li><a class='toc-link' href='#sec-checklist' data-sec='sec-checklist'><span>✓ Checklista zbiorcza</span><span class='toc-pct' id='sidebarTotalPct'>0%</span></a></li>\n");
        html.raw("  </ul>\n");
        html.raw("  <div class='callout' style='margin-top:1rem;font-size:0.82rem;'>\n");
        html.raw("    <span class='callout-title'>Wskazówka rekrutacyjna</span>\n");
        html.raw("    Ta rola stawia na <strong>Core Java „under the hood”</strong> bez ciężkich frameworków (Springa). "
                + "Podczas nauki analizuj alokacje pamięci, złożoność i zachowanie wątków.\n");
        html.raw("  </div>\n");
        html.raw("</aside>\n");
    }

    private static void appendHeroAndToolbar(HtmlBuilder html) {
        html.raw("<section class='hero'>\n");
        html.raw("  <div class='hero-eyebrow'>\n");
        html.raw("    <span class='pill pill-accent'>Senior Java Engineer (Trading Systems)</span>\n");
        html.raw("    <span class='pill pill-primary'>Vistulo · Major N. American Bank</span>\n");
        html.raw("    <span class='pill pill-warn'>100% Remote · US Eastern 6h overlap</span>\n");
        html.raw("  </div>\n");
        html.raw("  <h1>Kompletny przewodnik od podstaw do poziomu Senior Low-Latency</h1>\n");
        html.raw("  <p class='hero-lead'>Interaktywne kompendium stworzone dokładnie pod wymagania oferty Vistulo (Equities, FX, Options, OMS, Order Routing, mikrosekundy). "
                + "Każdy moduł prowadzi Cię od intuicji podstawowej aż po głęboką wiedzę inżynierską, przykłady w czystej Javie oraz pytania z rozmów.</p>\n");
        html.raw("  <div class='stats-grid'>\n");
        html.raw("    <div class='stat-box'><div class='stat-label'>Stawka w ofercie</div><div class='stat-val'>270–300 PLN/h + VAT</div></div>\n");
        html.raw("    <div class='stat-box'><div class='stat-label'>Cel latencji</div><div class='stat-val'>Mikrosekundy (µs)</div></div>\n");
        html.raw("    <div class='stat-box'><div class='stat-label'>Stos technologiczny</div><div class='stat-val'>Core Java (no heavy frameworks)</div></div>\n");
        html.raw("    <div class='stat-box'><div class='stat-label'>Etapy rozmów</div><div class='stat-val'>Written + Code + 3× Tech</div></div>\n");
        html.raw("  </div>\n");
        html.raw("  <div class='progress-card'>\n");
        html.raw("    <div class='progress-head'>\n");
        html.raw("      <span>Twój postęp przygotowań</span>\n");
        html.raw("      <span id='globalProgressText'>0 / 0 tematów (0%)</span>\n");
        html.raw("    </div>\n");
        html.raw("    <div class='progress-track'><div class='progress-fill' id='globalProgressFill'></div></div>\n");
        html.raw("  </div>\n");
        html.raw("</section>\n");

        html.raw("<div class='toolbar' role='search'>\n");
        html.raw("  <div class='search-row'>\n");
        html.raw("    <input class='search-input' id='searchInput' type='search' placeholder='Szukaj tematu, klasy Java lub pojęcia (np. False Sharing, FIX, ZGC, OMS, TreeMap)...' "
                + "aria-label='Wyszukaj zagadnienie'>\n");
        html.raw("    <button class='btn' id='clearSearchBtn' type='button'>Wyczyść</button>\n");
        html.raw("    <button class='btn' id='expandAllQaBtn' type='button'>Rozwiń Q&amp;A</button>\n");
        html.raw("  </div>\n");
        html.raw("  <div class='filter-row' id='filterRow'>\n");
        html.raw("    <button class='filter-chip active' data-filter='all' type='button'>Wszystkie</button>\n");
        html.raw("    <button class='filter-chip' data-filter='beginner' type='button'>Od podstaw</button>\n");
        html.raw("    <button class='filter-chip' data-filter='senior' type='button'>Poziom Senior</button>\n");
        html.raw("    <button class='filter-chip' data-filter='code' type='button'>Z kodem Java</button>\n");
        html.raw("    <button class='filter-chip' data-filter='qa' type='button'>Pytania rekrutacyjne</button>\n");
        html.raw("    <button class='filter-chip' data-filter='todo' type='button'>Do przerobienia</button>\n");
        html.raw("  </div>\n");
        html.raw("  <div class='search-status' id='searchStatus'></div>\n");
        html.raw("</div>\n");
    }

    private static void appendChecklistAndFooter(HtmlBuilder html) {
        html.raw("<section class='guide-section' id='sec-checklist'>\n");
        html.sectionHeader("Podsumowanie", "✓ Checklista gotowości przed rozmową w Vistulo",
                "Wszystkie moduły w jednym miejscu — kliknij pozycję, aby zsynchronizować stan z powyższymi kartami (zapis automatyczny w przeglądarce).");
        html.raw("<div class='topic-card'>\n");
        html.raw("  <div style='display:flex;flex-wrap:wrap;gap:0.5rem;justify-content:space-between;align-items:center;margin-bottom:0.85rem;'>\n");
        html.raw("    <strong>Twoja checklista tematów:</strong>\n");
        html.raw("    <div style='display:flex;gap:0.5rem;flex-wrap:wrap;'>\n");
        html.raw("      <button class='btn' id='markAllDoneBtn' type='button'>Zaznacz wszystko</button>\n");
        html.raw("      <button class='btn' id='resetProgressBtn' type='button'>Resetuj postęp</button>\n");
        html.raw("    </div>\n");
        html.raw("  </div>\n");
        html.raw("  <div class='checklist-grid' id='summaryChecklistGrid'></div>\n");
        html.raw("</div>\n");
        html.raw("</section>\n");

        html.raw("<footer class='site-footer'>\n");
        html.raw("  Wygenerowano i zaserwowano w 100% w czystej Javie (UTF-8, <code>com.sun.net.httpserver.HttpServer</code>, zero zewnętrznych zależności). "
                + "Powodzenia na rozmowie w Vistulo!\n");
        html.raw("</footer>\n");
    }
}
