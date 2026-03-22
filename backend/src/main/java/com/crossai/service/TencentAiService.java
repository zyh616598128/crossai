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
            String defaultModel = System.getenv("AI_MODEL") != null ? System.getenv("AI_MODEL") : "hunyuan-2.0-thinking";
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
            return null;
            
        } catch (Exception e) {
            log.error("Tencent AI API call failed: {}", e.getMessage(), e);
            throw new RuntimeException("AI 服务调用失败: " + e.getMessage(), e);
        }
    }

    /**
     * 生成 Listing
     */
    public String generateListing(String keywords, String platform, String tone) {
        String prompt = buildListingPrompt(keywords, platform, tone);
        return generateContent(prompt, "deepseek-chat");
    }

    /**
     * 翻译文本
     */
    public String translate(String text, String sourceLang, String targetLang, String context) {
        String prompt = buildTranslationPrompt(text, sourceLang, targetLang, context);
        return generateContent(prompt, "deepseek-chat");
    }

    /**
     * 构建 Listing 生成 Prompt
     */
    private String buildListingPrompt(String keywords, String platform, String tone) {
        return """
            你是一位资深的跨境电商运营专家，特别擅长中文和英文的 Listing 创作。
            你了解中国卖家的需求，能够：
            1. 将中文产品信息转化为符合海外平台规则的英文 Listing
            2. 保持中文产品的核心卖点和特色
            3. 使用地道的美式/英式英语表达
            4. 符合 Amazon/eBay/TikTok Shop 等平台的算法要求
            5. 针对不同文化背景优化表达方式
            
            写作原则：
            - 标题：150-200 字符，包含核心关键词，突出卖点
            - 五点描述：每点 200-250 字符，结构化呈现
            - 语气：根据用户选择的风格调整
            - 必须包含产品的主要特性和优势
            - 避免中式英语，使用native的表达方式
            
            请根据以下信息生成专业的电商 Listing：
            
            产品关键词：%s
            目标平台：%s
            写作语气：%s
            
            输出 JSON 格式：
            {
              "title": "...",
              "bulletPoints": ["...", "...", "...", "...", "..."]
            }
            """.formatted(keywords, platform, tone != null ? tone : "professional");
    }

    /**
     * 构建翻译 Prompt
     */
    private String buildTranslationPrompt(String text, String sourceLang, String targetLang, String context) {
        String contextDesc = switch(context) {
            case "amazon_listing" -> "亚马逊商品Listing";
            case "product_description" -> "产品详细描述";
            case "customer_service" -> "客服回复";
            default -> "通用文本";
        };
        
        return """
            你是一位专业的电商翻译专家，精通中英双语电商语境翻译。
            
            请翻译以下文本：
            
            原文（%s）：%s
            目标语言：%s
            应用场景：%s
            
            请直接输出翻译结果，无需额外解释。
            """.formatted(
                sourceLang.equals("zh") ? "中文" : "英文",
                text,
                targetLang.equals("zh") ? "中文" : "英文",
                contextDesc
            );
    }
}
