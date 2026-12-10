package com.fintrail.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * 财报里披露的一个数字。
 *
 * <p>metric 用规范名（如"归母净利润"），rawText 保留原文写法。两个都留：口径有争议时能回溯到原句。
 */
public record ReportedFigure(
        String figureId,
        String symbol,
        String metric,
        String period,
        Scope scope,
        BigDecimal value,
        AmountUnit unit,
        String rawText,
        EvidenceLocator source,
        ExtractionMethod extractedBy,
        VerificationStatus verification,
        LocalDate asOfDate) {

    public ReportedFigure {
        figureId = requireText(figureId, "figureId");
        symbol = requireText(symbol, "symbol");
        metric = requireText(metric, "metric");
        period = requireText(period, "period");
        scope = Objects.requireNonNull(scope, "scope");
        value = Objects.requireNonNull(value, "value");
        unit = Objects.requireNonNull(unit, "unit");
        rawText = requireText(rawText, "rawText");
        source = Objects.requireNonNull(source, "source");
        extractedBy = Objects.requireNonNull(extractedBy, "extractedBy");
        verification = Objects.requireNonNull(verification, "verification");
        asOfDate = Objects.requireNonNull(asOfDate, "asOfDate");
    }

    /** 换算成元之后的值。跨单位比较必须先过这一步。 */
    public BigDecimal valueInYuan() {
        return unit.toYuan(value);
    }

    public ReportedFigure withVerification(VerificationStatus status) {
        return new ReportedFigure(figureId, symbol, metric, period, scope, value, unit, rawText,
                source, extractedBy, Objects.requireNonNull(status, "status"), asOfDate);
    }

    /** 数字是怎么来的：规则抽取还是模型抽取。前者可复现，后者要额外核验。
     *  表格线清晰时走规则（坐标已知），PDF 是扫描件或者表格线识别失败时走模型。规则抽取的结果可以直接信，模型抽取的必须再核一遍。
     */
    public enum ExtractionMethod {
        RULE,
        LLM
    }

    /** 核验状态。UNCHECKED 表示还没跑校验，不能直接进结论主文。 
     *  四种情况——还没查、查过一致、查过矛盾、查不了（比如原文是图片没法比对）。
     *  四种情况下游处理完全不同：没查要重试，矛盾要打回重检，查不了直接降级展示。
    */
    public enum VerificationStatus {
        UNCHECKED,
        SUPPORTED,
        CONTRADICTED,
        UNVERIFIED
    }

    private static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }
}
