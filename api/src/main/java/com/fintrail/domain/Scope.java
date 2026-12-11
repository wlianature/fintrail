package com.fintrail.domain;

/**
 * 报表口径。
 * 用于区分 合并资产负债表 和 母公司资产负债表
 */
public enum Scope {

    CONSOLIDATED("合并"),
    PARENT_COMPANY("母公司");

    private final String label;

    Scope(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
