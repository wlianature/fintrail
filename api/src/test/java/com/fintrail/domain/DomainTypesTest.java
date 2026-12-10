package com.fintrail.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class DomainTypesTest {

    @Test
    void convertsUnitsToYuan() {
        assertThat(AmountUnit.THOUSAND_YUAN.toYuan(new BigDecimal("1234")))
                .isEqualByComparingTo("1234000");
        assertThat(AmountUnit.HUNDRED_MILLION_YUAN.toYuan(new BigDecimal("12.5")))
                .isEqualByComparingTo("1250000000");
        assertThat(AmountUnit.YUAN.toYuan(new BigDecimal("7")))
                .isEqualByComparingTo("7");
    }

    @Test
    void readsUnitFromTableHeader() {
        assertThat(AmountUnit.fromHeader("单位：人民币千元")).contains(AmountUnit.THOUSAND_YUAN);
        assertThat(AmountUnit.fromHeader("单位：人民币百万元")).contains(AmountUnit.MILLION_YUAN);
        assertThat(AmountUnit.fromHeader("单位：人民币亿元")).contains(AmountUnit.HUNDRED_MILLION_YUAN);
        assertThat(AmountUnit.fromHeader("")).isEmpty();
        assertThat(AmountUnit.fromHeader(null)).isEmpty();
    }

    @Test
    void buildsStableEvidenceId() {
        DocumentRef document = new DocumentRef("600519-annual-2024", "ab12cd34ef567890", LocalDate.of(2025, 4, 20));
        EvidenceLocator locator = new EvidenceLocator(document, 87, "T3", "12-13");

        assertThat(locator.toId()).isEqualTo("doc:600519-annual-2024@ab12cd34#p87#tT3#r12-13");
    }

    @Test
    void rejectsInvalidDocumentRef() {
        assertThatThrownBy(() -> new DocumentRef("  ", "ab12cd34", LocalDate.of(2025, 4, 20)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new DocumentRef("600519-annual-2024", "ab12cd34", null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void rejectsInvalidLocatorPage() {
        DocumentRef document = new DocumentRef("600519-annual-2024", "ab12cd34", LocalDate.of(2025, 4, 20));

        assertThatThrownBy(() -> new EvidenceLocator(document, 0, "T3", "1"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void keepsSameReportDifferentVersionsApart() {
        DocumentRef original = new DocumentRef("600519-annual-2024", "aaaa1111", LocalDate.of(2025, 4, 20));
        DocumentRef corrected = new DocumentRef("600519-annual-2024", "bbbb2222", LocalDate.of(2025, 6, 10));

        assertThat(original.documentId()).isEqualTo(corrected.documentId());
        assertThat(original.docHash()).isNotEqualTo(corrected.docHash());
        assertThat(original).isNotEqualTo(corrected);
    }

    @Test
    void hidesDocumentsDisclosedAfterAnalysisDate() {
        DocumentRef document = new DocumentRef("600519-annual-2024", "ab12cd34", LocalDate.of(2024, 8, 15));

        assertThat(document.isVisibleAt(LocalDate.of(2024, 8, 15))).isTrue();
        assertThat(document.isVisibleAt(LocalDate.of(2024, 8, 14))).isFalse();
    }

    @Test
    void rejectsBlankSymbol() {
        assertThatThrownBy(() -> ResearchTask.of("  ", LocalDate.of(2025, 4, 30), "q", "trace-1"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNonPositiveBudget() {
        assertThatThrownBy(() -> new ResearchTask.Budget(0, 1000, Duration.ofSeconds(1)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void refusesConclusionThatContradictsVerdict() {
        assertThatThrownBy(() -> new Conclusion(
                List.of(new Conclusion.Claim("营收 1000 亿元", List.of("F1"), List.of("doc:ab12cd34"), 0.9)),
                Conclusion.Verdict.INSUFFICIENT,
                List.of(),
                List.of("毛利率"),
                Conclusion.Cost.zero()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("INSUFFICIENT");
    }
}
