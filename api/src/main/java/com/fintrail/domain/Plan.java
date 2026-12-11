package com.fintrail.domain;

import java.util.List;

/**
 * 规划产物：这次分析要查哪些指标。
 *
 * 计划是否可用由校验阶段判断
 */
public record Plan(List<String> requiredMetrics) {

    public Plan {
        requiredMetrics = List.copyOf(requiredMetrics);
    }

    public static Plan of(String... metrics) {
        return new Plan(List.of(metrics));
    }
}
