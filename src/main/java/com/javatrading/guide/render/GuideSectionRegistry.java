package com.javatrading.guide.render;

import com.javatrading.guide.render.sections.ConcurrencySection;
import com.javatrading.guide.render.sections.CoreJavaSection;
import com.javatrading.guide.render.sections.LowLatencySection;
import com.javatrading.guide.render.sections.NiceToHaveSection;
import com.javatrading.guide.render.sections.RecruitmentSection;
import com.javatrading.guide.render.sections.TradingSystemsSection;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Registry holding the ordered collection of {@link GuideSection} implementations.
 */
public final class GuideSectionRegistry {

    private final List<GuideSection> sections;

    public GuideSectionRegistry(List<GuideSection> sections) {
        this.sections = Collections.unmodifiableList(sections);
    }

    public static GuideSectionRegistry defaultRegistry() {
        return new GuideSectionRegistry(Arrays.asList(
                new CoreJavaSection(),
                new ConcurrencySection(),
                new LowLatencySection(),
                new TradingSystemsSection(),
                new NiceToHaveSection(),
                new RecruitmentSection()
        ));
    }

    public List<GuideSection> sections() {
        return sections;
    }
}
