package com.javatrading.guide.render.sections;

import com.javatrading.guide.render.GuideSection;
import com.javatrading.guide.render.HtmlBuilder;

/**
 * Section 2: Multi-threading, Java Memory Model (JMM), and Lock-Free Programming.
 */
public final class ConcurrencySection implements GuideSection {

    @Override
    public String id() {
        return "sec-2";
    }

    @Override
    public String navLabel() {
        return "2. Wielowątkowość i JMM";
    }

    @Override
    public void render(HtmlBuilder html) {
        html.raw("<section class='guide-section' id='sec-2'>\n");
        html.sectionHeader("Sekcja 2 · Multi-threading", "2. Wielowątkowość, JMM i programowanie Lock-Free",
                "Od podstaw atomowości i widoczności przez Java Memory Model aż po Single-Writer Principle, False Sharing i Lock-Free Ring Buffer.");

        html.topicStart("s2-basics", "beginner", "Od podstaw", "2.1 Widoczność, atomowość, synchronized i volatile");
        html.raw("<div class='callout callout-beginner'><span class='callout-title'>Od podstaw: Dlaczego count++ gubi dane?</span>"
                + "Operacja <code>count++</code> wygląda na jedną linijkę, ale w kodzie maszynowym to trzy kroki: (1) odczyt z pamięci do rejestru, (2) dodanie 1, (3) zapis z powrotem. Gdy dwa wątki odczytają wartość <code>10</code> jednocześnie, oba zapiszą <code>11</code> zamiast <code>12</code> — to klasyczny <strong>Race Condition</strong>.</div>\n");
        html.raw("<ul>\n");
        html.raw("  <li><strong><code>volatile</code>:</strong> gwarantuje <em>widoczność</em> (zapis przez jeden wątek jest widoczny dla innych przez spójność cache i bariery pamięci) oraz zabrania niebezpiecznego przestawiania kolejności instrukcji (<em>reordering</em>). <strong>NIE</strong> gwarantuje atomowości operacji złożonych jak <code>count++</code>!</li>\n");
        html.raw("  <li><strong><code>synchronized</code>:</strong> gwarantuje zarówno wzajemne wykluczanie (atomowość sekcji krytycznej), jak i relację <em>happens-before</em> przy wyjściu i wejściu na monitor. W systemach o wysokim obciążeniu problemem jest jednak <strong>contention</strong> (walka o blokadę) i parkowanie wątków przez OS (koszt przełączenia kontekstu to kilka mikrosekund + zimny cache L1!).</li>\n");
        html.raw("</ul>\n");
        html.topicEnd();

        html.topicStart("s2-jmm", "senior", "Poziom Senior", "2.2 Java Memory Model (JMM), happens-before i VarHandle");
        html.raw("<p>Kompilator JIT oraz współczesne procesory (Out-of-Order Execution, Store Buffers) mogą wykonywać instrukcje w innej kolejności niż napisana w kodzie, o ile wynik w <em>jednym</em> wątku jest identyczny. W środowisku wielowątkowym prowadzi to do subtelnych błędów, przed którymi chroni <strong>Java Memory Model</strong> i reguła <em>happens-before</em>:</p>\n");
        html.raw("<ul>\n");
        html.raw("  <li>Zapis do zmiennej <code>volatile</code> tworzy relację <em>happens-before</em> z każdym kolejnym odczytem tej samej zmiennej (wszystkie zapisy sprzed zapisu <code>volatile</code> stają się widoczne po odczycie).</li>\n");
        html.raw("  <li>Zwolnienie monitora (<code>synchronized</code> exit) <em>happens-before</em> z kolejnym przejęciem tego samego monitora.</li>\n");
        html.raw("  <li><strong><code>VarHandle</code> (Java 9+):</strong> pozwala zejść poniżej kosztu pełnego <code>volatile</code>. Na przykład <code>setRelease()</code> + <code>getAcquire()</code> zapewnia poprawną publikację danych między producentem a konsumentem bez ciężkiej bariery <code>StoreLoad</code> (na x86 zwykłe <code>mov</code> ma już semantykę acquire/release!), co przyspiesza kolejki lock-free.</li>\n");
        html.raw("</ul>\n");
        html.topicEnd();

        html.topicStart("s2-juc", "beginner senior", "Podstawy → Senior", "2.3 java.util.concurrent: ConcurrentHashMap, LongAdder, StampedLock");
        html.raw("<ul>\n");
        html.raw("  <li><strong><code>ConcurrentHashMap</code> (Java 8+):</strong> nie używa już starych tablic <code>Segment</code> z Javy 7. Wstawianie do pustego bucketa odbywa się bez blokad przez <code>CAS</code>, a przy kolizji blokowany jest <code>synchronized</code> tylko pierwszy węzeł danego bucketa. Odczyt <code>get()</code> jest w pełni <em>lock-free</em> (<code>volatile</code> pola węzłów).</li>\n");
        html.raw("  <li><strong><code>AtomicLong</code> vs <code>LongAdder</code>:</strong> Przy dużym współbieżnym zapisie (np. licznik ticków z 16 wątków) <code>AtomicLong</code> wpada w spiralę nieudanych pętli CAS na jednej linii cache. <code>LongAdder</code> rozprasza zapisy na tablicę komórek <code>Cell[]</code> (striped cells), a <code>sum()</code> składa je dopiero przy odczycie.</li>\n");
        html.raw("  <li><strong><code>BlockingQueue</code>:</strong> <code>ArrayBlockingQueue</code> ma stały bufor (zero alokacji węzłów), ale współdzieloną blokadę dla <code>put</code> i <code>take</code>; <code>LinkedBlockingQueue</code> ma dwie oddzielne blokady (<code>putLock</code>, <code>takeLock</code>), lecz alokuje <code>Node</code> przy każdym elemencie. Do ultra-low-latency zamiast <code>BlockingQueue</code> stosuje się lock-free Ring Buffer.</li>\n");
        html.raw("  <li><strong><code>StampedLock</code>:</strong> oferuje tryb <code>tryOptimisticRead()</code> bez żadnego zapisu do pamięci i bez blokady! Idealny do słowników instrumentów lub kursów referencyjnych, gdzie 99.9% wątków tylko czyta, a 1 wątek aktualizuje dane.</li>\n");
        html.raw("</ul>\n");
        html.topicEnd();

        html.topicStart("s2-lockfree", "senior code", "Poziom Senior · Kod Java", "2.4 Lock-Free SPSC Ring Buffer, False Sharing i Single-Writer Principle");
        html.raw("<div class='callout callout-senior'><span class='callout-title'>Czym jest False Sharing (fałszywe współdzielenie)?</span>"
                + "Procesor nie pobiera z RAM pojedynczego <code>long</code> (8 bajtów), lecz całą <strong>linię cache o rozmiarze 64 bajtów</strong>. Jeśli <code>producerIndex</code> (zapisywany przez Wątek A) i <code>consumerIndex</code> (zapisywany przez Wątek B) leżą obok siebie w tej samej linii 64B, każda zmiana jednego z nich unieważnia linię cache w drugim rdzeniu (protokół spójności MESI). Wydajność spada nawet 5–10×! Rozwiązanie: padding (dopełnienie pustymi polami <code>long p1..p7</code>) lub adnotacja JDK <code>@Contended</code>.</div>\n");
        html.raw("<p><strong>Single-Writer Principle i systemy Event-Driven:</strong> Najlepsza synchronizacja to brak potrzeby synchronizacji. Zamiast pozwalać 8 wątkom na modyfikację książki zleceń pod lockiem, wszystkie zdarzenia wpadają do kolejki wejściowej, a <strong>jeden dedykowany wątek biznesowy</strong> przetwarza je sekwencyjnie. Zyskujesz: zero locków, maksymalny L1 cache hit, pełny determinizm i łatwość testowania (replay logu zdarzeń!). To fundament wzorca <strong>LMAX Disruptor</strong>.</p>\n");

        html.javaCodeBlock("code-s2-spsc", "SpscRingBuffer.java — Lock-Free Single-Producer Single-Consumer Queue z paddingiem Cache Line",
                "import java.util.concurrent.atomic.AtomicLong;\n\n"
                + "public final class SpscRingBuffer<T> {\n"
                + "    private final T[] buffer;\n"
                + "    private final int mask;\n\n"
                + "    @SuppressWarnings(\"unused\")\n"
                + "    private long p1, p2, p3, p4, p5, p6, p7;\n"
                + "    private final AtomicLong head = new AtomicLong(0L);\n"
                + "    @SuppressWarnings(\"unused\")\n"
                + "    private long p8, p9, p10, p11, p12, p13, p14;\n\n"
                + "    private final AtomicLong tail = new AtomicLong(0L);\n"
                + "    @SuppressWarnings(\"unused\")\n"
                + "    private long p15, p16, p17, p18, p19, p20, p21;\n\n"
                + "    private long cachedTail = 0L;\n"
                + "    private long cachedHead = 0L;\n\n"
                + "    @SuppressWarnings(\"unchecked\")\n"
                + "    public SpscRingBuffer(int capacityPowerOfTwo) {\n"
                + "        if (Integer.bitCount(capacityPowerOfTwo) != 1) {\n"
                + "            throw new IllegalArgumentException(\"Pojemność musi być potęgą dwójki\");\n"
                + "        }\n"
                + "        this.buffer = (T[]) new Object[capacityPowerOfTwo];\n"
                + "        this.mask = capacityPowerOfTwo - 1;\n"
                + "    }\n\n"
                + "    public boolean offer(T item) {\n"
                + "        if (item == null) throw new NullPointerException();\n"
                + "        final long currentHead = head.get();\n"
                + "        final long wrapPoint = currentHead - buffer.length;\n"
                + "        if (cachedTail <= wrapPoint) {\n"
                + "            cachedTail = tail.get();\n"
                + "            if (cachedTail <= wrapPoint) return false;\n"
                + "        }\n"
                + "        buffer[(int) currentHead & mask] = item;\n"
                + "        head.lazySet(currentHead + 1);\n"
                + "        return true;\n"
                + "    }\n\n"
                + "    public T poll() {\n"
                + "        final long currentTail = tail.get();\n"
                + "        if (currentTail >= cachedHead) {\n"
                + "            cachedHead = head.get();\n"
                + "            if (currentTail >= cachedHead) return null;\n"
                + "        }\n"
                + "        int index = (int) currentTail & mask;\n"
                + "        T item = buffer[index];\n"
                + "        buffer[index] = null;\n"
                + "        tail.lazySet(currentTail + 1);\n"
                + "        return item;\n"
                + "    }\n"
                + "}\n");

        html.javaCodeBlock("code-s2-eventloop", "SingleWriterEventLoop.java — Pętla zdarzeń bez locków na stanie zleceń",
                "import java.util.HashMap;\n"
                + "import java.util.Map;\n\n"
                + "public final class SingleWriterEventLoop implements Runnable {\n"
                + "    public sealed interface Event permits NewOrderEvent, CancelOrderEvent {}\n"
                + "    public record NewOrderEvent(long orderId, long priceTicks, long qty) implements Event {}\n"
                + "    public record CancelOrderEvent(long orderId) implements Event {}\n\n"
                + "    private final SpscRingBuffer<Event> inboundQueue = new SpscRingBuffer<>(4096);\n"
                + "    private final Map<Long, Long> activeOrders = new HashMap<>(16_384);\n"
                + "    private volatile boolean running = true;\n\n"
                + "    public boolean submit(Event event) { return inboundQueue.offer(event); }\n"
                + "    public void stop() { running = false; }\n\n"
                + "    @Override\n"
                + "    public void run() {\n"
                + "        while (running) {\n"
                + "            Event event = inboundQueue.poll();\n"
                + "            if (event == null) {\n"
                + "                Thread.onSpinWait();\n"
                + "                continue;\n"
                + "            }\n"
                + "            handle(event);\n"
                + "        }\n"
                + "    }\n\n"
                + "    private void handle(Event event) {\n"
                + "        if (event instanceof NewOrderEvent e) {\n"
                + "            activeOrders.put(e.orderId(), e.qty());\n"
                + "        } else if (event instanceof CancelOrderEvent e) {\n"
                + "            activeOrders.remove(e.orderId());\n"
                + "        }\n"
                + "    }\n"
                + "}\n");
        html.topicEnd();

        html.topicStart("s2-qa", "qa senior", "Pytania rekrutacyjne · Sekcja 2", "2.5 Pytania z rozmów: Wielowątkowość i JMM");
        html.raw("<div class='qa-group'>\n");
        html.questionAccordion("q2-1", "[Written Screen] Jaka jest różnica między volatile, AtomicLong i synchronized?",
                "<p><code>volatile</code> gwarantuje widoczność i porządek (<em>happens-before</em>), ale nie atomowość operacji read-modify-write. <code>AtomicLong</code> dodaje atomowość pojedynczej zmiennej przez sprzętową instrukcję CAS (np. <code>LOCK XADD</code> / <code>CMPXCHG</code> na x86). <code>synchronized</code> blokuje całą sekcję kodu dla wielu operacji i wielu zmiennych naraz, ryzykując jednak parkowanie wątków przy rywalizacji.</p>");
        html.questionAccordion("q2-2", "[Senior Deep-Dive] Czym jest problem ABA przy CAS i jak go rozwiązać?",
                "<p>Wątek 1 czyta wartość <code>A</code> i zostaje wywłaszczony. Wątek 2 zmienia <code>A → B → A</code>. Wątek 1 wraca, wykonuje <code>compareAndSet(A, C)</code> i operacja się udaje, mimo że w międzyczasie stan (np. struktura listy lock-free) uległ zmianie. Rozwiązaniem jest dodanie licznika wersji (<em>stamp/tag</em>), np. <code>AtomicStampedReference</code>.</p>");
        html.questionAccordion("q2-3", "[Senior Deep-Dive] Dlaczego Thread.onSpinWait() jest ważne w pętlach busy-spin?",
                "<p>W czystym <code>while (queue.poll() == null) {}</code> rdzeń CPU może spekulatywnie zakolejkować wiele odczytów pamięci i przy zmianie flagi musi wyczyścić cały potok (<em>pipeline flush</em> ~kilkanaście nanosekund kary), a w SMT/Hyper-Threading głodzi sąsiedni wątek logiczny. <code>Thread.onSpinWait()</code> emituje instrukcję <code>PAUSE</code> (x86) lub <code>YIELD</code> (ARM), redukując zużycie prądu i karę wyjścia z pętli.</p>");
        html.questionAccordion("q2-4", "[Tech Interview] Deadlock, Livelock i Starvation — podaj przykład w systemie tradingowym.",
                "<p><strong>Deadlock:</strong> Wątek A trzyma blokadę konta 1 i czeka na konto 2; Wątek B trzyma konto 2 i czeka na konto 1 (naprawa: globalne sortowanie kolejności blokad po ID). <strong>Livelock:</strong> dwa wątki w kółko wycofują swoje transakcje przy kolizji bez postępu (naprawa: losowy backoff). <strong>Starvation:</strong> wątki market data o wysokim priorytecie lub ciągły napływ czytelników głodzą wątek zapisujący stan ryzyka.</p>");
        html.raw("</div>\n");
        html.topicEnd();
        html.raw("</section>\n");
    }
}
