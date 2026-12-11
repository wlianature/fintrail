package com.fintrail.domain;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Objects;

/**
 * 一次研究请求的输入。
 * 
 * symbol： 标识股票代码
 * asOfDate 是硬约束：晚于它披露的资料不得参与本次分析，否则就是"用未来回答过去"。
 * 对应投研里的 point-in-time（时点） 概念，避免前视偏差（look-ahead bias）——用未来信息做过去的决策。
 * sessionId 在单轮分析中允许为null
 * 
 */
public record ResearchTask(
        String symbol,
        LocalDate asOfDate,
        Mode mode,
        String question,
        String sessionId,
        Budget budget,
        String traceId) {

    public ResearchTask {
        symbol = requireText(symbol, "symbol");
        asOfDate = Objects.requireNonNull(asOfDate, "asOfDate");
        mode = Objects.requireNonNull(mode, "mode");
        question = requireText(question, "question");
        budget = Objects.requireNonNull(budget, "budget");
        traceId = requireText(traceId, "traceId");
    }

    // 默认单轮模式，默认budget
    public static ResearchTask of(String symbol, LocalDate asOfDate, String question, String traceId) {
        return new ResearchTask(symbol, asOfDate, Mode.STANDARD, question, null, Budget.defaults(), traceId);
    }

    /**
     * 为什么嵌在 task 里而不是全局配置：因为它是"这一次请求"的属性，可以被单次请求覆盖（比如评测时给更小的预算）。
     * 三个上限。超了要降级或拒答，不能继续烧 token。
     * maxToolCalls: 避免无限派工
     * maxTokens：避免上下文爆炸
     * maxWallClock： 避免工具卡死
     * 三种失败对应不同的恢复策略
     */
    public record Budget(int maxToolCalls, int maxTokens, Duration maxWallClock) {

        public Budget {
            if (maxToolCalls <= 0) {
                throw new IllegalArgumentException("maxToolCalls must be positive");
            }
            if (maxTokens <= 0) {
                throw new IllegalArgumentException("maxTokens must be positive");
            }
            Objects.requireNonNull(maxWallClock, "maxWallClock");
            if (maxWallClock.isZero() || maxWallClock.isNegative()) {
                throw new IllegalArgumentException("maxWallClock must be positive");
            }
        }

        public static Budget defaults() {
            return new Budget(20, 60_000, Duration.ofMinutes(2));
        }
    }

    private static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }
}
