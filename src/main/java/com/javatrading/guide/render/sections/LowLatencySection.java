package com.javatrading.guide.render.sections;

import com.javatrading.guide.render.GuideSection;
import com.javatrading.guide.render.HtmlBuilder;

/**
 * Section 3: Low-Latency (Microseconds) and JVM Performance Tuning.
 */
public final class LowLatencySection implements GuideSection {

    @Override
    public String id() {
        return "sec-3";
    }

    @Override
    public String navLabel() {
        return "3. Low-Latency (µs) i JVM";
    }

    @Override
    public void render(HtmlBuilder html) {
        html.raw("<section class='guide-section' id='sec-3'>\n");
        html.sectionHeader("Sekcja 3 · Low-Latency & JVM", "3. Low-Latency (mikrosekundy) i wydajność JVM",
                "Minimalizacja alokacji (zero-allocation hot path), tuning GC, Time-To-Safepoint, lokalność pamięci cache oraz profesjonalne profilowanie.");

        html.topicStart("s3-tail", "beginner senior", "Podstawy → Senior", "3.1 Przepustowość vs Opóźnienie, Tail Latency (p99.9) i skala czasów");
        html.raw("<div class='callout callout-beginner'><span class='callout-title'>Od podstaw: Dlaczego średnia kłamie?</span>"
                + "Wyobraź sobie system z 999 zleceniami w 4 µs i 1 zleceniem w 40 000 µs (pauza GC 40 ms). Średnia wygląda świetnie (~44 µs), ale tym jednym opóźnionym zleceniem był akurat duży ruch na EUR/USD i bank stracił pieniądze na poślizgu cenowym (<em>adverse selection</em>). Dlatego w tradingu mierzymy <strong>percentyle ogonowe: p99, p99.9 i p99.99</strong> (np. za pomocą <code>HdrHistogram</code>), wystrzegając się błędu <em>Coordinated Omission</em> (pomiaru bez czasu oczekiwania w kolejce).</div>\n");
        html.raw("<div class='table-wrap'><table><thead><tr><th>Operacja sprzętowa / JVM</th><th>Typowy czas</th><th>Znaczenie dla architekta Java</th></tr></thead><tbody>\n");
        html.raw("<tr><td>Dostęp do L1 Cache / rejestru CPU</td><td>~0.5 – 1 ns</td><td>Cel dla gorących danych pętli (prymitywy, liniowe tablice).</td></tr>\n");
        html.raw("<tr><td>Dostęp do L2 / L3 Cache</td><td>~4 ns / ~15 ns</td><td>Skutek większych struktur; utrzymuj hot-set w L1/L2.</td></tr>\n");
        html.raw("<tr><td>Pobranie z RAM (Cache Miss)</td><td>~80 – 100 ns</td><td>100× wolniej niż L1 — stąd unikanie <code>LinkedList</code> i wskaźników.</td></tr>\n");
        html.raw("<tr><td>Context Switch wątku / Syscall</td><td>~2 – 10 µs</td><td>Tyle kosztuje blokada <code>synchronized</code> z parkowaniem lub <code>System.out.println</code>!</td></tr>\n");
        html.raw("<tr><td>Sieć LAN / Data Center (Solarflare / kernel bypass)</td><td>~2 – 30 µs</td><td>Cały kod Java (tick → zlecenie) musi zmieścić się w ~1–15 µs!</td></tr>\n");
        html.raw("<tr><td>Pauza Stop-The-World GC (G1 / Parallel)</td><td>1 – 100 ms</td><td>10 ms = 10 000 µs — katastrofa w trakcie otwarcia giełdy!</td></tr>\n");
        html.raw("</tbody></table></div>\n");
        html.topicEnd();

        html.topicStart("s3-zeroalloc", "senior", "Poziom Senior", "3.2 Zero-Allocation Hot Path: TLAB, Escape Analysis, Flyweight i Off-Heap");
        html.raw("<ul>\n");
        html.raw("  <li><strong>Jak działa alokacja w JVM:</strong> Każdy wątek ma swój <strong>TLAB</strong> (Thread-Local Allocation Buffer) w Eden Space, dzięki czemu <code>new</code> to zaledwie przesunięcie wskaźnika (<em>bump-the-pointer</em>). Alokacja sama w sobie jest szybka (~kilka ns), ale <strong>wypełnienie Edenu wywołuje Minor GC</strong>, a obiekty przeżywające chwilowy skok ruchu trafiają do Old Gen i wywołują kosztowne czyszczenie!</li>\n");
        html.raw("  <li><strong>Escape Analysis &amp; Scalar Replacement:</strong> Kompilator JIT C2 może rozłożyć mały obiekt lokalny na prymitywy w rejestrach CPU (zero alokacji), ale <em>tylko jeśli</em> referencja nie „ucieka” poza metodę i metoda jest dobrze zinlinowana. Nie polegaj ślepo na Escape Analysis na ścieżce krytycznej — sprawdzaj profile alokacji.</li>\n");
        html.raw("  <li><strong>Praktyki Zero-Allocation:</strong>\n"
                + "    <ul>\n"
                + "      <li>Zamiast <code>new Quote(...)</code> dla każdego ticku używaj wzorca <strong>Flyweight</strong> (jeden mutowalny obiekt nad <code>ByteBuffer</code> lub tablicą) albo pre-alokowanej puli obiektów (<em>Object Pool</em>).</li>\n"
                + "      <li>Unikaj <code>Stream</code>, lambd przechwytujących zmienne, <code>String.format()</code>, autoboxingu oraz pętli <code>for-each</code> po kolekcjach tworzących <code>Iterator</code>.</li>\n"
                + "      <li><strong>Off-Heap (<code>ByteBuffer.allocateDirect</code> / FFM API <code>MemorySegment</code>):</strong> dane poza zasięgiem Garbage Collectora — idealne do dużych buforów market data i IPC.</li>\n"
                + "    </ul>\n"
                + "  </li>\n");
        html.raw("</ul>\n");
        html.topicEnd();

        html.topicStart("s3-gc-cache", "senior", "Poziom Senior", "3.3 GC Tuning, Time-To-Safepoint (TTSP) i Cache Locality");
        html.raw("<p>Wybór i konfiguracja Garbage Collectora zależy od profilu aplikacji tradingowej:</p>\n");
        html.raw("<ul>\n");
        html.raw("  <li><strong>Generational ZGC (<code>-XX:+UseZGC -XX:+ZGenerational</code>, JDK 21+):</strong> pauzy poniżej 100–500 µs niezależnie od rozmiaru sterty, świetne dla OMS / Risk Engine, gdzie nie da się całkowicie wyeliminować alokacji. Koszt: ~5–15% narzutu CPU na bariery odczytu/zapisu.</li>\n");
        html.raw("  <li><strong>G1GC:</strong> dobry domyślny wybór dla serwisów średniej latencji (<code>-XX:MaxGCPauseMillis=10</code>), ale podatny na skoki przy promocji do Old Gen i Mixed GC.</li>\n");
        html.raw("  <li><strong>EpsilonGC (<code>-XX:+UnlockExperimentalVMOptions -XX:+UseEpsilonGC</code>):</strong> kolektor „nic nie robiący” — ZERO pauz GC! Stosowany w komponentach napisanych w 100% zero-allocation.</li>\n");
        html.raw("  <li><strong>Obowiązkowe flagi produkcyjne low-latency:</strong> <code>-Xms16g -Xmx16g</code> (brak dynamicznego rozszerzania sterty), <code>-XX:+AlwaysPreTouch</code> (OS od razu rezerwuje fizyczne strony RAM przy starcie — brak <em>page faults</em> w trakcie dnia!), wyłączenie swapu na hoście Linux.</li>\n");
        html.raw("  <li><strong>Time-To-Safepoint (TTSP):</strong> zanim GC zatrzyma JVM, wszystkie wątki muszą dojść do <em>safepointu</em>. Długa pętla bez safepoint poll potrafi zablokować cały proces na dziesiątki milisekund!</li>\n");
        html.raw("</ul>\n");
        html.topicEnd();

        html.topicStart("s3-prof-code", "senior code", "Poziom Senior · Kod Java", "3.4 Profilowanie (async-profiler, JFR, JMH) i przykład Flyweight Zero-Allocation");
        html.raw("<div class='callout callout-warn'><span class='callout-title'>Pułapka na rozmowach: Safepoint Bias w profilerach</span>"
                + "Klasyczny sampling oparty o <code>jstack</code> zbiera stosy tylko w safepointach — przez co wskazuje błędne metody jako gorące (<em>Safepoint Bias</em>). Na rozmowie wskaż <strong><code>async-profiler</code></strong> (łączy <code>AsyncGetCallTrace</code> + Linux <code>perf_events</code>), a w produkcji lekki <strong>JFR (Java Flight Recorder)</strong>. Do mikrobenchmarków zawsze używaj <strong>JMH</strong> (rozgrzewka JIT C1/C2, <code>Blackhole</code> przeciwko Dead Code Elimination).</div>\n");

        html.javaCodeBlock("code-s3-flyweight", "ZeroAllocTickParser.java — Wzorzec Flyweight nad ByteBuffer (zero obiektów na stercie)",
                "import java.nio.ByteBuffer;\n"
                + "import java.nio.ByteOrder;\n\n"
                + "public final class ZeroAllocTickParser {\n"
                + "    public static final class TickFlyweight {\n"
                + "        private ByteBuffer buffer;\n"
                + "        private int offset;\n\n"
                + "        public void wrap(ByteBuffer buffer, int offset) {\n"
                + "            this.buffer = buffer;\n"
                + "            this.offset = offset;\n"
                + "        }\n\n"
                + "        public int instrumentId() { return buffer.getInt(offset); }\n"
                + "        public long bidTicks()    { return buffer.getLong(offset + 4); }\n"
                + "        public long askTicks()    { return buffer.getLong(offset + 12); }\n"
                + "        public long seqNum()      { return buffer.getLong(offset + 20); }\n"
                + "        public long spreadTicks() { return askTicks() - bidTicks(); }\n"
                + "    }\n\n"
                + "    public static void main(String[] args) {\n"
                + "        ByteBuffer directBuf = ByteBuffer.allocateDirect(28).order(ByteOrder.LITTLE_ENDIAN);\n"
                + "        directBuf.putInt(0, 1042);\n"
                + "        directBuf.putLong(4, 108_450L);\n"
                + "        directBuf.putLong(12, 108_453L);\n"
                + "        directBuf.putLong(20, 9_000_001L);\n\n"
                + "        TickFlyweight tick = new TickFlyweight();\n"
                + "        tick.wrap(directBuf, 0);\n"
                + "        System.out.printf(\"Instr=%d Bid=%d Ask=%d Spread=%d Seq=%d%n\",\n"
                + "                tick.instrumentId(), tick.bidTicks(), tick.askTicks(), tick.spreadTicks(), tick.seqNum());\n"
                + "    }\n"
                + "}\n");
        html.topicEnd();

        html.topicStart("s3-qa", "qa senior", "Pytania rekrutacyjne · Sekcja 3", "3.5 Pytania z rozmów: Low-Latency i JVM");
        html.raw("<div class='qa-group'>\n");
        html.questionAccordion("q3-1", "[Senior Case Study] O 15:30 czasu PL (otwarcie giełdy w NY) latencja p99.9 rośnie z 12 µs do 35 ms. Jak diagnozujesz problem?",
                "<p>Krok po kroku: (1) Sprawdzam logi GC i safepointów (<code>-Xlog:gc*,safepoint</code>) — czy rośnie TTSP, czy wystąpił STW/Mixed GC lub brak pamięci w Edenie przy skoku wolumenu. (2) Uruchamiam <code>async-profiler</code> (tryb <code>wall</code>, <code>cpu</code>, <code>alloc</code>) oraz analizuję JFR pod kątem blokad wątków (<code>JavaMonitorEnter</code>), alokacji lub page faultów. (3) Sprawdzam metryki OS: context switches (<code>vmstat</code>/<code>pidstat</code>), przypięcie wątków (CPU pinning / <code>taskset</code> / <code>isolcpus</code>), czy nie wystąpiło przepełnienie bufora sieciowego lub <code>HashMap.resize()</code>.</p>");
        html.questionAccordion("q3-2", "[JVM Internals] Co daje -Xms == -Xmx oraz -XX:+AlwaysPreTouch?",
                "<p><code>-Xms == -Xmx</code> zapobiega dynamicznemu powiększaniu i kurczeniu sterty przez JVM w czasie działania, co wywołuje pauzy. <code>-XX:+AlwaysPreTouch</code> wymusza na jądrze Linux fizyczne przypisanie i wyzerowanie stron pamięci RAM już podczas startu procesu (zamiast leniwej alokacji <em>minor page faults</em> przy pierwszym zapisie podczas sesji giełdowej).</p>");
        html.questionAccordion("q3-3", "[Benchmarking] Dlaczego własna pętla z System.nanoTime() w main() daje fałszywe wyniki wydajności?",
                "<p>Po pierwsze, kod na początku działa w interpreterze i kompilatorze C1, zanim JIT C2 dokona optymalizacji i inliningu (brak <em>warmup</em>). Po drugie, jeśli wynik obliczeń nie jest użyty, JIT zastosuje <em>Dead Code Elimination</em> i wyrzuci całą pętlę! Po trzecie, brak izolacji od GC i zmian częstotliwości CPU. Dlatego używa się <strong>JMH</strong> z <code>@Warmup</code>, <code>@Measurement</code>, <code>@Fork</code> i <code>Blackhole.consume()</code>.</p>");
        html.questionAccordion("q3-4", "[Memory] Jaka jest różnica między AoS (Array of Structures) a SoA (Structure of Arrays) w kontekście Cache Locality?",
                "<p>W <strong>AoS</strong> mamy tablicę obiektów <code>Tick[]</code>, gdzie w pamięci (a w Javie jeszcze za wskaźnikiem!) leżą kolejno wszystkie pola jednego ticku, mimo że pętla potrzebuje tylko ceny <code>bid</code> — marnujemy cenną szerokość linii cache 64B na nieużywane pola. W <strong>SoA</strong> mamy osobne prymitywne tablice <code>long[] bids</code>, <code>long[] asks</code>, więc pojedyncza linia cache ładuje aż 8 kolejnych cen <code>bid</code> naraz, maksymalizując trafienia L1 i wektoryzację SIMD.</p>");
        html.raw("</div>\n");
        html.topicEnd();
        html.raw("</section>\n");
    }
}
