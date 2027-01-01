package com.javatrading.guide.render.sections;

import com.javatrading.guide.render.GuideSection;
import com.javatrading.guide.render.HtmlBuilder;

/**
 * Section 1: Core Java &amp; Data Structures ("Under the Hood").
 */
public final class CoreJavaSection implements GuideSection {

    @Override
    public String id() {
        return "sec-1";
    }

    @Override
    public String navLabel() {
        return "1. Core Java i struktury";
    }

    @Override
    public void render(HtmlBuilder html) {
        html.raw("<section class='guide-section' id='sec-1'>\n");
        html.sectionHeader("Sekcja 1 · Core Java", "1. Core Java i struktury danych „Under the Hood”",
                "Dlaczego w systemach tradingowych nie używa się ciężkich frameworków, jak działają kolekcje JCF w pamięci i jak dobierać struktury danych pod mikrosekundy.");

        renderBigO(html);
        renderJcf(html);
        renderCode(html);
        renderLts(html);
        renderQa(html);
        html.raw("</section>\n");
    }

    private static void renderBigO(HtmlBuilder html) {
        html.topicStart("s1-big-o", "beginner senior", "Podstawy → Senior", "1.1 Złożoność obliczeniowa, Big-O i „kłamstwo” amortyzacji");
        html.raw("<div class='callout callout-beginner'><span class='callout-title'>Od podstaw: Intuicja Big-O</span>"
                + "Złożoność <code>O(1)</code> oznacza stały czas niezależnie od liczby zleceń, <code>O(log n)</code> rośnie bardzo powoli (dla 1 000 000 elementów to zaledwie ~20 kroków!), a <code>O(n)</code> wymaga przejrzenia całej kolekcji. Przy 200 000 wiadomości market data na sekundę pojedyncza operacja <code>O(n)</code> w gorącej pętli natychmiast zatyka system.</div>\n");
        html.raw("<p>Na rozmowie seniorskiej samo podanie Big-O nie wystarczy. Rekruter zapyta o <strong>koszt amortyzowany vs najgorszy przypadek (worst-case)</strong> oraz <strong>lokalność pamięci (cache locality)</strong>:</p>\n");
        html.raw("<ul>\n");
        html.raw("  <li><strong>Pułapka amortyzowanego O(1):</strong> <code>ArrayList.add()</code> i <code>HashMap.put()</code> mają średnio <code>O(1)</code>, ale w momencie przepełnienia wykonują kosztowny <code>resize()</code> o złożoności <code>O(n)</code>. Jeśli w tradingowym silniku tablica ma 1 mln zleceń i nagle zrobi resize w trakcie otwarcia giełdy (09:30 NY), dostajesz kilkudziesięciomilisekundowy skok latencji. Rozwiązanie: <strong>pre-sizing</strong> (<code>new HashMap&lt;&gt;(expectedSize * 2)</code>).</li>\n");
        html.raw("  <li><strong>Stałe ukryte w Big-O:</strong> <code>ArrayList</code> iteruje po ciągłej pamięci (CPU prefetchuje kolejne 64B linie cache), podczas gdy <code>LinkedList</code> skacze po rozrzuconych obiektach w stercie (<em>pointer chasing</em> — 10×–30× wolniej mimo tej samej złożoności <code>O(n)</code>!).</li>\n");
        html.raw("  <li><strong>Dlaczego bez ciężkich frameworków?</strong> Spring/Hibernate używają refleksji, dynamicznych proxy (CGLIB/JDK Proxy), skanowania klas i tworzą tysiące obiektów pomocniczych. W serwisach front-office stosuje się <strong>czystą Javę</strong>: ręczne wstrzykiwanie przez konstruktor, proste interfejsy, niemutowalne konfiguracje i pełną kontrolę nad każdym bajtem alokowanym na gorącej ścieżce (<em>hot path</em>).</li>\n");
        html.raw("</ul>\n");
        html.topicEnd();
    }

