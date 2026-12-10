package com.fintrail.engine;

import com.fintrail.domain.ReportedFigure;
import com.fintrail.domain.SourceLedger;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

/**
 * 把召回结果整理成台账：哪些必需指标拿到了，哪些没拿到，涉及哪几个文档版本。
 *
 * <p>纯函数，不碰 IO，方便单测。
 */
public final class LedgerBuilder {

    private LedgerBuilder() {
    }

    /**
     * @param requiredMetrics 本次分析必须拿到的指标清单，来自规划阶段
     */
    public static SourceLedger build(List<ReportedFigure> figures, List<String> requiredMetrics) {
        Objects.requireNonNull(figures, "figures");
        Objects.requireNonNull(requiredMetrics, "requiredMetrics");

        Map<String, SourceLedger.Coverage> coverage = new LinkedHashMap<>();
        for (String metric : requiredMetrics) {
            coverage.put(metric, SourceLedger.Coverage.MISS);
        }
        for (ReportedFigure figure : figures) {
            if (coverage.containsKey(figure.metric())) {
                coverage.put(figure.metric(), SourceLedger.Coverage.HIT);
            }
        }

        List<String> gaps = new ArrayList<>();
        coverage.forEach((metric, status) -> {
            if (status == SourceLedger.Coverage.MISS) {
                gaps.add(metric);
            }
        });

        Set<Integer> docVersions = new TreeSet<>();
        for (ReportedFigure figure : figures) {
            docVersions.add(figure.source().docVersion());
        }

        return new SourceLedger(figures, coverage, gaps, docVersions);
    }
}
