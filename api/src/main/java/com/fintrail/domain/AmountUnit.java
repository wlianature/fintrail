package com.fintrail.domain;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * 金额单位。
 *
 * 财报里"单位：人民币千元"只印在表头一次，数据行里只有数字。
 * 切块或解析时不能把单位和数字拆开
 * 把换算因子收敛到枚举里，全项目只有 toYuan() 一个换算点。
 *
 * <p>枚举声明顺序即匹配优先级：从长到短，避免"元"先命中"千元"。
 */
public enum AmountUnit {

    HUNDRED_MILLION_YUAN("亿元", new BigDecimal("100000000")),
    MILLION_YUAN("百万元", new BigDecimal("1000000")),
    TEN_THOUSAND_YUAN("万元", new BigDecimal("10000")),
    THOUSAND_YUAN("千元", new BigDecimal("1000")),
    YUAN("元", BigDecimal.ONE);

    private final String label;
    private final BigDecimal factorToYuan;

    AmountUnit(String label, BigDecimal factorToYuan) {
        this.label = label;
        this.factorToYuan = factorToYuan;
    }

    public String label() {
        return label;
    }

    /** 换算成元。用 BigDecimal，不用 double。 */
    public BigDecimal toYuan(BigDecimal value) {
        return value.multiply(factorToYuan);
    }

    /**
     * 从"单位：人民币千元"这类表头里认出单位。
     *
     * @return 认不出时返回空，调用方应当拒绝直接使用这个数字
     */
    public static Optional<AmountUnit> fromHeader(String header) {
        if (header == null || header.isBlank()) {
            return Optional.empty();
        }
        for (AmountUnit unit : values()) {
            if (header.contains(unit.label)) {
                return Optional.of(unit);
            }
        }
        return Optional.empty();
    }
}
