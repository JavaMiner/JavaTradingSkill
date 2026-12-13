package com.javatrading.guide.render.sections;

import com.javatrading.guide.render.GuideSection;
import com.javatrading.guide.render.HtmlBuilder;

/**
 * Section 5: Nice-to-Have Topics (Market Data, Time-Series DBs, Pricing Engines).
 */
public final class NiceToHaveSection implements GuideSection {

    @Override
    public String id() {
        return "sec-5";
    }

    @Override
    public String navLabel() {
        return "5. Market Data, TSDB, Pricing";
    }

    @Override
    public void render(HtmlBuilder html) {
        html.raw("<section class='guide-section' id='sec-5'>\n");
        html.sectionHeader("Sekcja 5 · Nice to Have", "5. Integracja Market Data, Bazy Time-Series i Pricing Engines",
                "Dodatkowe obszary z oferty Vistulo, które wyróżnią Cię na rozmowie: L1/L2/L3 Market Data, A/B Multicast, kdb+/QuestDB oraz silniki wyceny FX.");

        html.topicStart("s5-marketdata", "beginner senior", "Podstawy → Senior", "5.1 Integracja Market Data: L1/L2/L3, UDP Multicast (A/B) i Snapshot Sync");
        html.raw("<ul>\n");
        html.raw("  <li><strong>Poziomy danych rynkowych:</strong> <strong>L1</strong> (Top of Book: najlepszy Bid i Ask), <strong>L2</strong> (Market by Price: zagregowane poziomy cenowe), <strong>L3</strong> (Market by Order: każde pojedyncze zlecenie FIFO).</li>\n");
        html.raw("  <li><strong>Dlaczego UDP Multicast zamiast TCP?</strong> TCP powoduje <em>Head-of-Line Blocking</em> i nie skaluje się równomiernie do setek odbiorników. Giełdy wysyłają więc dane przez <strong>UDP Multicast</strong> jednocześnie na dwóch niezależnych liniach <strong>Feed A i Feed B</strong>.</li>\n");
        html.raw("  <li><strong>Arbitraż A/B i detekcja luk:</strong> Odbiornik śledzi <code>expectedSeq</code>. Pierwszy kanał wygrywa, duplikat jest ignorowany. Wykrycie <code>seq &gt; expectedSeq</code> oznacza lukę (gap) odzyskiwaną przez TCP Recovery.</li>\n");
        html.raw("  <li><strong>Synchronizacja Snapshot + Incremental:</strong> Buforuj przyrosty od <code>seq = X</code>, pobierz Snapshot na <code>lastSeq = Y</code>, a następnie nałóż wyłącznie komunikaty o <code>seq &gt; Y</code>.</li>\n");
        html.raw("  <li><strong>Conflation:</strong> łączenie pośrednich aktualizacji dla wolniejszych odbiorników UI, bez spowalniania silnika wyceny.</li>\n");
        html.raw("</ul>\n");
        html.topicEnd();

        html.topicStart("s5-tsdb", "beginner senior", "Podstawy → Senior", "5.2 Bazy Time-Series (TSDB): kdb+, QuestDB, TimescaleDB i Chronicle Queue");
        html.raw("<ul>\n");
        html.raw("  <li><strong>Skala i zapis kolumnowy:</strong> dane tickowe to miliony rekordów <em>append-only</em> dziennie. Kolumnowe TSDB kompresują timestampy (<em>Delta-of-Delta</em>) oraz ceny (<em>Gorilla XOR</em>).</li>\n");
        html.raw("  <li><strong><code>AS-OF JOIN</code>:</strong> „dla każdego zlecenia znajdź ostatni kurs rynkowy z czasem <code>&lt;= order.time</code>”. Natywna operacja w <strong>kdb+/q</strong> oraz <strong>QuestDB</strong> (napisanym w czystej Javie!).</li>\n");
        html.raw("  <li><strong>Chronicle Queue (Java IPC):</strong> pliki mapowane w pamięć (<code>mmap</code>) zapewniające IPC rzędu ~100 ns – 1 µs oraz deterministyczny replay sesji.</li>\n");
        html.raw("</ul>\n");
        html.topicEnd();

        html.topicStart("s5-pricing", "senior code", "Poziom Senior · Kod Java", "5.3 Pricing Engines i przykład arbitrażu A/B + FX Inventory Skewing");
        html.raw("<p><strong>Silnik wyceny FX:</strong> składa cenę z referencyjnego <em>Mid</em>, spreadu zależnego od wolumenu (<em>tiered pricing</em>), marży klienta oraz <strong>Inventory Skew</strong> (przesuwania Bid/Ask przy dużej pozycji netto banku, aby naturalnie przyciągać zlecenia domykające ryzyko).</p>\n");

        html.javaCodeBlock("code-s5-ab", "MarketDataArbitrator.java — Arbitraż kanałów A/B (deduplikacja i wykrywanie luk)",
                "public final class MarketDataArbitrator {\n"
                + "    private long nextExpectedSeq = 1L;\n\n"
                + "    public enum PacketStatus { ACCEPTED, DUPLICATE_IGNORED, GAP_DETECTED }\n\n"
                + "    public PacketStatus onPacket(char feedId, long seqNum) {\n"
                + "        if (seqNum < nextExpectedSeq) return PacketStatus.DUPLICATE_IGNORED;\n"
                + "        if (seqNum == nextExpectedSeq) {\n"
                + "            nextExpectedSeq++;\n"
                + "            return PacketStatus.ACCEPTED;\n"
                + "        }\n"
                + "        return PacketStatus.GAP_DETECTED;\n"
                + "    }\n\n"
                + "    public long getNextExpectedSeq() { return nextExpectedSeq; }\n"
                + "}\n");

        html.javaCodeBlock("code-s5-pricer", "FxInventoryPricer.java — Wycena Bid/Ask z uwzględnieniem pozycji (Inventory Skew)",
                "public final class FxInventoryPricer {\n"
                + "    public static final class Quote {\n"
                + "        public long bidPipettes;\n"
                + "        public long askPipettes;\n"
                + "    }\n\n"
                + "    public void price(long midPipettes, long baseHalfSpread,\n"
                + "                      long netPositionUnits, long maxPositionUnits,\n"
                + "                      long maxSkewPipettes, Quote outQuote) {\n"
                + "        double ratio = Math.max(-1.0, Math.min(1.0, (double) netPositionUnits / maxPositionUnits));\n"
                + "        long skew = Math.round(ratio * maxSkewPipettes);\n"
                + "        long skewedMid = midPipettes - skew;\n"
                + "        outQuote.bidPipettes = skewedMid - baseHalfSpread;\n"
                + "        outQuote.askPipettes = skewedMid + baseHalfSpread;\n"
                + "    }\n"
                + "}\n");
        html.topicEnd();

        html.topicStart("s5-qa", "qa senior", "Pytania rekrutacyjne · Sekcja 5", "5.4 Pytania z rozmów: Market Data, TSDB i Pricing");
        html.raw("<div class='qa-group'>\n");
        html.questionAccordion("q5-1", "[Market Data] Jak zsynchronizujesz Snapshot z kanałem Incremental, aby nie zgubić ani nie zdublować żadnego ticku?",
                "<p>Zaczynasz buforować kanał Incremental (np. od <code>seq=100</code>), następnie pobierasz Snapshot (<code>lastSeq=150</code>), odrzucasz komunikaty <code>&lt;= 150</code> i aplikujesz z bufora zdarzenia od <code>151</code> wzwyż.</p>");
        html.questionAccordion("q5-2", "[TSDB] Czym różni się zapytanie AS-OF JOIN od zwykłego SQL JOIN i gdzie używa się go w banku?",
                "<p>Zwykły <code>JOIN</code> szuka identycznych timestampów. <code>AS-OF JOIN</code> dopasowuje dla każdego zlecenia najnowszy znany kurs o czasie <code>&lt;= order.ts</code> — podstawa analizy TCA i backtestingu.</p>");
        html.questionAccordion("q5-3", "[Pricing] Jak zoptymalizujesz przeliczanie 200 par walutowych (crosses), gdy zmienia się tylko kurs EUR/USD?",
                "<p>Skierowany graf zależności (DAG): oznaczamy jako <em>dirty</em> wyłącznie pary zależne od <code>EUR/USD</code> i przeliczamy je sekwencyjnie bez alokacji na pre-alokowanych buforach.</p>");
        html.raw("</div>\n");
        html.topicEnd();
        html.raw("</section>\n");
    }
}