    private static void renderJcf(HtmlBuilder html) {
        html.topicStart("s1-jcf", "beginner senior", "Podstawy → Senior", "1.2 Java Collections Framework pod maską + macierz doboru");
        html.raw("<p>Poniższa tabela podsumowuje mechanikę wewnętrzną kluczowych kolekcji JDK oraz ich realne zastosowania w systemach tradingowych:</p>\n");
        html.raw("<div class='table-wrap'><table><thead><tr><th>Struktura</th><th>Implementacja pod maską</th><th>Czas (avg / worst)</th><th>Kiedy używać w tradingu</th></tr></thead><tbody>\n");
        html.raw("<tr><td><code>ArrayList</code></td><td>Ciągła tablica <code>Object[]</code>, wzrost ×1.5</td><td>get: O(1), add: O(1)* / O(n)</td><td>Listy subskrybentów, iteracja bez alokacji po indeksie (z pre-sizingiem).</td></tr>\n");
        html.raw("<tr><td><code>ArrayDeque</code></td><td>Pierścieniowa tablica potęgi 2 (head/tail bitmask)</td><td>offer/poll: O(1)*</td><td>Kolejka zleceń FIFO na danym poziomie cenowym w Order Booku (zamiast <code>LinkedList</code>!).</td></tr>\n");
        html.raw("<tr><td><code>HashMap</code></td><td>Tablica bucketów + lista → Red-Black Tree (od progu 8)</td><td>get/put: O(1) / O(log n)</td><td>Szybkie wyszukiwanie zlecenia po <code>orderId</code> (uwaga na boxing <code>Long</code>!).</td></tr>\n");
        html.raw("<tr><td><code>TreeMap</code></td><td>Drzewo czerwono-czarne (Red-Black Tree)</td><td>O(log n)</td><td>Poziomy cenowe Ask/Bid w Order Booku (<code>firstEntry()</code> = Best Ask, <code>lastEntry()</code> = Best Bid).</td></tr>\n");
        html.raw("<tr><td><code>PriorityQueue</code></td><td>Kopiec binarny w tablicy <code>Object[]</code></td><td>peek: O(1), poll/offer: O(log n)</td><td>Harmonogram czasowy (timery wygaśnięć zleceń GTD, plasterki algorytmu TWAP).</td></tr>\n");
        html.raw("<tr><td><code>EnumMap</code> / <code>EnumSet</code></td><td>Tablica indeksowana po <code>ordinal()</code> / bitmaska <code>long</code></td><td>O(1) bez hashowania</td><td>Mapowanie po stronie <code>Side</code> (BUY/SELL), <code>Currency</code>, <code>OrderState</code> — ekstremalnie szybkie!</td></tr>\n");
        html.raw("</tbody></table></div>\n");
        html.raw("<div class='callout callout-senior'><span class='callout-title'>Poziom Senior: Detale HashMap w Javie 8+</span>"
                + "W <code>HashMap</code> rozmiar tablicy jest zawsze potęgą dwójki, dzięki czemu indeks bucketa oblicza się bitowym AND: <code>(n - 1) &amp; hash</code> zamiast kosztownego dzielenia modulo <code>%</code>. Funkcja mieszająca <code>(h = key.hashCode()) ^ (h &gt;&gt;&gt; 16)</code> miesza górne bity z dolnymi, aby ograniczyć kolizje. Gdy w jednym buckecie zbierze się ≥ <code>TREEIFY_THRESHOLD (8)</code> elementów (i tablica ma ≥ 64 buckety), lista zamienia się w drzewo czerwono-czarne, chroniąc przed atakiem kolizji <code>O(n)</code>.</div>\n");
        html.topicEnd();
    }

