package com.fintrail.engine;

import com.fintrail.domain.Conclusion;
import com.fintrail.domain.Plan;
import com.fintrail.domain.SourceLedger;
import java.time.Duration;
import java.util.List;
import java.util.Objects;

/**
 * 一次流水线的完整结果：计划、台账、结论，加上每段的耗时。
 *
 * <p>不管成功还是失败，结论字段一定不为空。拒答也是一种结论，不是异常。
 */
public record PipelineResult(
        Plan plan,
        SourceLedger ledger,
        Conclusion conclusion,
        List<StageTrace> trace) {

    public PipelineResult {
        plan = Objects.requireNonNull(plan, "plan");
        ledger = Objects.requireNonNull(ledger, "ledger");
        conclusion = Objects.requireNonNull(conclusion, "conclusion");
        trace = List.copyOf(trace);
    }

    public Duration totalTook() {
        return trace.stream().map(StageTrace::took).reduce(Duration.ZERO, Duration::plus);
    }

    /** 一段流水线的耗时。detail 放这一段的简短说明，便于排查。 */
    public record StageTrace(String stage, Duration took, String detail) {

        public StageTrace {
            if (stage == null || stage.isBlank()) {
                throw new IllegalArgumentException("stage must not be blank");
            }
            took = Objects.requireNonNull(took, "took");
            detail = detail == null ? "" : detail;
        }
    }
}
