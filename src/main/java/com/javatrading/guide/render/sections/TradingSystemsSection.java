package com.javatrading.guide.render.sections;

import com.javatrading.guide.render.GuideSection;
import com.javatrading.guide.render.HtmlBuilder;

/**
 * Section 4: Front-Office Trading Systems (Equities, FX, OMS, FIX, SOR, Algos).
 */
public final class TradingSystemsSection implements GuideSection {

    @Override
    public String id() {
        return "sec-4";
    }

    @Override
    public String navLabel() {
        return "4. Systemy Front-Office";
    }

    @Override
    public void render(HtmlBuilder html) {
        html.raw("<section class='guide-section' id='sec-4'>\n");
        html.sectionHeader("Sekcja 4 · Domena Tradingowa", "4. Systemy tradingowe Front-Office (Equities, FX, OMS, SOR)",
                "Przystępne wprowadzenie do świata bankowości inwestycyjnej oraz zaawansowana inżynieria OMS, protokołu FIX, Smart Order Routing i algorytmów egzekucyjnych.");

        html.topicStart("s4-domain-101", "beginner", "Od podstaw", "4.1 Słowniczek początkującego: Front-Office, Bid/Ask, Spread, Maker vs Taker");
        html.raw("<div class='callout callout-beginner'><span class='callout-title'>Od podstaw: Jak działa rynek w 60 sekund?</span>"
                + "Bank inwestycyjny dzieli się na <strong>Front-Office</strong> (traderzy, sprzedaż, quanci i zespoły dev budujące systemy zarabiające pieniądze w czasie rzeczywistym), <strong>Middle-Office</strong> (kontrola ryzyka, wyliczanie PnL — zysku i straty) oraz <strong>Back-Office</strong> (księgowość, rozliczenia <em>settlement</em>, raportowanie regulacyjne).</div>\n");
        html.raw("<ul>\n");
        html.raw("  <li><strong>Bid vs Ask (Offer):</strong> <em>Bid</em> to najwyższa cena, po której ktoś chce <strong>kupić</strong> (czyli Ty możesz sprzedać). <em>Ask</em> to najniższa cena, po której ktoś chce <strong>sprzedać</strong> (Ty możesz kupić). Różnica <code>Ask - Bid</code> to <strong>Spread</strong>.</li>\n");
        html.raw("  <li><strong>Tick / Pip:</strong> minimalny krok zmiany ceny (dla akcji w USA np. <code>$0.01</code>, na FX dla EUR/USD 1 <em>pip</em> = <code>0.0001</code>, a <em>pipette</em> = <code>0.00001</code>).</li>\n");
        html.raw("  <li><strong>Liquidity Maker vs Taker:</strong> <em>Maker</em> wstawia zlecenie pasywne (Limit) do książki zleceń i dostarcza płynność. <em>Taker</em> uderza zleceniem agresywnym w istniejącą płynność i natychmiast zawiera transakcję.</li>\n");
        html.raw("  <li><strong>Slippage (poślizg):</strong> różnica między ceną oczekiwaną w momencie decyzji a faktyczną ceną wykonania.</li>\n");
        html.raw("</ul>\n");
        html.topicEnd();

        html.topicStart("s4-equities-fx", "beginner senior", "Podstawy → Senior", "4.2 Equities vs FX vs Options i przepływ Front-Office End-to-End");
        html.raw("<div class='table-wrap'><table><thead><tr><th>Cecha</th><th>Equities (Akcje)</th><th>FX (Forex / Waluty)</th></tr></thead><tbody>\n");
        html.raw("<tr><td>Struktura rynku</td><td>Scentralizowane giełdy (NYSE, NASDAQ, LSE) + Dark Pools</td><td>Zdecentralizowany rynek OTC (wiele banków, ECN, LP)</td></tr>\n");
        html.raw("<tr><td>Książka zleceń</td><td>CLOB (Central Limit Order Book), Price-Time Priority (FIFO)</td><td>Zagregowana książka z wielu dostawców płynności (LP)</td></tr>\n");
        html.raw("<tr><td>Tryby kwotowań</td><td>Ciągłe zlecenia + aukcje otwarcia/zamknięcia (Open/Close)</td><td>Streaming (ciągłe kursy po progach ilościowych) oraz RFQ (Request For Quote)</td></tr>\n");
        html.raw("<tr><td>Specyfika ryzyka</td><td>NBBO (USA), regulacje SEC/RegNMS, limity short-sellingu</td><td><strong>Last Look</strong> (LP ma kilka ms na akceptację lub odrzucenie po zobaczeniu zlecenia!)</td></tr>\n");
        html.raw("</tbody></table></div>\n");
        html.raw("<p><strong>Architektura przepływu Front-Office (End-to-End):</strong></p>\n");
        html.raw("<div class='flow-diagram'>\n");
        html.raw("  <span class='flow-node'>1. Market Data Feed</span><span class='flow-arrow'>→</span>\n");
        html.raw("  <span class='flow-node'>2. Pricing / Algo Engine</span><span class='flow-arrow'>→</span>\n");
        html.raw("  <span class='flow-node'>3. Pre-Trade Risk</span><span class='flow-arrow'>→</span>\n");
        html.raw("  <span class='flow-node'>4. OMS (State Machine)</span><span class='flow-arrow'>→</span>\n");
        html.raw("  <span class='flow-node'>5. SOR / Gateway (FIX/Binary)</span><span class='flow-arrow'>→</span>\n");
        html.raw("  <span class='flow-node'>6. Exchange / LP</span><span class='flow-arrow'>→</span>\n");
        html.raw("  <span class='flow-node'>7. Execution Report &amp; Drop Copy</span>\n");
        html.raw("</div>\n");
        html.raw("<p><strong>Pre-Trade Risk Checks:</strong> zanim jakiekolwiek zlecenie opuści bank, w ciągu ~1–3 µs musi przejść kontrolę ryzyka: <em>Max Order Qty</em> (ochrona przed „fat-finger”), <em>Price Collar</em> (% odchylenia od ceny rynkowej), limit kredytowy klienta i ekspozycja netto.</p>\n");
        html.topicEnd();

        html.topicStart("s4-oms-sor", "senior", "Poziom Senior", "4.3 OMS (Order Management System), protokół FIX, SOR i algorytmy egzekucyjne");
        html.raw("<ul>\n");
        html.raw("  <li><strong>Typy zleceń:</strong> <code>Limit</code>, <code>Market</code>, <code>IOC</code> (Immediate-or-Cancel), <code>FOK</code> (Fill-or-Kill), <code>Iceberg</code> (ukryta objętość).</li>\n");
        html.raw("  <li><strong>Protokół FIX (Tag=Value):</strong> pola rozdzielone bajtem SOH (<code>0x01</code>). Kluczowe komunikaty (<code>35</code>): <code>35=D</code> (NewOrderSingle), <code>35=F</code> (OrderCancelRequest), <code>35=G</code> (Cancel/Replace), <code>35=8</code> (ExecutionReport), <code>35=9</code> (OrderCancelReject). Kluczowe tagi: <code>11=ClOrdID</code>, <code>41=OrigClOrdID</code>, <code>34=MsgSeqNum</code>.</li>\n");
        html.raw("  <li><strong>Smart Order Router (SOR):</strong> wybiera rynek/LP pod kątem ceny efektywnej (cena + fee/rebate), dostępnej głębokości, <em>fill ratio</em> (szczególnie przy Last Look w FX) i latencji.</li>\n");
        html.raw("  <li><strong>Algorytmy egzekucyjne:</strong> <strong>TWAP</strong> (równo w czasie z jitterem), <strong>VWAP</strong> (wg historycznego profilu wolumenu), <strong>POV</strong> (% bieżącego obrotu), <strong>Implementation Shortfall</strong> (balans market impact vs timing risk).</li>\n");
        html.raw("</ul>\n");
        html.topicEnd();

        html.topicStart("s4-code", "senior code", "Kod Java · Senior", "4.4 Kod w czystej Javie: Maszyna Stanów OMS (Cancel vs Fill Race) oraz Smart Order Router");
        html.javaCodeBlock("code-s4-oms", "OrderStateMachine.java — Deterministyczny OMS odporny na wyścig Cancel vs Fill",
                "public final class OrderStateMachine {\n"
                + "    public enum State {\n"
                + "        NEW, PENDING_NEW, ACKED, PARTIALLY_FILLED, FILLED,\n"
                + "        PENDING_CANCEL, CANCELLED, REJECTED\n"
                + "    }\n\n"
                + "    public static final class ManagedOrder {\n"
                + "        public final String clOrdId;\n"
                + "        public final long targetQty;\n"
                + "        public long filledQty;\n"
                + "        public State state = State.NEW;\n\n"
                + "        public ManagedOrder(String clOrdId, long targetQty) {\n"
                + "            this.clOrdId = clOrdId;\n"
                + "            this.targetQty = targetQty;\n"
                + "        }\n\n"
                + "        public boolean isTerminal() {\n"
                + "            return state == State.FILLED || state == State.CANCELLED || state == State.REJECTED;\n"
                + "        }\n"
                + "    }\n\n"
                + "    public void onSendNew(ManagedOrder order) {\n"
                + "        if (order.state != State.NEW) throw new IllegalStateException(\"Niepoprawny stan startowy\");\n"
                + "        order.state = State.PENDING_NEW;\n"
                + "    }\n\n"
                + "    public void onExchangeAck(ManagedOrder order) {\n"
                + "        if (order.state == State.PENDING_NEW) order.state = State.ACKED;\n"
                + "    }\n\n"
                + "    public void onRequestCancel(ManagedOrder order) {\n"
                + "        if (order.isTerminal() || order.state == State.PENDING_CANCEL) return;\n"
                + "        order.state = State.PENDING_CANCEL;\n"
                + "    }\n\n"
                + "    public void onExecutionFill(ManagedOrder order, long fillQty) {\n"
                + "        if (order.isTerminal()) throw new IllegalStateException(\"Fill po stanie końcowym: \" + order.state);\n"
                + "        order.filledQty += fillQty;\n"
                + "        if (order.filledQty >= order.targetQty) {\n"
                + "            order.state = State.FILLED;\n"
                + "        } else if (order.state != State.PENDING_CANCEL) {\n"
                + "            order.state = State.PARTIALLY_FILLED;\n"
                + "        }\n"
                + "    }\n\n"
                + "    public void onCancelConfirmed(ManagedOrder order) {\n"
                + "        if (!order.isTerminal()) order.state = State.CANCELLED;\n"
                + "    }\n\n"
                + "    public void onCancelRejected(ManagedOrder order) {\n"
                + "        if (order.state == State.PENDING_CANCEL) {\n"
                + "            order.state = (order.filledQty > 0) ? State.PARTIALLY_FILLED : State.ACKED;\n"
                + "        }\n"
                + "    }\n"
                + "}\n");

        html.javaCodeBlock("code-s4-sor", "SmartOrderRouter.java — Routing zlecenia z uwzględnieniem opłat (Maker/Taker) i płynności",
                "import java.util.ArrayList;\n"
                + "import java.util.Comparator;\n"
                + "import java.util.List;\n\n"
                + "public final class SmartOrderRouter {\n"
                + "    public static final class VenueQuote {\n"
                + "        public final String venue;\n"
                + "        public final long askPriceTicks;\n"
                + "        public final long availableQty;\n"
                + "        public final long takerFeeTicks;\n"
                + "        public final int latencyMicros;\n\n"
                + "        public VenueQuote(String venue, long askPriceTicks, long availableQty, long takerFeeTicks, int latencyMicros) {\n"
                + "            this.venue = venue;\n"
                + "            this.askPriceTicks = askPriceTicks;\n"
                + "            this.availableQty = availableQty;\n"
                + "            this.takerFeeTicks = takerFeeTicks;\n"
                + "            this.latencyMicros = latencyMicros;\n"
                + "        }\n\n"
                + "        public long effectiveBuyCost() { return askPriceTicks + takerFeeTicks; }\n"
                + "    }\n\n"
                + "    public static final class ChildOrder {\n"
                + "        public final String venue;\n"
                + "        public final long qty;\n"
                + "        public final long limitPriceTicks;\n"
                + "        public ChildOrder(String venue, long qty, long limitPriceTicks) {\n"
                + "            this.venue = venue; this.qty = qty; this.limitPriceTicks = limitPriceTicks;\n"
                + "        }\n"
                + "    }\n\n"
                + "    public List<ChildOrder> routeBuySweep(long targetQty, long maxLimitPrice, List<VenueQuote> quotes) {\n"
                + "        List<VenueQuote> sorted = new ArrayList<>(quotes);\n"
                + "        sorted.sort(Comparator.comparingLong(VenueQuote::effectiveBuyCost)\n"
                + "                .thenComparingInt(q -> q.latencyMicros));\n"
                + "        List<ChildOrder> children = new ArrayList<>();\n"
                + "        long remaining = targetQty;\n"
                + "        for (VenueQuote q : sorted) {\n"
                + "            if (remaining <= 0 || q.askPriceTicks > maxLimitPrice) break;\n"
                + "            long take = Math.min(remaining, q.availableQty);\n"
                + "            if (take > 0) {\n"
                + "                children.add(new ChildOrder(q.venue, take, q.askPriceTicks));\n"
                + "                remaining -= take;\n"
                + "            }\n"
                + "        }\n"
                + "        return children;\n"
                + "    }\n"
                + "}\n");
        html.topicEnd();

        html.topicStart("s4-qa", "qa senior", "Pytania rekrutacyjne · Sekcja 4", "4.5 Pytania z rozmów: Front-Office, OMS, SOR i FX");
        html.raw("<div class='qa-group'>\n");
        html.questionAccordion("q4-1", "[Trading System Design] Wysyłasz Cancel na zlecenie, ale w drodze powrotnej przychodzi ExecutionReport(FILLED). Jak zachowa się Twój OMS?",
                "<p>Zlecenie w OMS przechodzi w stan <code>PENDING_CANCEL</code> w momencie wysłania <code>35=F</code>, ale <strong>nie zostaje anulowane lokalnie</strong>, dopóki giełda tego nie potwierdzi! Gdy w tym oknie przyjdzie <code>Fill</code>, OMS księguje transakcję (aktualizuje pozycję i <code>filledQty</code>), przechodzi do stanu końcowego <code>FILLED</code>, a spóźniony <code>OrderCancelReject (35=9, CxlRejReason=TooLateToCancel)</code> jest bezpiecznie ignorowany bez błędu stanu.</p>");
        html.questionAccordion("q4-2", "[FX Domain] Czym jest Last Look w FX i jak wpływa na projektowanie routera SOR?",
                "<p>Na rynku FX dostawca płynności (LP) może przytrzymać agresywne zlecenie klienta przez kilka milisekund i je odrzucić, jeśli cena rynkowa w tym czasie uciekła na niekorzyść LP. Z tego powodu SOR w FX musi mierzyć historyczne <em>fill rate</em> i średni czas odpowiedzi każdego LP, mieć ścisłe timeouty i mechanizm re-routingu oraz chronić przed <em>information leakage</em>.</p>");
        html.questionAccordion("q4-3", "[FIX / Reliability] Jak zagwarantujesz brak duplikacji zleceń po restarcie OMS lub zerwaniu połączenia TCP?",
                "<p>Przez <strong>idempotencję na poziomie <code>ClOrdID</code></strong> oraz zapisywanie zdarzeń w trwałym logu (<em>Write-Ahead Log / Chronicle Queue</em>) przed wysłaniem na sieć. Na poziomie protokołu FIX używamy rosnącego <code>MsgSeqNum (34)</code> i sprawdzamy flagę <code>PossDupFlag (43=Y)</code> przy odtwarzaniu wiadomości przez <code>ResendRequest</code>.</p>");
        html.questionAccordion("q4-4", "[Algos] Jak zaimplementujesz TWAP, żeby nie zostać wykrytym przez inne algorytmy na rynku?",
                "<p>Czyste wysyłanie 100 akcji równo co 10.000 sekund jest natychmiast wykrywane przez strategie HFT (<em>algo sniffing</em>). W praktyce dodaje się losowy <em>jitter</em> do odstępu czasowego oraz lekką randomizację wielkości child ordera, a także wykorzystuje pasywne zlecenia Limit zanim przejdzie się na agresywne IOC.</p>");
        html.raw("</div>\n");
        html.topicEnd();
        html.raw("</section>\n");
    }
}