    private static void renderCode(HtmlBuilder html) {
        html.topicStart("s1-code", "senior code", "Kod Java · Senior", "1.3 Unikanie boxingu, ceny stałoprzecinkowe i struktury na prymitywach");
        html.raw("<div class='callout callout-warn'><span class='callout-title'>Złota zasada finansowa w Javie</span>"
                + "<strong>NIGDY nie używaj <code>double</code> ani <code>float</code> do reprezentacji cen i pieniędzy!</strong> Liczba <code>0.1 + 0.2</code> w IEEE-754 daje <code>0.30000000000000004</code>. W systemach księgowych używa się <code>BigDecimal</code>, ale w <em>low-latency matching/pricing</em> ceny przechowuje się jako <code>long</code> w najmniejszych jednostkach (np. <em>ticks</em>, <em>pips × 10</em> lub stała skala <code>10^8</code>), co daje 100% dokładność i szybkość rejestrów CPU bez alokacji!</div>\n");

        html.javaCodeBlock("code-s1-book", "PriceLevelOrderBook.java — Order Book w czystej Javie (TreeMap + ArrayDeque + HashMap)",
                "import java.util.ArrayDeque;\n"
                + "import java.util.HashMap;\n"
                + "import java.util.Map;\n"
                + "import java.util.TreeMap;\n\n"
                + "public final class PriceLevelOrderBook {\n"
                + "    public enum Side { BUY, SELL }\n\n"
                + "    public static final class Order {\n"
                + "        public final long id;\n"
                + "        public final Side side;\n"
                + "        public final long priceTicks; // np. 10525 = 105.25 USD (zero double!)\n"
                + "        public long remainingQty;\n"
                + "        public boolean cancelled;\n\n"
                + "        public Order(long id, Side side, long priceTicks, long qty) {\n"
                + "            this.id = id;\n"
                + "            this.side = side;\n"
                + "            this.priceTicks = priceTicks;\n"
                + "            this.remainingQty = qty;\n"
                + "        }\n"
                + "    }\n\n"
                + "    private final TreeMap<Long, ArrayDeque<Order>> bids = new TreeMap<>();\n"
                + "    private final TreeMap<Long, ArrayDeque<Order>> asks = new TreeMap<>();\n"
                + "    private final Map<Long, Order> orderIndex = new HashMap<>(65_536);\n\n"
                + "    public void addOrder(Order order) {\n"
                + "        orderIndex.put(order.id, order);\n"
                + "        TreeMap<Long, ArrayDeque<Order>> book = (order.side == Side.BUY) ? bids : asks;\n"
                + "        book.computeIfAbsent(order.priceTicks, k -> new ArrayDeque<>(16)).addLast(order);\n"
                + "    }\n\n"
                + "    public boolean cancelOrder(long orderId) {\n"
                + "        Order order = orderIndex.remove(orderId);\n"
                + "        if (order == null || order.cancelled) return false;\n"
                + "        order.cancelled = true; // lazy delete: O(1) zamiast O(n)\n"
                + "        return true;\n"
                + "    }\n\n"
                + "    public long bestBidPrice() {\n"
                + "        cleanTop(bids, false);\n"
                + "        return bids.isEmpty() ? -1L : bids.lastKey();\n"
                + "    }\n\n"
                + "    public long bestAskPrice() {\n"
                + "        cleanTop(asks, true);\n"
                + "        return asks.isEmpty() ? -1L : asks.firstKey();\n"
                + "    }\n\n"
                + "    private void cleanTop(TreeMap<Long, ArrayDeque<Order>> book, boolean isAsk) {\n"
                + "        while (!book.isEmpty()) {\n"
                + "            Map.Entry<Long, ArrayDeque<Order>> entry = isAsk ? book.firstEntry() : book.lastEntry();\n"
                + "            ArrayDeque<Order> q = entry.getValue();\n"
                + "            while (!q.isEmpty() && (q.peekFirst().cancelled || q.peekFirst().remainingQty == 0)) {\n"
                + "                q.pollFirst();\n"
                + "            }\n"
                + "            if (q.isEmpty()) {\n"
                + "                book.remove(entry.getKey());\n"
                + "            } else {\n"
                + "                break;\n"
                + "            }\n"
                + "        }\n"
                + "    }\n"
                + "}\n");

        html.javaCodeBlock("code-s1-openmap", "PrimitiveLongMap.java — Open Addressing (Linear Probing) bez boxingu Long",
                "import java.util.Arrays;\n\n"
                + "public final class PrimitiveLongMap {\n"
                + "    private static final long EMPTY = 0L;\n"
                + "    private final long[] keys;\n"
                + "    private final long[] values;\n"
                + "    private final int mask;\n\n"
                + "    public PrimitiveLongMap(int capacityPowerOfTwo) {\n"
                + "        if (Integer.bitCount(capacityPowerOfTwo) != 1) {\n"
                + "            throw new IllegalArgumentException(\"Capacity must be a power of two\");\n"
                + "        }\n"
                + "        this.keys = new long[capacityPowerOfTwo];\n"
                + "        this.values = new long[capacityPowerOfTwo];\n"
                + "        this.mask = capacityPowerOfTwo - 1;\n"
                + "        Arrays.fill(this.keys, EMPTY);\n"
                + "    }\n\n"
                + "    public void put(long key, long value) {\n"
                + "        if (key == EMPTY) throw new IllegalArgumentException(\"Key 0 is reserved\");\n"
                + "        int idx = mix(key) & mask;\n"
                + "        while (true) {\n"
                + "            long existing = keys[idx];\n"
                + "            if (existing == EMPTY || existing == key) {\n"
                + "                keys[idx] = key;\n"
                + "                values[idx] = value;\n"
                + "                return;\n"
                + "            }\n"
                + "            idx = (idx + 1) & mask;\n"
                + "        }\n"
                + "    }\n\n"
                + "    public long getOrDefault(long key, long defaultValue) {\n"
                + "        int idx = mix(key) & mask;\n"
                + "        while (true) {\n"
                + "            long existing = keys[idx];\n"
                + "            if (existing == key) return values[idx];\n"
                + "            if (existing == EMPTY) return defaultValue;\n"
                + "            idx = (idx + 1) & mask;\n"
                + "        }\n"
                + "    }\n\n"
                + "    private static int mix(long x) {\n"
                + "        long h = x * 0x9E3779B97F4A7C15L;\n"
                + "        return (int) (h ^ (h >>> 32));\n"
                + "    }\n"
                + "}\n");
        html.topicEnd();
    }

