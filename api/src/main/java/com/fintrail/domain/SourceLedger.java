package com.fintrail.domain;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 来源台账：本次分析拿到的全部事实，加上"哪些指标没拿到"的记账。
 *
 *  figures: 需要的指标清单
 *  coverage：key 是指标，标识指标数据是否拿到
 *  gaps：还有哪些没拿到，评测时用于算缺口召回率
 */
public record SourceLedger(
        List<ReportedFigure> figures,
        Map<String, Coverage> coverage,
        List<String> gaps,
        Set<Integer> docVersions) {

    public SourceLedger {
        figures = List.copyOf(figures);
        coverage = Map.copyOf(coverage);
        gaps = List.copyOf(gaps);
        docVersions = Set.copyOf(docVersions);
    }

    public static SourceLedger empty() {
        return new SourceLedger(List.of(), Map.of(), List.of(), Set.of());
    }

    public boolean hasGaps() {
        return !gaps.isEmpty();
    }

    public boolean isEmpty() {
        return figures.isEmpty();
    }

    public List<ReportedFigure> figuresFor(String metric) {
        return figures.stream().filter(f -> f.metric().equals(metric)).toList();
    }

    /** 某个必需指标是否召回到。 */
    public enum Coverage {
        HIT,
        MISS
    }
}
