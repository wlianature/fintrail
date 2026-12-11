package com.fintrail.web;

import com.fintrail.domain.Mode;
import com.fintrail.domain.ResearchTask;
import com.fintrail.engine.Pipeline;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 分析入口。
 *
 * <p>目前背后接的是假实现，返回的是固定夹具数据；换真实现时这个类不用改。
 */
@RestController
@RequestMapping("/api")
public class AnalysisController {

    private final Pipeline pipeline;

    public AnalysisController(Pipeline pipeline) {
        this.pipeline = pipeline;
    }

    @PostMapping("/analysis")
    public AnalysisResponse analyze(@Valid @RequestBody AnalysisRequest request) {
        ResearchTask task = new ResearchTask(
                request.symbol(),
                request.asOfDate(),
                Mode.STANDARD,
                request.question(),
                null,
                ResearchTask.Budget.defaults(),
                UUID.randomUUID().toString());

        return AnalysisResponse.from(task, pipeline.run(task));
    }
}
