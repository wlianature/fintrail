package com.fintrail.engine;

import com.fintrail.domain.Plan;
import java.util.List;
import java.util.Objects;

/**
 * 计划校验结果。违规原因为空表示通过。
 */
public record PlanCheck(Plan plan, List<String> violations) {

    public PlanCheck {
        plan = Objects.requireNonNull(plan, "plan");
        violations = List.copyOf(violations);
    }

    public boolean isValid() {
        return violations.isEmpty();
    }
}