    private static void renderLts(HtmlBuilder html) {
        html.topicStart("s1-lts", "beginner senior", "Podstawy → Senior · Java 8–25", "1.4 Ewolucja wszystkich wersji Java LTS (8 → 11 → 17 → 21 → 25) w Trading Systems");
        html.raw("<p>Na rozmowie w banku możesz trafić na serwisy działające na różnych wersjach LTS (lub migracje z 11/17 do 21/25). Warto znać kluczowe zmiany pod kątem <strong>latencji, pamięci i współbieżności</strong>:</p>\n");
        html.raw("<div class='table-wrap'><table><thead><tr><th>Wersja</th><th>Kluczowe nowości w JDK</th><th>Znaczenie dla systemów tradingowych</th></tr></thead><tbody>\n");
        html.raw("<tr><td><strong>Java 8 (LTS)</strong></td><td>Lambdy/Streams, <code>CompletableFuture</code>, <code>StampedLock</code>, <code>LongAdder</code>, Metaspace</td><td>Podstawa współbieżności, ale uwaga: Streams i przechwytujące lambdy alokują obiekty na gorącej ścieżce!</td></tr>\n");
        html.raw("<tr><td><strong>Java 11 (LTS)</strong></td><td><code>VarHandle</code> (od 9), <code>Thread.onSpinWait()</code> (od 9), Compact Strings, EpsilonGC, JFR open-source</td><td>Przełom dla low-latency: <code>VarHandle</code> (acquire/release), instrukcja <code>PAUSE</code> w busy-spin, niższe zużycie RAM na <code>String</code>.</td></tr>\n");
        html.raw("<tr><td><strong>Java 17 (LTS)</strong></td><td><code>record</code>, <code>sealed</code> classes, produkcyjne ZGC, silna enkapsulacja JDK internals</td><td>Czyste modele zdarzeń i maszyn stanów OMS, wymagane flagi <code>--add-opens</code> dla bibliotek off-heap (Chronicle/Aeron).</td></tr>\n");
        html.raw("<tr><td><strong>Java 21 (LTS)</strong></td><td><strong>Generational ZGC</strong>, <strong>Virtual Threads</strong> (Loom), Sequenced Collections, Pattern Matching</td><td>Sub-ms pauzy GC przy dużych stertach. <em>Uwaga:</em> Virtual Threads są świetne do I/O, ale <strong>nie</strong> przyspieszają obliczeń CPU-bound i uwaga na pinning!</td></tr>\n");
        html.raw("<tr><td><strong>Java 25 (LTS)</strong></td><td>Domyślny Generational ZGC, <strong>Compact Object Headers</strong> (JEP 519), finalne <strong>FFM API</strong> (<code>MemorySegment</code>), <strong>Scoped Values</strong>, AOT class loading</td><td>Mniejsze nagłówki obiektów (lepsza gęstość L1/L2 cache!), bezpieczny dostęp off-heap bez <code>sun.misc.Unsafe</code> oraz szybsza rozgrzewka JVM.</td></tr>\n");
        html.raw("</tbody></table></div>\n");
        html.topicEnd();
    }

