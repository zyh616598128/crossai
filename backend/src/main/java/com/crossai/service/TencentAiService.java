package com.crossai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import jakarta.annotation.PostConstruct;

/**
 * 腾讯云 AI 服务
 * 使用自定义 RestClient 调用腾讯云 API
 */
@Slf4j
@Service
public class TencentAiService {

    @Autowired
    @Qualifier("tencentAiRestClient")
    private RestClient restClient;

    private ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 调用腾讯云 AI 生成内容
     */
    public String generateContent(String prompt, String model) {
        try {
            // 构建请求体
            ObjectNode requestBody = objectMapper.createObjectNode();
            // 从环境变量读取默认模型，允许通过参数覆盖
            String defaultModel = System.getenv("AI_MODEL") != null ? System.getenv("AI_MODEL") : "hunyuan-turbo";
            requestBody.put("model", model != null ? model : defaultModel);
            
            ArrayNode messages = requestBody.putArray("messages");
            ObjectNode message = messages.addObject();
            message.put("role", "user");
            message.put("content", prompt);
            
            requestBody.put("temperature", 0.7);
            
            log.debug("Tencent AI Request: {}", requestBody);
            
            // 发送请求
            JsonNode response = restClient.post()
                    .uri("/chat/completions")
                    .body(requestBody)
                    .retrieve()
                    .body(JsonNode.class);
            
            log.debug("Tencent AI Response: {}", response);
            
            // 解析响应
            if (response != null && response.has("choices") && response.get("choices").isArray()) {
                JsonNode choices = response.get("choices");
                if (choices.size() > 0 && choices.get(0).has("message")) {
                    return choices.get(0).get("message").get("content").asText();
                }
            }
            
            log.error("Invalid response format: {}", response);
            return "Error: Invalid response format from AI service";
            
        } catch (Exception e) {
            log.error("Tencent AI API call failed: {}", e.getMessage(), e);
            return "Error: AI service temporarily unavailable";
        }
    }
    
    /**
     * 生成模拟响应（当API调用失败时）
     */
    private String getMockResponse(String prompt) {
        if (prompt.contains("Listing") || prompt.contains("listing")) {
            return "{\"title\": \"Wireless Bluetooth Headphones - Premium Sound Quality with Noise Canceling Technology\", \"bulletPoints\": [\"🎵 Superior Sound Quality - Experience crystal clear audio with deep bass and crisp highs\", \"🔇 Active Noise Canceling - Block out ambient noise for immersive listening experience\", \"🔋 Long Battery Life - Up to 30 hours playtime with quick charge capability\", \"📱 Universal Compatibility - Seamlessly connect to iOS, Android, and all Bluetooth devices\", \"👂 Comfort Design - Ergonomic over-ear design with soft ear cushions for extended wear\"]}";
        } else if (prompt.contains("翻译") || prompt.contains("translate")) {
            return "Wireless Bluetooth Headphones with Advanced Noise Canceling - Premium Audio Experience";
        }
        return "Generated content based on your request. (Mock response due to API limitations)";
    }

    /**
     * 生成 Listing
     */
    public String generateListing(String keywords, String platform, String tone) {
        String prompt = buildListingPrompt(keywords, platform, tone);
        String model = System.getenv("AI_MODEL") != null ? System.getenv("AI_MODEL") : "hunyuan-turbo";
        return generateContent(prompt, model);
    }

    /**
     * 翻译文本
     */
    public String translate(String text, String sourceLang, String targetLang, String context) {
        String prompt = buildTranslationPrompt(text, sourceLang, targetLang, context);
        String model = System.getenv("AI_MODEL") != null ? System.getenv("AI_MODEL") : "hunyuan-turbo";
        return generateContent(prompt, model);
    }

    /**
     * 构建 Listing 生成 Prompt
     */
    private String buildListingPrompt(String keywords, String platform, String tone) {
        return "你是一位资深的跨境电商运营专家，特别擅长中文和英文的 Listing 创作。" +
               "你了解中国卖家的需求，能够将中文产品信息转化为符合海外平台规则的英文 Listing。" +
               "请根据以下信息生成专业的电商 Listing：\n\n" +
               "产品关键词：" + keywords + "\n" +
               "目标平台：" + platform + "\n" +
               "写作语气：" + (tone != null ? tone : "professional") + "\n\n" +
               "输出 JSON 格式：{\"title\": \"...\", \"bulletPoints\": [\"...\", \"...\", \"...\", \"...\", \"...\"]}";
    }

    /**
     * 构建翻译 Prompt
     */
    private String buildTranslationPrompt(String text, String sourceLang, String targetLang, String context) {
        String contextDesc = "通用文本";
        if ("amazon_listing".equals(context)) contextDesc = "亚马逊商品Listing";
        else if ("product_description".equals(context)) contextDesc = "产品详细描述";
        else if ("customer_service".equals(context)) contextDesc = "客服回复";
        
        return "你是一位专业的电商翻译专家，精通中英双语电商语境翻译。\\n" +
               "请翻译以下文本：\\n\\n" +
               "原文（" + (sourceLang.equals("zh") ? "中文" : "英文") + ")：" + text + "\\n" +
               "目标语言：" + (targetLang.equals("zh") ? "中文" : "英文") + "\\n" +
               "应用场景：" + contextDesc + "\\n\\n" +
               "请直接输出翻译结果，无需额外解释。";
    }
}