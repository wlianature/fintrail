package com.fintrail.domain;

import java.time.LocalDate;
import java.util.Objects;

/**
 * 一份被引用的文件：业务身份、内容哈希、披露日期。
 *
 * <p>两个身份不能混。documentId 回答"是哪份报告"，同一报告的原版和更正版相同；
 * docHash 回答"是哪一串字节"，内容一改就变。
 *
 * <p>只用哈希，认不出同一报告的不同版本；只用 documentId，分不清引用的是哪一版。两个都要。
 */
public record DocumentRef(String documentId, String docHash, LocalDate disclosedAt) {

    public DocumentRef {
        documentId = requireText(documentId, "documentId");
        docHash = requireText(docHash, "docHash");
        disclosedAt = Objects.requireNonNull(disclosedAt, "disclosedAt");
    }

    /** 这份文件在分析时点是否已经披露。 */
    public boolean isVisibleAt(LocalDate asOfDate) {
        Objects.requireNonNull(asOfDate, "asOfDate");
        return !disclosedAt.isAfter(asOfDate);
    }

    /** 证据 ID 里用的短哈希，八位够区分。 */
    public String shortHash() {
        return docHash.length() > 8 ? docHash.substring(0, 8) : docHash;
    }

    private static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }
}
