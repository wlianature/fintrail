package com.fintrail.infra;

import com.fintrail.domain.AmountUnit;
import com.fintrail.domain.DocumentRef;
import com.fintrail.domain.EvidenceLocator;
import com.fintrail.domain.ReportedFigure;
import com.fintrail.domain.ResearchTask;
import com.fintrail.domain.Scope;
import com.fintrail.engine.EvidenceRetriever;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 检索层的假实现：只认 TEST01，返回两条固定事实。
 *
 * <p>数字是测试夹具，故意取整数，避免被误当成真实财报数据。
 * 向量库就绪后，这个类只保留给单测用。
 */
public class InMemoryEvidenceRetriever implements EvidenceRetriever {

    static final String FIXTURE_SYMBOL = "TEST01";

    @Override
    public List<ReportedFigure> retrieve(ResearchTask task) {
        if (!FIXTURE_SYMBOL.equals(task.symbol())) {
            return List.of();
        }

        DocumentRef document = new DocumentRef("TEST01-annual-2024", "ab12cd34ef567890", LocalDate.of(2025, 4, 20));
        EvidenceLocator source = new EvidenceLocator(document, 87, "T3", "12-13");

        return List.of(
                figure(task, "F1", "营业收入", "1000.00", source),
                figure(task, "F2", "归母净利润", "500.00", source));
    }

    private ReportedFigure figure(ResearchTask task, String id, String metric, String value,
                                  EvidenceLocator source) {
        return new ReportedFigure(
                id,
                task.symbol(),
                metric,
                "2024FY",
                Scope.CONSOLIDATED,
                new BigDecimal(value),
                AmountUnit.HUNDRED_MILLION_YUAN,
                value,
                source,
                ReportedFigure.ExtractionMethod.RULE,
                ReportedFigure.VerificationStatus.SUPPORTED,
                task.asOfDate());
    }
}
