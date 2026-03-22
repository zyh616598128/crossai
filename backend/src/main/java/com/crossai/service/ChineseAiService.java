package com.crossai.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.ai.chat.client.ChatClient;

@Service
public class ChineseAiService {
    
    @Autowired
    private ChatClient chatClient;
    
    /**
     * 为中文生成 Listing 优化的 Prompt
     */
    public String buildChineseListingPrompt(String keywords, String platform, String tone) {
        String prompt = """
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
        目标语言：中文（需要翻译成优质英文Listing）
        写作语气：%s
        
        重要提醒：
        - 如果关键词是中文，请理解产品特性后用英文撰写Listing
        - 如果关键词是英文，请用中文撰写Listing  
        - 确保翻译准确传达产品功能和卖点
        - 考虑目标市场的文化习惯和消费心理
        - 遵循电商最佳实践，提高转化率
        
        输出 JSON 格式：
        {
          "title": "...",
          "bulletPoints": ["...", "...", "...", "...", "..."]
        }
        """.formatted(keywords, platform, tone != null ? tone : "professional");
        
        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }
    
    /**
     * 中文翻译优化的 Prompt
     */
    public String buildChineseTranslationPrompt(String text, String sourceLang, String targetLang, String context) {
        String contextDesc = switch(context) {
            case "amazon_listing" -> "亚马逊商品Listing";
            case "product_description" -> "产品详细描述";
            case "customer_service" -> "客服回复";
            default -> "通用文本";
        };
        
        String prompt = """
        你是一位专业的电商翻译专家，精通中英双语电商语境翻译。
        
        翻译专长：
        1. 深度理解中美文化差异和商业习惯
        2. 熟悉电商平台的专业术语和表达习惯  
        3. 能够准确传达产品的功能特性和营销卖点
        4. 避免直译，注重本土化和用户体验
        5. 针对不同语境采用合适的翻译策略
        
        翻译原则：
        - 准确性：确保技术参数和功能描述无误
        - 地道性：使用目标语言的native表达方式
        - 营销性：体现产品的商业价值和吸引力
        - 合规性：符合目标市场的法规要求
        - 文化适应：考虑当地消费者的认知习惯
        
        请翻译以下文本：
        
        原文（%s）：%s
        目标语言：%s
        应用场景：%s
        
        翻译要求：
        1. 保持专业性和准确性
        2. 符合%s的语言风格
        3. 突出产品的核心竞争优势
        4. 使用适合目标受众的表达方式
        5. 如涉及数字、规格等关键信息务必准确无误
        
        请直接输出翻译结果，无需额外解释。
        """.formatted(
            sourceLang.equals("zh") ? "中文" : "英文",
            text,
            targetLang.equals("zh") ? "中文" : "英文",
            contextDesc,
            contextDesc
        );
        
        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }
}
