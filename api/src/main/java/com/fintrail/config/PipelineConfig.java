package com.fintrail.config;

import com.fintrail.engine.ConclusionWriter;
import com.fintrail.engine.EvidenceRetriever;
import com.fintrail.engine.Pipeline;
import com.fintrail.engine.PlanValidator;
import com.fintrail.engine.Planner;
import com.fintrail.infra.InMemoryEvidenceRetriever;
import com.fintrail.infra.KeywordPlanner;
import com.fintrail.infra.RuleBasedConclusionWriter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 装配流水线。
 *
 * <p>现在四段都用假实现，所以不需要 Milvus 和模型就能跑。换成真实实现时只改这里。
 */
@Configuration
public class PipelineConfig {

    @Bean
    public Planner planner() {
        return new KeywordPlanner();
    }

    @Bean
    public EvidenceRetriever evidenceRetriever() {
        return new InMemoryEvidenceRetriever();
    }

    @Bean
    public ConclusionWriter conclusionWriter() {
        return new RuleBasedConclusionWriter();
    }

    @Bean
    public Pipeline pipeline(Planner planner, EvidenceRetriever retriever, ConclusionWriter writer) {
        return new Pipeline(planner, new PlanValidator(), retriever, writer);
    }
}
