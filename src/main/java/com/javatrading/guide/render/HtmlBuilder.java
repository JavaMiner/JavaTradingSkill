package com.javatrading.guide.render;

import java.util.Objects;

/**
 * Fluent Builder for constructing safe, escaped HTML fragments without external templating libraries.
 */
public final class HtmlBuilder {

    private final StringBuilder sb;

    /**
     * Creates a builder with the given initial buffer capacity.
     *
     * @param initialCapacity initial {@link StringBuilder} capacity
     */
    public HtmlBuilder(int initialCapacity) {
        this.sb = new StringBuilder(initialCapacity);
    }

    /**
     * Appends raw (already-safe) HTML without escaping.
     *
     * @param html raw HTML fragment
     * @return this builder for chaining
     */
    public HtmlBuilder raw(String html) {
        sb.append(html);
        return this;
    }

    /**
     * Appends HTML-escaped text.
     *
     * @param text text to escape and append
     * @return this builder for chaining
     */
    public HtmlBuilder escaped(String text) {
        sb.append(escapeHtml(text));
        return this;
    }

    /**
     * Appends a section header block (eyebrow, title, subtitle).
     *
     * @return this builder for chaining
     */
    public HtmlBuilder sectionHeader(String eyebrow, String title, String subtitle) {
        sb.append("  <div class='section-header'>\n");
        sb.append("    <div class='section-num'>").append(escapeHtml(eyebrow)).append("</div>\n");
        sb.append("    <h2>").append(escapeHtml(title)).append("</h2>\n");
        sb.append("    <p class='section-sub'>").append(escapeHtml(subtitle)).append("</p>\n");
        sb.append("  </div>\n");
        return this;
    }

    /**
     * Opens a topic card with its header and completion checkbox.
     *
     * @return this builder for chaining
     */
    public HtmlBuilder topicStart(String id, String tags, String pillText, String title) {
        sb.append("  <article class='topic-card' data-topic-id='").append(escapeHtml(id))
          .append("' data-tags='").append(escapeHtml(tags)).append("'>\n");
        sb.append("    <div class='topic-top'>\n");
        sb.append("      <div class='topic-title-wrap'>\n");
        sb.append("        <span class='pill pill-primary'>").append(escapeHtml(pillText)).append("</span>\n");
        sb.append("        <h3>").append(escapeHtml(title)).append("</h3>\n");
        sb.append("      </div>\n");
        sb.append("      <label class='topic-check-label'><input type='checkbox' class='topic-check' data-check-id='")
          .append(escapeHtml(id)).append("'> <span>Opanowane</span></label>\n");
        sb.append("    </div>\n");
        return this;
    }

    /**
     * Closes the current topic card.
     *
     * @return this builder for chaining
     */
    public HtmlBuilder topicEnd() {
        sb.append("  </article>\n");
        return this;
    }

    /**
     * Appends a Java code block with a copy button (code is HTML-escaped).
     *
     * @return this builder for chaining
     */
    public HtmlBuilder javaCodeBlock(String id, String title, String rawJavaCode) {
        sb.append("    <div class='code-wrap'>\n");
        sb.append("      <div class='code-header'><span>").append(escapeHtml(title))
          .append("</span><button class='copy-btn' type='button' data-copy-target='").append(escapeHtml(id))
          .append("'>Kopiuj kod</button></div>\n");
        sb.append("      <pre><code class='language-java' id='").append(escapeHtml(id)).append("'>")
          .append(escapeHtml(rawJavaCode)).append("</code></pre>\n");
        sb.append("    </div>\n");
        return this;
    }

    /**
     * Appends a Q&amp;A accordion item (question is escaped, answer is trusted HTML).
     *
     * @return this builder for chaining
     */
    public HtmlBuilder questionAccordion(String id, String questionTitle, String answerHtml) {
        sb.append("      <details class='qa-item' id='").append(escapeHtml(id)).append("'>\n");
        sb.append("        <summary><span>").append(escapeHtml(questionTitle)).append("</span></summary>\n");
        sb.append("        <div class='qa-answer'>").append(answerHtml).append("</div>\n");
        sb.append("      </details>\n");
        return this;
    }

    @Override
    public String toString() {
        return sb.toString();
    }

    /**
     * Escapes the five HTML-special characters ({@code & < > " '}) in the given text.
     *
     * @param input text to escape (must not be null)
     * @return the escaped text
     */
    public static String escapeHtml(String input) {
        Objects.requireNonNull(input, "input must not be null");
        StringBuilder out = new StringBuilder(input.length() + 16);
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c == '&') {
                out.append("&amp;");
            } else if (c == '<') {
                out.append("&lt;");
            } else if (c == '>') {
                out.append("&gt;");
            } else if (c == '"') {
                out.append("&quot;");
            } else if (c == '\'') {
                out.append("&#39;");
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }
}
