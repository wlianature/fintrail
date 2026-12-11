package com.fintrail.engine;

import com.fintrail.domain.Plan;
import com.fintrail.domain.ResearchTask;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;

/**
 * 计划校验：只看计划自身的性质，不判断能不能查到，也不估算要调几次工具。
 *
 * <p>目前的规则：至少一项指标、名字不能为空、不能重复。
 *
 * <p>刻意不在这里检查调用预算：指标数和调用数不是一回事——一个指标可能要查检索、定位表格、
 * 回原文核对三次，一次"读整张利润表"又能带出十几个指标。用指标数冒充调用数会误杀合法计划，
 * 而且给出"预算已经管住"的错觉。调用次数只能由执行阶段的真实计数器来管。
 *
 * <p>将来还要加：指标是否在字典里、工具是否在白名单里。
 */
public final class PlanValidator {

    public PlanCheck validate(ResearchTask task, Plan plan) {
        Objects.requireNonNull(task, "task");
        Objects.requireNonNull(plan, "plan");

        List<String> metrics = plan.requiredMetrics();
        List<String> violations = new ArrayList<>();

        if (metrics.isEmpty()) {
            violations.add("plan requires no metric");
        }

        for (String metric : metrics) {
            if (metric == null || metric.isBlank()) {
                violations.add("blank metric name in plan");
            }
        }

        if (new LinkedHashSet<>(metrics).size() != metrics.size()) {
            violations.add("duplicate metric in plan");
        }

        return new PlanCheck(plan, violations);
    }
}
