package com.fintrail.domain;

import java.util.Objects;

/**
 * 证据定位：这份数字来自哪份文件的哪一页、哪张表、哪几行。
 *
 * <p>ID 用hash内容地址，不用自增序号。因为重建索引后自增号会全变，之前的标注全部失效，
 * 评测就永远做不成回归。
 */
public record EvidenceLocator(DocumentRef document, int page, String table, String rowRange) {

    public EvidenceLocator {
        document = Objects.requireNonNull(document, "document");
        if (page < 1) {
            throw new IllegalArgumentException("page must be >= 1");
        }
        table = requireText(table, "table");
        rowRange = requireText(rowRange, "rowRange");
    }

    /** 形如 {@code doc:600519-annual-2024@ab12cd34#p87#tT3#r12-13}。
     *  前面是报告血缘，后面是这一版的短哈希；两个都要，否则分不清是哪一版。
     *  为什么行号是字符串 12-13：合并单元格展开后，一个指标的值可能占两行。
     */
    public String toId() {
        return "doc:" + document.documentId() + "@" + document.shortHash()
                + "#p" + page + "#t" + table + "#r" + rowRange;
    }

    private static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }
}
