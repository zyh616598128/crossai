package com.crossai.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.web.client.RestClient;

import java.util.List;

/**
 * 腾讯云 AI API 配置
 * 适配腾讯云的 /coding/v3 路径结构
 */
@Configuration
public class TencentAiConfig {

    @Value("${spring.ai.openai.api-key}")
    private String apiKey;

    @Value("${spring.ai.openai.base-url:https://api.lkeap.cloud.tencent.com/coding/v3}")
    private String baseUrl;

    /**
     * 创建适配腾讯云 API 的 RestClient
     * 腾讯云路径: /coding/v3/chat/completions
     * Spring AI 默认路径: /v1/chat/completions
     */
    @Bean
    public RestClient tencentAiRestClient() {
        return RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeaders(headers -> {
                    headers.set("Authorization", "Bearer " + apiKey);
                    headers.set("Content-Type", "application/json");
                })
                .build();
    }
}
