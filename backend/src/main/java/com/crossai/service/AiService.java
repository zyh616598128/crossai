package com.crossai.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiService {
    
    private final ChatClient chatClient;
    
    /**
     * 生成 Listing
     */
    public String generateListing(String keywords, String platform, String language, String tone) {
        String prompt = buildListingPrompt(keywords, platform, language, tone);
        
        log.info("调用 AI 生成 Listing，keywords: {}, platform: {}, language: {}", keywords, platform, language);
        
        String response = chatClient.prompt()
                .user(prompt)
                .call()
                .content();
        
        log.info("AI 响应：{}", response);
        
        return response;
    }
    
    /**
     * 优化 Listing
     */
    public String optimizeListing(String originalListing, String optimizeType, String targetKeywords) {
        String prompt = buildOptimizePrompt(originalListing, optimizeType, targetKeywords);
        
        log.info("调用 AI 优化 Listing，optimizeType: {}", optimizeType);
        
        String response = chatClient.prompt()
                .user(prompt)
                .call()
                .content();
        
        log.info("AI 响应：{}", response);
        
        return response;
    }
    
    /**
     * 翻译
     */
    public String translate(String text, String sourceLang, String targetLang, String context) {
        String prompt = buildTranslatePrompt(text, sourceLang, targetLang, context);
        
        log.info("调用 AI 翻译，{} -> {}", sourceLang, targetLang);
        
        String response = chatClient.prompt()
                .user(prompt)
                .call()
                .content();
        
        log.info("AI 响应：{}", response);
        
        return response;
    }
    
    /**
     * 构建 Listing 生成 Prompt
     */
    private String buildListingPrompt(String keywords, String platform, String language, String tone) {
        return """
        你是一位资深的 %s 运营专家，擅长写高转化率的 Listing。
        
        请根据以下信息生成 Listing：
        - 产品关键词：%s
        - 目标平台：%s
        - 目标语言：%s
        - 语气风格：%s
        
        要求：
        1. 标题：150-200 字符，包含核心关键词，突出卖点
        2. 五点描述：每点 200-250 字符，结构化呈现
        3. 语气：%s，避免夸张用语
        4. 格式：直接输出 JSON，不要解释
        
        输出 JSON 格式：
        {
          "title": "...",
          "bulletPoints": ["...", "...", "...", "...", "..."]
        }
        """.formatted(
            platform.toUpperCase(),
            keywords,
            platform,
            language,
            tone != null ? tone : "专业",
            tone != null ? tone : "专业但亲切"
        );
    }
    
    /**
     * 构建优化 Prompt
     */
    private String buildOptimizePrompt(String originalListing, String optimizeType, String targetKeywords) {
        String optimizeTypeDesc = switch (optimizeType) {
            case "conversion" -> "增强购买欲望，突出卖点，提升转化率";
            case "seo" -> "增加关键词密度，优化搜索排名";
            case "readability" -> "提升可读性，优化排版和结构";
            default -> "综合优化";
        };
        
        return """
        你是一位资深的电商运营专家。
        
        请优化以下 Listing：%s
        
        优化方向：%s
        %s
        
        目标关键词：%s
        
        输出优化后的完整 Listing（JSON 格式）：
        {
          "title": "...",
          "bulletPoints": ["...", "...", "...", "...", "..."],
          "changes": ["优化点 1", "优化点 2"]
        }
        """.formatted(
            originalListing,
            optimizeType,
            optimizeTypeDesc,
            targetKeywords != null ? targetKeywords : "无"
        );
    }
    
    /**
     * 构建翻译 Prompt
     */
    private String buildTranslatePrompt(String text, String sourceLang, String targetLang, String context) {
        String contextDesc = switch (context) {
            case "amazon_listing" -> "亚马逊 Listing（电商标题和描述）";
            case "product_description" -> "产品描述";
            case "customer_service" -> "客服回复";
            default -> "通用电商内容";
        };
        
        return """
        你是一位专业的电商翻译专家。
        
        请将以下文本从 %s 翻译成 %s：
        
        原文：%s
        
        要求：
        1. 使用%s语境
        2. 保持专业但亲切的语气
        3. 符合目标语言国家的表达习惯
        4. 直接输出翻译结果，不要解释
        
        翻译结果：
        """.formatted(
            sourceLang,
            targetLang,
            text,
            contextDesc
        );
    }
}
