package com.fintrail.engine;

import static org.assertj.core.api.Assertions.assertThat;

import com.fintrail.domain.Conclusion;
import com.fintrail.domain.ReportedFigure;
import com.fintrail.domain.ResearchTask;
import com.fintrail.domain.SourceLedger;
import com.fintrail.infra.InMemoryEvidenceRetriever;
import com.fintrail.infra.RuleBasedConclusionWriter;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * 契约层的连通性测试：检索 -> 台账 -> 结论。
 *
 * <p>这里不连 Milvus、不调模型，验证的是"编排层只依赖接口"这件事成立。
 */
class PipelineContractTest {

    private final EvidenceRetriever retriever = new InMemoryEvidenceRetriever();
    private final ConclusionWriter writer = new RuleBasedConclusionWriter();

    private ResearchTask task(String symbol) {
        return ResearchTask.of(symbol, LocalDate.of(2025, 4, 30), "2024 年营收和归母净利润", "trace-1");
    }

    @Test
    void marksMissingMetricsAsGaps() {
        ResearchTask task = task("TEST01");
        List<ReportedFigure> figures = retriever.retrieve(task);

        SourceLedger ledger = LedgerBuilder.build(figures, List.of("营业收入", "归母净利润", "毛利率"));

        assertThat(ledger.figures()).hasSize(2);
        assertThat(ledger.coverage()).containsEntry("营业收入", SourceLedger.Coverage.HIT);
        assertThat(ledger.coverage()).containsEntry("毛利率", SourceLedger.Coverage.MISS);
        assertThat(ledger.gaps()).containsExactly("毛利率");
        assertThat(ledger.documents()).hasSize(1);
        assertThat(ledger.documents()).allSatisfy(document -> {
            assertThat(document.documentId()).isEqualTo("TEST01-annual-2024");
            assertThat(document.isVisibleAt(task.asOfDate())).isTrue();
        });
        assertThat(ledger.allDisclosedBy(task.asOfDate())).isTrue();
        assertThat(ledger.hasGaps()).isTrue();
    }

    @Test
    void everyClaimCitesFigureAndEvidence() {
        ResearchTask task = task("TEST01");
        SourceLedger ledger = LedgerBuilder.build(
                retriever.retrieve(task), List.of("营业收入", "归母净利润", "毛利率"));

        Conclusion conclusion = writer.write(task, ledger);

        assertThat(conclusion.verdict()).isEqualTo(Conclusion.Verdict.DEGRADED);
        assertThat(conclusion.claims()).hasSize(2);
        assertThat(conclusion.claims()).allSatisfy(claim -> {
            assertThat(claim.figureIds()).isNotEmpty();
            assertThat(claim.evidenceIds()).isNotEmpty();
            assertThat(claim.evidenceIds().get(0)).startsWith("doc:");
        });
        assertThat(conclusion.gaps()).containsExactly("毛利率");
    }

    @Test
    void returnsInsufficientWhenNothingIsRetrieved() {
        ResearchTask task = task("UNKNOWN");
        SourceLedger ledger = LedgerBuilder.build(retriever.retrieve(task), List.of("营业收入"));

        Conclusion conclusion = writer.write(task, ledger);

        assertThat(conclusion.verdict()).isEqualTo(Conclusion.Verdict.INSUFFICIENT);
        assertThat(conclusion.claims()).isEmpty();
        assertThat(conclusion.gaps()).containsExactly("营业收入");
    }
}
