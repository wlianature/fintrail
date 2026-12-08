package com.fintrail;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * FinTrail 主服务。
 *
 * <p>M0 阶段只有一个健康检查接口；编排（LangGraph4j）在 W5 接入。
 */
@SpringBootApplication
public class FintrailApplication {

    public static void main(String[] args) {
        SpringApplication.run(FintrailApplication.class, args);
    }
}
