package com.crossai.service;

import com.crossai.dto.ListingGenerateRequest;
import com.crossai.dto.ListingDTO;
import com.crossai.entity.User;
import com.crossai.mapper.UserMapper;
import com.crossai.mapper.ListingMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;
import java.util.Map;

@Service
public class EnhancedListingService {
    
    @Autowired
    private ChatClient chatClient;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private ListingMapper listingMapper;
    
    @Autowired
    private ChineseAiService chineseAiService;
    
    /**
     * 增强版 Listing 生成 - 支持中文优化
     */
    @Transactional
    public ListingDTO generateEnhanced(ListingGenerateRequest request, Long userId) {
        // 检查额度
        userService.checkQuota(userId);
        
        User user = userMapper.selectById(userId);
        
        ListingDTO listing;
        
        // 根据语言选择不同的处理方式
        if ("zh".equals(request.getLanguage())) {
            // 中文特殊处理：理解中文关键词，生成英文Listing
            listing = generateChineseToEnglishListing(request, user);
        } else {
            // 其他语言正常处理
            listing = generateRegularListing(request, user);
        }
        
        // 保存记录
        saveListingRecord(userId, request, listing);
        
        return listing;
    }
    
    /**
     * 中文关键词 -> 英文Listing 生成
     */
    private ListingDTO generateChineseToEnglishListing(ListingGenerateRequest request, User user) {
        try {
            // 使用专门的中文优化服务
            String response = chineseAiService.buildChineseListingPrompt(
                request.getKeywords(),
                request.getPlatform(),
                request.getTone() != null ? request.getTone() : "professional"
            );
            
            ListingDTO listing = parseListingResponse(response);
            
            // 计算token消耗（中文处理通常需要更多tokens）
            int tokenUsed = estimateChineseTokens(request.getKeywords(), response);
            
            // 扣减额度（中文处理消耗更多）
            int quotaDeduct = calculateChineseQuotaCost(tokenUsed);
            userService.deductQuota(user.getId(), quotaDeduct);
            
            // 更新返回结果
            listing.setTokenUsed(tokenUsed);
            listing.setQuotaRemaining(user.getQuotaTotal() - user.getQuotaUsed() - quotaDeduct);
            
            return listing;
            
        } catch (Exception e) {
            // 降级到常规处理
            return generateRegularListing(request, user);
        }
    }
    
    /**
     * 常规语言 Listing 生成
     */
    private ListingDTO generateRegularListing(ListingGenerateRequest request, User user) {
        // 构建常规 Prompt
        String prompt = buildRegularListingPrompt(request);
        
        // 调用 AI
        String response = chatClient.prompt()
            .user(prompt)
            .call()
            .content();
        
        // 解析响应
        ListingDTO listing = parseListingResponse(response);
        
        // 扣减额度
        int tokenUsed = estimateTokens(prompt + response);
        int quotaDeduct = calculateQuotaCost(tokenUsed);
        userService.deductQuota(user.getId(), quotaDeduct);
        
        // 更新返回结果
        listing.setTokenUsed(tokenUsed);
        listing.setQuotaRemaining(user.getQuotaTotal() - user.getQuotaUsed() - quotaDeduct);
        
        return listing;
    }
    
    /**
     * 构建常规 Listing 生成 Prompt
     */
    private String buildRegularListingPrompt(ListingGenerateRequest request) {
        String languageName = switch(request.getLanguage()) {
            case "en" -> "英语";
            case "ja" -> "日语";
            case "de" -> "德语";
            case "fr" -> "法语";
            case "es" -> "西班牙语";
            default -> "英语";
        };
        
        return String.format("""
        你是一位资深的 %s 电商运营专家，擅长写高转化率的 Listing。
        
        请根据以下信息生成 Listing：
        - 产品关键词：%s
        - 目标平台：%s
        - 目标语言：%s
        - 写作语气：%s
        
        要求：
        1. 标题：150-200 字符，包含核心关键词，突出卖点
        2. 五点描述：每点 200-250 字符，结构化呈现
        3. 语气：%s，避免夸张用语
        4. 符合 %s 市场文化和消费习惯
        5. 遵循电商最佳实践
        
        输出 JSON 格式：
        {
          "title": "...",
          "bulletPoints": ["...", "...", "...", "...", "..."]
        }
        """,
        languageName, request.getKeywords(), request.getPlatform(), 
        languageName, request.getTone() != null ? request.getTone() : "professional",
        request.getTone() != null ? request.getTone() : "professional",
        languageName);
    }
    
