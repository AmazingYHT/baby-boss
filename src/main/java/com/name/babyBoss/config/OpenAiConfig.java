package com.name.babyBoss.config;

import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Data
@Configuration
@ConfigurationProperties(prefix = "openai")
public class OpenAiConfig {
    private String apiKey;
    private String baseUrl = "https://api.openai.com/v1";
    private String model = "gpt-3.5-turbo";
    private Integer timeout = 30000;

    @PostConstruct
    public void init() {
        // 自动清理 YAML 中误写的反引号
        if (baseUrl != null && baseUrl.contains("`")) {
            String original = baseUrl;
            baseUrl = baseUrl.replace("`", "");
            log.warn("【配置修复】base-url 包含反引号已自动去除: {} → {}", original, baseUrl);
        }
        if (apiKey != null && apiKey.contains("`")) {
            String original = apiKey;
            apiKey = apiKey.replace("`", "");
            log.warn("【配置修复】api-key 包含反引号已自动去除");
        }
    }
}
