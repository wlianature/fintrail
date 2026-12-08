package com.fintrail.web;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 健康检查：给容器探针与 CI 冒烟用。
 *
 * <p>刻意不暴露任何配置值（版本、连接串、模型名），公开部署时这些都属于信息泄露。
 */
@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "fintrail-api");
    }
}
