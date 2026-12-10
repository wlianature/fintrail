package com.fintrail.domain;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 来源台账：本次分析拿到的全部事实，加上"哪些指标没拿到"的记账。
 *
 *  figures: 需要的指标清单
 *  coverage：key 是指标，标识指标数据是否拿到
 *  gaps：还有哪些没拿到，评测时用于算缺口召回率
 *  documents：本次引用到的文件（哈希 + 版本 + 披露日期），用于验证时点过滤
 */
public record SourceLedger(
        List<ReportedFigure> figures,
        Map<String, Coverage> coverage,
        List<String> gaps,
        Set<DocumentRef> documents) {

    public SourceLedger {
        figures = List.copyOf(figures);
        coverage = Map.copyOf(coverage);
        gaps = List.copyOf(gaps);
        documents = Set.copyOf(documents);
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

    /** 本次引用的文件是否都在分析时点之前披露。 */
    public boolean allDisclosedBy(LocalDate asOfDate) {
        return documents.stream().allMatch(document -> document.isVisibleAt(asOfDate));
    }

    /** 某个必需指标是否召回到。 */
    public enum Coverage {
        HIT,
        MISS
    }
}
