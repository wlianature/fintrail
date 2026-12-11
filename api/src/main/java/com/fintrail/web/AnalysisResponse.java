package com.fintrail.web;

import com.fintrail.domain.Conclusion;
import com.fintrail.domain.ResearchTask;
import com.fintrail.engine.PipelineResult;
import java.time.LocalDate;
import java.util.List;

/**
 * 分析结果的外部形状。
 *
 * <p>不直接返回 domain 对象：domain 里有 docHash、行号这类内部细节，接口只给前端当场要用的字段。
 */
public record AnalysisResponse(
        String symbol,
        LocalDate asOfDate,
        List<String> plannedMetrics,
        String verdict,
        List<ClaimView> claims,
        List<String> gaps,
        List<TraceView> trace,
        long totalMillis) {

    public record ClaimView(String text, List<String> figureIds, List<String> evidenceIds, double confidence) {
    }

    public record TraceView(String stage, long millis, String detail) {
    }

    public static AnalysisResponse from(ResearchTask task, PipelineResult result) {
        Conclusion conclusion = result.conclusion();
        return new AnalysisResponse(
                task.symbol(),
                task.asOfDate(),
                result.plan().requiredMetrics(),
                conclusion.verdict().name(),
                conclusion.claims().stream()
                        .map(claim -> new ClaimView(claim.text(), claim.figureIds(), claim.evidenceIds(),
                                claim.confidence()))
                        .toList(),
                conclusion.gaps(),
                result.trace().stream()
                        .map(trace -> new TraceView(trace.stage(), trace.took().toMillis(), trace.detail()))
                        .toList(),
                result.totalTook().toMillis());
    }
}
