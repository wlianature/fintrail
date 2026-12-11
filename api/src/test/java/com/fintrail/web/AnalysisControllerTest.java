package com.fintrail.web;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 接口端到端测试：走真实装配的流水线，不打 mock。
 *
 * <p>整个请求链路（JSON 解析 → 五段流水线 → JSON 序列化）都真的跑一遍。
 */
@SpringBootTest
@AutoConfigureMockMvc
class AnalysisControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void answersWithCitations() throws Exception {
        String body = """
                {"symbol":"TEST01","asOfDate":"2025-04-30","question":"2024 年营收和归母净利润"}
                """;

        mockMvc.perform(post("/api/analysis").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.symbol").value("TEST01"))
                .andExpect(jsonPath("$.plannedMetrics", hasSize(2)))
                .andExpect(jsonPath("$.verdict").value("PASS"))
                .andExpect(jsonPath("$.claims", hasSize(2)))
                .andExpect(jsonPath("$.claims[0].figureIds", hasSize(1)))
                .andExpect(jsonPath("$.claims[0].evidenceIds[0]", startsWith("doc:")))
                .andExpect(jsonPath("$.gaps", hasSize(0)))
                .andExpect(jsonPath("$.trace", hasSize(5)));
    }

    @Test
    void refusesWhenTheQuestionHasNoMetric() throws Exception {
        String body = """
                {"symbol":"TEST01","asOfDate":"2025-04-30","question":"这家公司怎么样"}
                """;

        mockMvc.perform(post("/api/analysis").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verdict").value("INSUFFICIENT"))
                .andExpect(jsonPath("$.claims", hasSize(0)))
                .andExpect(jsonPath("$.gaps[0]", startsWith("plan rejected")))
                .andExpect(jsonPath("$.trace", hasSize(2)));
    }

    @Test
    void rejectsRequestWithoutSymbol() throws Exception {
        String body = """
                {"symbol":"","asOfDate":"2025-04-30","question":"营收多少"}
                """;

        mockMvc.perform(post("/api/analysis").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }
}
