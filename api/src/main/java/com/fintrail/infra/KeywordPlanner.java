package com.fintrail.infra;

import com.fintrail.domain.Plan;
import com.fintrail.domain.ResearchTask;
import com.fintrail.engine.Planner;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 规则版规划器：按关键词把问题映射成规范指标名。
 *
 * <p>真实实现要调用模型，这里只做确定性映射，用来在没有模型的情况下把流水线跑通。
 *
 * <p>问题里一个指标词都没有时返回空计划，交给校验阶段拒掉。
 */
public class KeywordPlanner implements Planner {

    private static final Map<String, String> ALIASES;

    static {
        Map<String, String> aliases = new LinkedHashMap<>();
        aliases.put("营收", "营业收入");
        aliases.put("营业收入", "营业收入");
        aliases.put("收入", "营业收入");
        aliases.put("归母净利润", "归母净利润");
        aliases.put("净利润", "归母净利润");
        aliases.put("毛利率", "毛利率");
        ALIASES = Collections.unmodifiableMap(aliases);
    }

    @Override
    public Plan plan(ResearchTask task) {
        Set<String> metrics = new LinkedHashSet<>();
        for (Map.Entry<String, String> alias : ALIASES.entrySet()) {
            if (task.question().contains(alias.getKey())) {
                metrics.add(alias.getValue());
            }
        }
        return new Plan(List.copyOf(metrics));
    }
}
