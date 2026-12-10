package com.fintrail.infra;

import com.fintrail.domain.Conclusion;
import com.fintrail.domain.ReportedFigure;
import com.fintrail.domain.ResearchTask;
import com.fintrail.domain.SourceLedger;
import com.fintrail.engine.ConclusionWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * 不调用模型的假实现：把台账里每条事实拼成一句带引用的话。
 *
 * <p>它的作用是证明"结论只能来自台账"这条约束在代码里成立——台账空的时候它只会拒答，
 * 不会生成任何文字。
 */
public class RuleBasedConclusionWriter implements ConclusionWriter {

    @Override
    public Conclusion write(ResearchTask task, SourceLedger ledger) {
        if (ledger.isEmpty()) {
            List<String> gaps = ledger.gaps().isEmpty() ? List.of("no evidence retrieved") : ledger.gaps();
            return new Conclusion(List.of(), Conclusion.Verdict.INSUFFICIENT, List.of(), gaps,
                    Conclusion.Cost.zero());
        }

        List<Conclusion.Claim> claims = new ArrayList<>();
        for (ReportedFigure figure : ledger.figures()) {
            String text = "%s %s（%s）为 %s %s".formatted(
                    figure.metric(),
                    figure.period(),
                    figure.scope().label(),
                    figure.value().toPlainString(),
                    figure.unit().label());

            double confidence = figure.verification() == ReportedFigure.VerificationStatus.SUPPORTED ? 0.9 : 0.5;

            claims.add(new Conclusion.Claim(
                    text,
                    List.of(figure.figureId()),
                    List.of(figure.source().toId()),
                    confidence));
        }

        Conclusion.Verdict verdict = ledger.hasGaps() ? Conclusion.Verdict.DEGRADED : Conclusion.Verdict.PASS;

        return new Conclusion(claims, verdict, List.of(), ledger.gaps(), Conclusion.Cost.zero());
    }
}
