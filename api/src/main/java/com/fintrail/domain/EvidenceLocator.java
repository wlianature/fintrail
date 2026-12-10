package com.fintrail.domain;

/**
 * 证据定位：这份数字来自哪份文件的哪一页、哪张表、哪几行。
 *
 * <p>ID 用hash内容地址，不用自增序号。因为重建索引后自增号会全变，之前的标注全部失效，
 * 评测就永远做不成回归。
 */
public record EvidenceLocator(String docHash, int docVersion, int page, String table, String rowRange) {

    public EvidenceLocator {
        docHash = requireText(docHash, "docHash");
        if (docVersion < 1) {
            throw new IllegalArgumentException("docVersion must be >= 1");
        }
        if (page < 1) {
            throw new IllegalArgumentException("page must be >= 1");
        }
        table = requireText(table, "table");
        rowRange = requireText(rowRange, "rowRange");
    }

    /** 形如 {@code doc:ab12cd34#v2#p87#tT3#r12-13}。
     *  为什么行号是字符串 12-13：合并单元格展开后，一个指标的值可能占两行。
     */
    public String toId() {
        String shortHash = docHash.length() > 8 ? docHash.substring(0, 8) : docHash;
        return "doc:" + shortHash + "#v" + docVersion + "#p" + page + "#t" + table + "#r" + rowRange;
    }

    private static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }
}
