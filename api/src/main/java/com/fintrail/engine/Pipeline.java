package com.fintrail.engine;

import com.fintrail.domain.Conclusion;
import com.fintrail.domain.Plan;
import com.fintrail.domain.ReportedFigure;
import com.fintrail.domain.ResearchTask;
import com.fintrail.domain.SourceLedger;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * 五段式流水线：规划 → 校验 → 工具执行 → 证据整理 → 生成。
 *
 * <p>除了证据整理是纯函数，其余四段都是接口。编排只认接口，所以整条链路在没有 Milvus、
 * 没有模型的情况下也能跑通。
 *
 * <p>不管成功还是失败都会返回一个结论。计划不可执行时返回 INSUFFICIENT 并写明原因，
 * 而不是抛异常——拒答是正常输出，不是错误。
 */
public final class Pipeline {

    private final Planner planner;
    private final PlanValidator validator;
    private final EvidenceRetriever retriever;
    private final ConclusionWriter writer;

    public Pipeline(Planner planner, PlanValidator validator, EvidenceRetriever retriever,
                    ConclusionWriter writer) {
        this.planner = Objects.requireNonNull(planner, "planner");
        this.validator = Objects.requireNonNull(validator, "validator");
        this.retriever = Objects.requireNonNull(retriever, "retriever");
        this.writer = Objects.requireNonNull(writer, "writer");
    }

    public PipelineResult run(ResearchTask task) {
        Objects.requireNonNull(task, "task");
        List<PipelineResult.StageTrace> trace = new ArrayList<>();

        Plan plan = measure(trace, "plan", () -> planner.plan(task),
                value -> value.requiredMetrics().size() + " metrics");

        PlanCheck check = measure(trace, "validate", () -> validator.validate(task, plan),
                value -> value.isValid() ? "ok" : String.join("; ", value.violations()));

        if (!check.isValid()) {
            Conclusion rejected = new Conclusion(
                    List.of(),
                    Conclusion.Verdict.INSUFFICIENT,
                    List.of(),
                    List.of("plan rejected: " + String.join("; ", check.violations())),
                    Conclusion.Cost.zero());
            return new PipelineResult(plan, SourceLedger.empty(), rejected, trace);
        }

        List<ReportedFigure> figures = measure(trace, "retrieve", () -> retriever.retrieve(task),
                value -> value.size() + " figures");

        SourceLedger ledger = measure(trace, "assemble",
                () -> LedgerBuilder.build(figures, plan.requiredMetrics()),
                value -> value.gaps().isEmpty() ? "complete" : "gaps: " + String.join(",", value.gaps()));

        Conclusion conclusion = measure(trace, "write", () -> writer.write(task, ledger),
                value -> value.verdict().name());

        return new PipelineResult(plan, ledger, conclusion, trace);
    }

    private static <T> T measure(List<PipelineResult.StageTrace> trace, String stage,
                                 Supplier<T> action, Function<T, String> describe) {
        long startedAt = System.nanoTime();
        T value = action.get();
        long elapsedNanos = System.nanoTime() - startedAt;
        trace.add(new PipelineResult.StageTrace(stage, Duration.ofNanos(elapsedNanos), describe.apply(value)));
        return value;
    }
}
