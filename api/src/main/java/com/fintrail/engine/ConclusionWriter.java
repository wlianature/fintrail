package com.fintrail.engine;

import com.fintrail.domain.Conclusion;
import com.fintrail.domain.ResearchTask;
import com.fintrail.domain.SourceLedger;

/**
 * 写结论。
 *
 * <p>输入只有任务和台账。台账里没有的东西不允许出现在输出里——这条约束由实现负责，
 * 但 {@link Conclusion} 的构造器会再兜一层：每句话必须带事实 ID 和证据 ID。
 */
public interface ConclusionWriter {

    Conclusion write(ResearchTask task, SourceLedger ledger);
}
