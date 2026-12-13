package com.javatrading.guide.render;

/**
 * Strategy / Composite component representing a single curriculum section
 * in the interactive interview guide.
 */
public interface GuideSection {

    String id();

    String navLabel();

    void render(HtmlBuilder html);
}
