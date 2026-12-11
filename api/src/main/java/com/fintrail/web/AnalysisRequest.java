package com.fintrail.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * 一次分析请求。
 *
 * <p>traceId 和预算由服务端决定，不接受客户端传入——否则调用方可以把预算调到无限。
 */
public record AnalysisRequest(
        @NotBlank String symbol,
        @NotNull LocalDate asOfDate,
        @NotBlank String question) {
}