    private static void renderQa(HtmlBuilder html) {
        html.topicStart("s1-qa", "qa senior", "Pytania rekrutacyjne · Sekcja 1", "1.5 Pytania z rozmów: Core Java i struktury danych");
        html.raw("<div class='qa-group'>\n");
        html.questionAccordion("q1-1", "[Written Screen / Tech] Jak działa HashMap w Javie 8+ i dlaczego zmiana klucza po wstawieniu psuje mapę?",
                "<p><code>HashMap</code> utrzymuje tablicę bucketów o rozmiarze będącym potęgą 2. Indeks wyliczany jest przez <code>(n - 1) &amp; spread(key.hashCode())</code>. Kolizje trafiają na listę powiązaną, która po przekroczeniu 8 elementów (przy tablicy ≥ 64) zamienia się w drzewo czerwono-czarne (<code>O(log n)</code>).</p>"
                + "<p>Jeśli zmodyfikujesz pole klucza używane w <code>hashCode()</code>/<code>equals()</code> po wywołaniu <code>put()</code>, obiekt zostaje w starym buckecie, ale kolejne <code>get()</code> szuka go w nowym buckecie — mapa „gubi” element (wyciek pamięci). Dlatego klucze powinny być <strong>immutable</strong>.</p>");
        html.questionAccordion("q1-2", "[Senior Deep-Dive] Dlaczego w low-latency wolimy Open Addressing (np. linear probing) na tablicach prymitywów od standardowego HashMap?",
                "<p>Standardowy <code>HashMap&lt;Long, Order&gt;</code> robi: (1) boxing <code>long → Long</code> (+16B na stercie), (2) alokuje obiekt <code>Node</code> (+32B na stercie), (3) w trakcie wyszukiwania skacze po losowych adresach pamięci (<em>cache miss</em> przy każdym węźle listy).</p>"
                + "<p>Open Addressing w płaskich tablicach <code>long[]</code> trzyma sąsiednie sloty obok siebie w tej samej 64-bajtowej linii cache L1, nie alokuje ani jednego obiektu przy <code>put/get</code> i nie generuje pracy dla Garbage Collectora.</p>");
        html.questionAccordion("q1-3", "[Live Coding] Jak zaprojektujesz LRU Cache w O(1) w czystej Javie?",
                "<p>Połączenie <code>HashMap&lt;K, Node&gt;</code> (dostęp w <code>O(1)</code>) oraz własnej dwukierunkowej listy z węzłami wartowniczymi <code>head</code>/<code>tail</code> (przesuwanie użytego elementu na początek i usuwanie najstarszego z ogona w <code>O(1)</code>). Alternatywnie w prostszych zastosowaniach można nadpisać <code>LinkedHashMap.removeEldestEntry()</code> (z flagą <code>accessOrder = true</code>), choć własna lista unika alokacji przy aktualizacji.</p>");
        html.questionAccordion("q1-4", "[Domain + Core Java] Kiedy użyć BigDecimal, a kiedy long dla cen instrumentów finansowych?",
                "<p><code>double</code> nigdy nie nadaje się do finansów przez błędy reprezentacji binarnej. <code>BigDecimal</code> jest idealny do rozliczeń (<em>settlement</em>, księgowość, faktury, dowolna precyzja zaokrągleń <code>RoundingMode</code>), ale jest niemutowalny i alokuje obiekty na stercie.</p>"
                + "<p>W gorącej ścieżce silnika tradingowego (<em>matching, order book, pricing</em>) ceny i ilości koduje się jako <code>long</code> w stałej skali (np. <code>priceTicks</code> lub cena × <code>100_000_000</code>), co daje operacje w pojedynczych cyklach CPU i zero alokacji.</p>");
        html.raw("</div>\n");
        html.topicEnd();
    }
}
