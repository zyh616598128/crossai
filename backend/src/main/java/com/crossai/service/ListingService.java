package com.crossai.service;

import com.crossai.common.exception.BusinessException;
import com.crossai.model.Listing;
import com.crossai.model.User;
import com.crossai.repository.ListingRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ListingService {
    
    private final ListingRepository listingRepository;
    private final UserService userService;
    private final AiService aiService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * 生成 Listing
     */
    @Transactional
    public Map<String, Object> generateListing(Long userId, String keywords, String platform, 
                                               String language, String tone) {
        // 检查额度
        userService.checkQuota(userId);
        
        // 调用 AI 生成
        String aiResponse = aiService.generateListing(keywords, platform, language, tone);
        
        // 解析 AI 响应
        ListingDTO dto = parseListingResponse(aiResponse);
        
        // 估算 token
        int tokenUsed = estimateTokens(keywords + aiResponse);
        
        // 扣减额度
        userService.deductQuota(userId, tokenUsed);
        
        // 保存记录
        Listing listing = new Listing();
        listing.setUserId(userId);
        listing.setTitle(dto.getTitle());
        listing.setDescription(dto.getDescription());
        listing.setKeywords(keywords);
        listing.setPlatform(platform);
        listing.setLanguage(language);
        listing.setOptimizeType("generate");
        listing.setTokenUsed(tokenUsed);
        listing.setBulletPoints(dto.getBulletPointsJson(objectMapper));
        
        listingRepository.save(listing);
        
        // 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("listingId", listing.getId());
        result.put("title", dto.getTitle());
        result.put("bulletPoints", dto.getBulletPoints());
        result.put("tokenUsed", tokenUsed);
        
        // 获取剩余额度
        Map<String, Object> quotaInfo = userService.getQuotaInfo(userId);
        result.put("quotaRemaining", quotaInfo.get("quotaRemaining"));
        
        return result;
    }
    
    /**
     * 优化 Listing
     */
    @Transactional
    public Map<String, Object> optimizeListing(Long userId, Map<String, Object> originalListing,
                                               String optimizeType, String targetKeywords) {
        // 检查额度
        userService.checkQuota(userId);
        
        // 构建原始 Listing 文本
        String originalText = buildListingText(originalListing);
        
        // 调用 AI 优化
        String aiResponse = aiService.optimizeListing(originalText, optimizeType, targetKeywords);
        
        // 解析 AI 响应
        ListingDTO dto = parseListingResponse(aiResponse);
        
        // 估算 token
        int tokenUsed = estimateTokens(originalText + aiResponse);
        
        // 扣减额度
        userService.deductQuota(userId, tokenUsed);
        
        // 保存记录
        Listing listing = new Listing();
        listing.setUserId(userId);
        listing.setTitle(dto.getTitle());
        listing.setBulletPoints(dto.getBulletPointsJson(objectMapper));
        listing.setDescription(dto.getDescription());
        listing.setPlatform("amazon");
        listing.setLanguage("en");
        listing.setOptimizeType("optimize");
        listing.setTokenUsed(tokenUsed);
        
        listingRepository.save(listing);
        
        // 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("listingId", listing.getId());
        result.put("title", dto.getTitle());
        result.put("bulletPoints", dto.getBulletPoints());
        result.put("changes", dto.getChanges());
        result.put("tokenUsed", tokenUsed);
        
        Map<String, Object> quotaInfo = userService.getQuotaInfo(userId);
        result.put("quotaRemaining", quotaInfo.get("quotaRemaining"));
        
        return result;
    }
    
    /**
     * 翻译
     */
    @Transactional
    public Map<String, Object> translate(Long userId, String text, String sourceLang, 
                                         String targetLang, String context) {
        // 检查额度
        userService.checkQuota(userId);
        
        // 调用 AI 翻译
        String translatedText = aiService.translate(text, sourceLang, targetLang, context);
        
        // 估算 token
        int tokenUsed = estimateTokens(text + translatedText);
        
        // 扣减额度
        userService.deductQuota(userId, tokenUsed);
        
        // 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("translatedText", translatedText);
        result.put("tokenUsed", tokenUsed);
        
        Map<String, Object> quotaInfo = userService.getQuotaInfo(userId);
        result.put("quotaRemaining", quotaInfo.get("quotaRemaining"));
        
        return result;
    }
    
    /**
     * 获取用户 Listing 历史
     */
    public List<Listing> getUserListings(Long userId, String platform) {
        if (platform != null) {
            return listingRepository.findByUserIdAndPlatformOrderByCreatedAtDesc(userId, platform);
        }
        return listingRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
    
    /**
     * 解析 AI 响应
     */
    private ListingDTO parseListingResponse(String response) {
        try {
            // 清理响应，提取 JSON
            String json = extractJson(response);
            
            JsonNode root = objectMapper.readTree(json);
            
            ListingDTO dto = new ListingDTO();
            dto.setTitle(root.has("title") ? root.get("title").asText() : "");
            
            if (root.has("bulletPoints")) {
                JsonNode bullets = root.get("bulletPoints");
                if (bullets.isArray()) {
                    String[] points = new String[bullets.size()];
                    for (int i = 0; i < bullets.size(); i++) {
                        points[i] = bullets.get(i).asText();
                    }
                    dto.setBulletPoints(points);
                }
            }
            
            if (root.has("changes")) {
                JsonNode changes = root.get("changes");
                if (changes.isArray()) {
                    String[] changeArray = new String[changes.size()];
                    for (int i = 0; i < changes.size(); i++) {
                        changeArray[i] = changes.get(i).asText();
                    }
                    dto.setChanges(changeArray);
                }
            }
            
            return dto;
        } catch (Exception e) {
            log.error("解析 AI 响应失败：{}", response, e);
            throw new BusinessException("AI 响应解析失败，请重试");
        }
    }
    
    /**
     * 提取 JSON
     */
    private String extractJson(String response) {
        int start = response.indexOf("{");
        int end = response.lastIndexOf("}");
        if (start != -1 && end != -1 && end > start) {
            return response.substring(start, end + 1);
        }
        return response;
    }
    
    /**
     * 构建 Listing 文本
     */
    private String buildListingText(Map<String, Object> listing) {
        StringBuilder sb = new StringBuilder();
        if (listing.containsKey("title")) {
            sb.append("标题：").append(listing.get("title")).append("\n");
        }
        if (listing.containsKey("bulletPoints")) {
            sb.append("五点描述：").append(listing.get("bulletPoints")).append("\n");
        }
        if (listing.containsKey("description")) {
            sb.append("描述：").append(listing.get("description"));
        }
        return sb.toString();
    }
    
    /**
     * 估算 token 数
     */
    private int estimateTokens(String text) {
        // 简单估算：中文 1 字=1.5 token，英文 1 词=1.3 token
        return (int) (text.length() * 1.5);
    }
    
    /**
     * Listing DTO
     */
    @lombok.Data
    public static class ListingDTO {
        private String title;
        private String[] bulletPoints;
        private String description;
        private String[] changes;
        
        public String getBulletPointsJson(ObjectMapper mapper) {
            try {
                return mapper.writeValueAsString(bulletPoints);
            } catch (JsonProcessingException e) {
                return "[]";
            }
        }
    }
}
