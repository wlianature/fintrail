package com.fintrail.engine;

import static org.assertj.core.api.Assertions.assertThat;

import com.fintrail.domain.Conclusion;
import com.fintrail.domain.Plan;
import com.fintrail.domain.ResearchTask;
import com.fintrail.infra.InMemoryEvidenceRetriever;
import com.fintrail.infra.KeywordPlanner;
import com.fintrail.infra.RuleBasedConclusionWriter;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/**
 * 五段流水线的端到端测试，全部走假实现，不连中间件、不调模型。
 */
class PipelineTest {

    private Pipeline pipeline(Planner planner) {
        return new Pipeline(planner, new PlanValidator(),
                new InMemoryEvidenceRetriever(), new RuleBasedConclusionWriter());
    }

    private ResearchTask task(String question) {
        return ResearchTask.of("TEST01", LocalDate.of(2025, 4, 30), question, "trace-1");
    }

    @Test
    void runsAllStagesAndProducesCitableConclusion() {
        PipelineResult result = pipeline(new KeywordPlanner()).run(task("2024 年营收和归母净利润"));

        assertThat(result.plan().requiredMetrics()).containsExactly("营业收入", "归母净利润");
        assertThat(result.ledger().hasGaps()).isFalse();
        assertThat(result.conclusion().verdict()).isEqualTo(Conclusion.Verdict.PASS);
        assertThat(result.conclusion().claims()).hasSize(2);
        assertThat(result.trace()).extracting(PipelineResult.StageTrace::stage)
                .containsExactly("plan", "validate", "retrieve", "assemble", "write");
    }

    @Test
    void rejectsPlanWithoutAnyMetric() {
        PipelineResult result = pipeline(new KeywordPlanner()).run(task("这家公司怎么样"));

        assertThat(result.plan().requiredMetrics()).isEmpty();
        assertThat(result.ledger().isEmpty()).isTrue();
        assertThat(result.conclusion().verdict()).isEqualTo(Conclusion.Verdict.INSUFFICIENT);
        assertThat(result.conclusion().claims()).isEmpty();
        assertThat(result.conclusion().gaps().get(0)).contains("plan rejected");
        assertThat(result.trace()).extracting(PipelineResult.StageTrace::stage)
                .containsExactly("plan", "validate");
    }

    @Test
    void degradesWhenAPlannedMetricHasNoEvidence() {
        Planner curated = ignored -> Plan.of("营业收入", "归母净利润", "经营现金流");

        PipelineResult result = pipeline(curated).run(task("随便问问"));

        assertThat(result.ledger().gaps()).containsExactly("经营现金流");
        assertThat(result.conclusion().verdict()).isEqualTo(Conclusion.Verdict.DEGRADED);
        assertThat(result.conclusion().claims()).hasSize(2);
    }
}