    /**
     * 估算中文处理的 tokens（中文需要更多 tokens）
     */
    private int estimateChineseTokens(String keywords, String response) {
        // 中文理解和生成通常需要更多 tokens（大约 1.5 倍）
        int baseTokens = estimateTokens(keywords + response);
        return (int)(baseTokens * 1.5);
    }
    
    /**
     * 计算中文处理的额度消耗
     */
    private int calculateChineseQuotaCost(int tokenUsed) {
        // 中文处理消耗更多额度
        return (tokenUsed + 599) / 600;  // 600 tokens = 1 次额度（而不是 1000）
    }
    
    /**
     * 常规额度计算
     */
    private int calculateQuotaCost(int tokenUsed) {
        return (tokenUsed + 999) / 1000;  // 1000 tokens = 1 次额度
    }
    
    /**
     * 估算 tokens（简化版）
     */
    private int estimateTokens(String text) {
        // 简单估算：英文约 4 字符 = 1 token，中文约 2 字符 = 1 token
        int englishChars = 0;
        int chineseChars = 0;
        
        for (char c : text.toCharArray()) {
            if (Character.UnicodeScript.of(c) == Character.UnicodeScript.HAN) {
                chineseChars++;
            } else {
                englishChars++;
            }
        }
        
        return (englishChars / 4) + (chineseChars / 2);
    }
    
    /**
     * 解析 AI 响应为 ListingDTO
     */
    private ListingDTO parseListingResponse(String response) {
        try {
            // 简单的 JSON 解析（实际项目中建议使用 Jackson 等库）
            ListingDTO dto = new ListingDTO();
            
            // 提取 title
            int titleStart = response.indexOf("\"title\":");
            if (titleStart > 0) {
                int contentStart = response.indexOf('"', titleStart + 9) + 1;
                int contentEnd = response.indexOf('"', contentStart);
                dto.setTitle(response.substring(contentStart, contentEnd));
            }
            
            // 提取 bulletPoints
            dto.setBulletPoints(new java.util.ArrayList<>());
            int bulletsStart = response.indexOf("\"bulletPoints\":");
            if (bulletsStart > 0) {
                int arrayStart = response.indexOf('[', bulletsStart);
                int arrayEnd = response.indexOf(']', arrayStart);
                String arrayContent = response.substring(arrayStart + 1, arrayEnd);
                
                String[] points = arrayContent.split(",\\s*(?=\\()");
                for (String point : points) {
                    String cleanPoint = point.replaceAll("\\\"|\)|\\(", "").trim();
                    if (!cleanPoint.isEmpty()) {
                        dto.getBulletPoints().add(cleanPoint);
                    }
                }
            }
            
            return dto;
        } catch (Exception e) {
            // 解析失败时返回默认值
            ListingDTO dto = new ListingDTO();
            dto.setTitle("Generated Title (Parsing Error)");
            dto.setBulletPoints(java.util.Arrays.asList("Feature 1", "Feature 2", "Feature 3", "Feature 4", "Feature 5"));
            return dto;
        }
    }
    
    /**
     * 保存 Listing 记录
     */
    private void saveListingRecord(Long userId, ListingGenerateRequest request, ListingDTO listing) {
        // 这里应该保存到数据库，简化示例
        System.out.println("Saving listing record for user: " + userId);
    }
}