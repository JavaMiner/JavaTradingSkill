package com.javatrading.guide.render.sections;

import com.javatrading.guide.render.GuideSection;
import com.javatrading.guide.render.HtmlBuilder;

/**
 * Section 6: Vistulo Recruitment Process, Mock Coding Exercise, and Study Plan.
 */
public final class RecruitmentSection implements GuideSection {

    @Override
    public String id() {
        return "sec-6";
    }

    @Override
    public String navLabel() {
        return "6. Proces rekrutacji";
    }

    @Override
    public void render(HtmlBuilder html) {
        html.raw("<section class='guide-section' id='sec-6'>\n");
        html.sectionHeader("Sekcja 6 · Strategia Rekrutacyjna", "6. Proces rekrutacji w Vistulo (N. American Bank) i Mock Exercise",
                "Jak przejść pytania pisemne, krótkie zadanie programistyczne oraz 3 rozmowy techniczne z przyszłym zespołem.");

        html.topicStart("s6-stages", "beginner senior", "Proces Rekrutacji", "6.1 Mapa 5 etapów z oferty Vistulo — czego oczekiwać na każdym kroku");
        html.raw("<div class='table-wrap'><table><thead><tr><th>Etap</th><th>Format z oferty</th><th>Na co szczególnie zwracać uwagę</th></tr></thead><tbody>\n");
        html.raw("<tr><td><strong>1. CV &amp; Screening</strong></td><td>Złożenie CV (100% remote PL/RO)</td><td>Podkreśl <strong>Core Java</strong>, współbieżność, profilowanie, brak uzależnienia od Springa oraz gotowość do <strong>6h overlapu z US Eastern</strong> (ok. 14:00–20:00 lub 15:00–21:00 PL).</td></tr>\n");
        html.raw("<tr><td><strong>2. Written Screen + Short Coding</strong></td><td>Pytania pisemne + krótkie zadanie we własnym tempie (brak wielodniowych projektów domowych!)</td><td>Odpowiadaj zwięźle i technicznie po angielsku (B2+). W zadaniu koduj w czystej Javie (zero zbędnych bibliotek), zadbaj o złożoność, brak wyścigów, walidację i testy jednostkowe.</td></tr>\n");
        html.raw("<tr><td><strong>3. Technical Screen</strong></td><td>Rozmowa wstępna techniczna (~30–45 min)</td><td>Szybka weryfikacja fundamentów: <code>HashMap</code>, <code>volatile/synchronized</code>, złożoność, podstawy kolejek oraz workflow zlecenia front-office.</td></tr>\n");
        html.raw("<tr><td><strong>4. Three Technical Interviews</strong></td><td>3 osobne rozmowy z przyszłym zespołem</td><td>(A) Algorytmy, Struktury Danych &amp; Live Coding; (B) Multi-threading, JMM &amp; Low-Latency JVM Debugging; (C) Architektura systemów tradingowych (OMS, SOR, Market Data, komunikacja z traderami).</td></tr>\n");
        html.raw("<tr><td><strong>5. Background Check</strong></td><td>Standardowa weryfikacja bankowa</td><td>Zgodność dat zatrudnienia, wykształcenia oraz referencji z ostatnich lat pracy.</td></tr>\n");
        html.raw("</tbody></table></div>\n");
        html.topicEnd();

        html.topicStart("s6-mock-exercise", "senior code", "Zadanie Programistyczne · Kod Java", "6.2 Przykładowe zadanie z etapu 2/4: Sliding-Window VWAP Calculator");
        html.raw("<div class='callout callout-senior'><span class='callout-title'>Typowe polecenie na krótkie zadanie koderskie</span>"
                + "<em>„Zaimplementuj w czystej Javie (bez zewnętrznych bibliotek) komponent obliczający bieżący <strong>VWAP (Volume-Weighted Average Price)</strong> z ostatnich <code>N</code> sekund (sliding window) dla wielu symboli w systemie wielowątkowym, minimalizując alokacje i dbając o precyzję finansową.”</em></div>\n");

        html.javaCodeBlock("code-s6-vwap", "SlidingWindowVwapCalculator.java — Czyste rozwiązanie z kubełkami czasowymi (Ring Buckets)",
                "import java.util.concurrent.ConcurrentHashMap;\n\n"
                + "public final class SlidingWindowVwapCalculator {\n\n"
                + "    private static final class SymbolWindow {\n"
                + "        private final int windowSeconds;\n"
                + "        private final long[] bucketSecond;\n"
                + "        private final long[] bucketNotional;\n"
                + "        private final long[] bucketVolume;\n\n"
                + "        SymbolWindow(int windowSeconds) {\n"
                + "            this.windowSeconds = windowSeconds;\n"
                + "            this.bucketSecond = new long[windowSeconds];\n"
                + "            this.bucketNotional = new long[windowSeconds];\n"
                + "            this.bucketVolume = new long[windowSeconds];\n"
                + "        }\n\n"
                + "        synchronized void recordTrade(long epochSecond, long priceTicks, long qty) {\n"
                + "            int idx = (int) (epochSecond % windowSeconds);\n"
                + "            if (bucketSecond[idx] != epochSecond) {\n"
                + "                bucketSecond[idx] = epochSecond;\n"
                + "                bucketNotional[idx] = 0L;\n"
                + "                bucketVolume[idx] = 0L;\n"
                + "            }\n"
                + "            bucketNotional[idx] += priceTicks * qty;\n"
                + "            bucketVolume[idx] += qty;\n"
                + "        }\n\n"
                + "        synchronized double getVwapTicks(long nowEpochSecond) {\n"
                + "            long totalNotional = 0L;\n"
                + "            long totalVolume = 0L;\n"
                + "            long cutoff = nowEpochSecond - windowSeconds;\n"
                + "            for (int i = 0; i < windowSeconds; i++) {\n"
                + "                if (bucketSecond[i] > cutoff && bucketSecond[i] <= nowEpochSecond) {\n"
                + "                    totalNotional += bucketNotional[i];\n"
                + "                    totalVolume += bucketVolume[i];\n"
                + "                }\n"
                + "            }\n"
                + "            return totalVolume == 0L ? 0.0 : (double) totalNotional / totalVolume;\n"
                + "        }\n"
                + "    }\n\n"
                + "    private final int windowSeconds;\n"
                + "    private final ConcurrentHashMap<String, SymbolWindow> windows = new ConcurrentHashMap<>();\n\n"
                + "    public SlidingWindowVwapCalculator(int windowSeconds) {\n"
                + "        if (windowSeconds <= 0) throw new IllegalArgumentException(\"Okno musi być > 0\");\n"
                + "        this.windowSeconds = windowSeconds;\n"
                + "    }\n\n"
                + "    public void onTrade(String symbol, long epochSecond, long priceTicks, long qty) {\n"
                + "        if (qty <= 0 || priceTicks <= 0) throw new IllegalArgumentException(\"Niepoprawna cena lub ilość\");\n"
                + "        SymbolWindow w = windows.computeIfAbsent(symbol, k -> new SymbolWindow(windowSeconds));\n"
                + "        w.recordTrade(epochSecond, priceTicks, qty);\n"
                + "    }\n\n"
                + "    public double currentVwapTicks(String symbol, long nowEpochSecond) {\n"
                + "        SymbolWindow w = windows.get(symbol);\n"
                + "        return (w == null) ? 0.0 : w.getVwapTicks(nowEpochSecond);\n"
                + "    }\n"
                + "}\n");
        html.topicEnd();

        html.topicStart("s6-english-plan", "beginner senior", "Angielski B2+ · Plan nauki", "6.3 Słowniczek EN→PL na rozmowę + 14-dniowy plan przygotowań");
        html.raw("<div class='table-wrap'><table><thead><tr><th>Termin (EN)</th><th>Znaczenie i jak użyć na rozmowie</th></tr></thead><tbody>\n");
        html.raw("<tr><td><strong>Tail latency (p99.9)</strong></td><td>Opóźnienie najwolniejszych 0.1% żądań — kluczowa metryka stabilności w tradingu.</td></tr>\n");
        html.raw("<tr><td><strong>Backpressure</strong></td><td>Mechanizm zwalniania lub odrzucania nadmiaru danych, gdy konsument nie nadąża za producentem.</td></tr>\n");
        html.raw("<tr><td><strong>Mechanical sympathy</strong></td><td>Projektowanie kodu Java ze świadomością pracy sprzętu (linie cache CPU, branch predictor, NUMA).</td></tr>\n");
        html.raw("<tr><td><strong>Fat-finger check</strong></td><td>Walidacja pre-trade chroniąca przed pomyłkowym wysłaniem gigantycznego zlecenia przez tradera.</td></tr>\n");
        html.raw("<tr><td><strong>Adverse selection</strong></td><td>Sytuacja, gdy Twój przestarzały kurs (stale quote) zostaje trafiony przez szybszego gracza, co generuje stratę.</td></tr>\n");
        html.raw("<tr><td><strong>Order Ack / Partial Fill / Bust</strong></td><td>Potwierdzenie przyjęcia zlecenia / częściowe wykonanie / anulowanie zawartej transakcji przez giełdę.</td></tr>\n");
        html.raw("<tr><td><strong>Drop Copy</strong></td><td>Niezależny kanał raportowania transakcji w czasie rzeczywistym dla systemów ryzyka i rozliczeń.</td></tr>\n");
        html.raw("</tbody></table></div>\n");
        html.raw("<div class='callout callout-beginner'><span class='callout-title'>14-dniowy sprint przygotowawczy</span>"
                + "<strong>Dni 1–4:</strong> JCF pod maską (<code>HashMap</code>, <code>TreeMap</code>, <code>ArrayDeque</code>, Open Addressing), implementacja własnego Order Booka i LRU Cache.<br>"
                + "<strong>Dni 5–7:</strong> JMM, <code>volatile</code>/<code>VarHandle</code>, <code>ConcurrentHashMap</code>, SPSC RingBuffer, False Sharing.<br>"
                + "<strong>Dni 8–10:</strong> GC (ZGC, G1, Epsilon), Safepoints, Flyweight zero-allocation, analiza plików z <code>async-profiler</code> i JFR.<br>"
                + "<strong>Dni 11–14:</strong> Cykl życia zlecenia OMS (wyścig Cancel/Fill), podstawy FIX, SOR/TWAP/VWAP, Market Data A/B + 2 próbne sesje po angielsku na głos!</div>\n");
        html.topicEnd();
        html.raw("</section>\n");
    }
}
