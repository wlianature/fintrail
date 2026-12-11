package com.fintrail.domain;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Objects;

/**
 * 最终结论。研报结论有固定结构：观点、依据、分歧、不确定性。
 * 对应下来就是 claims、引用、conflicts、gaps，再加一个整体状态 verdict 和本次成本。
 *
 * <p>这里用构造器强制一条规则：拒答（INSUFFICIENT）时不许带任何结论句；给结论时每一句都必须带
 * 事实 ID 和证据 ID。规则写在类型里，而不是写在 review 清单里。
 */
public record Conclusion(
        List<Claim> claims,
        Verdict verdict,
        List<Conflict> conflicts,
        List<String> gaps,
        Cost cost) {

    public Conclusion {
        claims = List.copyOf(claims);
        verdict = Objects.requireNonNull(verdict, "verdict");
        conflicts = List.copyOf(conflicts);
        gaps = List.copyOf(gaps);
        cost = Objects.requireNonNull(cost, "cost");

        // 构造器那三条规则：拒答时不许有 claim、PASS 必须有 claim、每条 claim 必须带两类 ID
        if (verdict == Verdict.INSUFFICIENT) {
            if (!claims.isEmpty()) {
                throw new IllegalArgumentException("INSUFFICIENT must not carry claims");
            }
            if (gaps.isEmpty()) {
                throw new IllegalArgumentException("INSUFFICIENT must list what is missing");
            }
        } else if (claims.isEmpty()) {
            throw new IllegalArgumentException(verdict + " must carry at least one claim");
        }

        for (Claim claim : claims) {
            if (claim.figureIds().isEmpty()) {
                throw new IllegalArgumentException("claim must cite at least one figure: " + claim.text());
            }
            if (claim.evidenceIds().isEmpty()) {
                throw new IllegalArgumentException("claim must cite at least one evidence: " + claim.text());
            }
        }
    }

    /** 一条结论句，以及它引用的数字和出处。 */
    //TODO： confidence 字段的计算方式，后面再确定
    public record Claim(String text, List<String> figureIds, List<String> evidenceIds, double confidence) {

        public Claim {
            text = requireText(text, "text");
            figureIds = List.copyOf(figureIds);
            evidenceIds = List.copyOf(evidenceIds);
            if (confidence < 0 || confidence > 1) {
                throw new IllegalArgumentException("confidence must be within [0, 1]");
            }
        }
    }

    /** 专家之间结论不一致时留下来，连同裁决理由。不许静默择一。 */
    public record Conflict(String topic, List<String> figureIds, String resolution) {

        public Conflict {
            topic = requireText(topic, "topic");
            figureIds = List.copyOf(figureIds);
            resolution = requireText(resolution, "resolution");
        }
    }

    /** 本次调用的成本流水。 */
    public record Cost(int inputTokens, int outputTokens, int calls, Duration wallClock, BigDecimal amountCny) {

        public Cost {
            if (inputTokens < 0 || outputTokens < 0 || calls < 0) {
                throw new IllegalArgumentException("token and call counts must not be negative");
            }
            Objects.requireNonNull(wallClock, "wallClock");
            Objects.requireNonNull(amountCny, "amountCny");
            if (amountCny.signum() < 0) {
                throw new IllegalArgumentException("amountCny must not be negative");
            }
        }

        public static Cost zero() {
            return new Cost(0, 0, 0, Duration.ZERO, BigDecimal.ZERO);
        }
    }

    /** 三态：
     *      正常、 # 所有的指标都有对应的evidence
     *      降级（有字段没核实）# 部分指标没有抽取到，gaps不为空
     *      证据不足（拒答） # 没有任何claims
     **/
    public enum Verdict {
        PASS,
        DEGRADED,
        INSUFFICIENT
    }

    private static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }
}
