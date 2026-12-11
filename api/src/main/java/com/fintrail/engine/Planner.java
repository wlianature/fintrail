package com.fintrail.engine;

import com.fintrail.domain.Plan;
import com.fintrail.domain.ResearchTask;

/**
 * 把问题拆成要查的指标。
 *
 * <p>规划阶段只产出计划，不调用任何工具——计划和执行分开，执行器才不会一边查一边改主意。
 */
public interface Planner {

    Plan plan(ResearchTask task);
}
