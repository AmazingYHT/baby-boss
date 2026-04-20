package com.name.babyBoss.init;

import com.name.babyBoss.config.OpenAiConfig;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * 项目启动后自动检测外部服务连接状态
 * 包括：OpenAI API 连接测试
 */
@Slf4j
@Component
public class StartupCheckRunner implements CommandLineRunner {

    @Resource
    private OpenAiConfig openAiConfig;

    @Override
    public void run(String... args) {
        log.info("========================================");
        log.info("  BabyBoss 服务启动完成，开始检测外部连接...");
        log.info("========================================");

        checkOpenAiConnection();

        log.info("========================================");
        log.info("  外部连接检测完成");
        log.info("========================================");
    }

    /**
     * 检测 OpenAI API 连接
     * 发送一个简单的测试请求，验证 API Key 和网络连通性
     */
    private void checkOpenAiConnection() {
        log.info("【OpenAI 连接检测】");
        log.info("  API 地址: {}", openAiConfig.getBaseUrl());
        log.info("  模型: {}", openAiConfig.getModel());
        log.info("  API Key: {}...", maskApiKey(openAiConfig.getApiKey()));

        String apiKey = openAiConfig.getApiKey();
        if (apiKey == null || apiKey.isEmpty() || "your-api-key-here".equals(apiKey)) {
            log.warn("  ⚠️ OpenAI API Key 未配置！请在 application-dev.yml 中设置 openai.api-key 或环境变量 OPENAI_API_KEY");
            log.warn("  ⚠️ AI取名功能将不可用，其他功能不受影响");
            return;
        }

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .build();

        // 构建一个最简单的测试请求
        String json = "{\"model\":\"" + openAiConfig.getModel() + "\","
                + "\"messages\":[{\"role\":\"user\",\"content\":\"hi\"}],"
                + "\"max_tokens\":5}";

        String apiUrl = openAiConfig.getBaseUrl();
        if (!apiUrl.endsWith("/chat/completions")) {
            apiUrl = apiUrl + "/chat/completions";
        }

        Request request = new Request.Builder()
                .url(apiUrl)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(json, MediaType.parse("application/json")))
                .build();

        try {
            Response response = client.newCall(request).execute();
            if (response.isSuccessful()) {
                log.info("  ✅ OpenAI API 连接成功！AI取名功能可正常使用");
            } else {
                String body = response.body() != null ? response.body().string() : "";
                log.warn("  ❌ OpenAI API 返回错误: HTTP {}", response.code());
                log.warn("  ❌ 错误详情: {}", body);
                log.warn("  ⚠️ 请检查 API Key 是否正确，或网络是否可以访问 OpenAI 服务");
            }
            response.close();
        } catch (IOException e) {
            log.warn("  ❌ OpenAI API 连接失败: {}", e.getMessage());
            log.warn("  ⚠️ 可能原因：");
            log.warn("     1. 网络无法访问 OpenAI（需要代理）");
            log.warn("     2. API 地址配置错误");
            log.warn("     3. API Key 无效");
            log.warn("  ⚠️ AI取名功能暂不可用，其他功能不受影响");
        }
    }

    /**
     * 脱敏 API Key，只显示前4位和后4位
     */
    private String maskApiKey(String apiKey) {
        if (apiKey == null || apiKey.length() <= 8) {
            return "****";
        }
        return apiKey.substring(0, 4) + "****" + apiKey.substring(apiKey.length() - 4);
    }
}
