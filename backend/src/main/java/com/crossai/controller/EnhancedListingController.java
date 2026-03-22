package com.crossai.controller;

import com.crossai.dto.ListingGenerateRequest;
import com.crossai.dto.ListingDTO;
import com.crossai.service.EnhancedListingService;
import com.crossai.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/listing")
public class EnhancedListingController {
    
    @Autowired
    private EnhancedListingService enhancedListingService;
    
    @Autowired
    private UserService userService;
    
    /**
     * 增强版 Listing 生成 - 支持中文优化
     */
    @PostMapping("/generate-enhanced")
    public ResponseEntity<?> generateEnhanced(
            @RequestBody ListingGenerateRequest request,
            HttpServletRequest httpRequest) {
        
        try {
            // 从请求中获取用户ID（实际应该从 JWT token 中解析）
            Long userId = getCurrentUserId(httpRequest);
            
            if (userId == null) {
                return ResponseEntity.badRequest().body(createErrorResponse("用户未登录"));
            }
            
            // 验证请求参数
            if (request.getKeywords() == null || request.getKeywords().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(createErrorResponse("关键词不能为空"));
            }
            
            // 设置默认值
            if (request.getPlatform() == null || request.getPlatform().trim().isEmpty()) {
                request.setPlatform("amazon");
            }
            
            if (request.getLanguage() == null || request.getLanguage().trim().isEmpty()) {
                request.setLanguage("en");
            }
            
            // 生成 Listing
            ListingDTO listing = enhancedListingService.generateEnhanced(
                request.getKeywords(), 
                request.getPlatform(), 
                request.getLanguage(), 
                request.getTone(), 
                userId
            );
            
            // 构建响应
            Map<String, Object> response = new HashMap<>();
            response.put("code", 0);
            response.put("message", "success");
            response.put("data", listing);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body(createErrorResponse("生成失败：" + e.getMessage()));
        }
    }
    
    /**
     * 获取支持的语言列表
     */
    @GetMapping("/supported-languages")
    public ResponseEntity<?> getSupportedLanguages() {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 0);
        response.put("message", "success");
        
        Map<String, String> languages = new HashMap<>();
        languages.put("zh", "中文");
        languages.put("en", "英语");
        languages.put("ja", "日语");
        languages.put("de", "德语");
        languages.put("fr", "法语");
        languages.put("es", "西班牙语");
        
        response.put("data", languages);
        return ResponseEntity.ok(response);
    }
    
    /**
     * 获取中文特殊说明
     */
    @GetMapping("/chinese-features")
    public ResponseEntity<?> getChineseFeatures() {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 0);
        response.put("message", "success");
        
        Map<String, Object> features = new HashMap<>();
        features.put("chineseSupport", "支持中文关键词理解，自动生成高质量英文Listing");
        features.put("culturalOptimization", "针对欧美市场文化特点优化表达");
        features.put("professionalTranslation", "专业电商语境翻译，保持产品卖点");
        features.put("tokenCost", "中文处理消耗更多tokens，请注意额度使用");
        features.put("accuracy", "深度理解中文产品特性，准确传达给海外消费者");
        
        response.put("data", features);
        return ResponseEntity.ok(response);
    }
    
    /**
     * 从请求中获取用户ID（简化版，实际应该从JWT解析）
     */
    private Long getCurrentUserId(HttpServletRequest request) {
        // 这里应该从 JWT token 中解析用户ID
        // 暂时返回固定值用于测试
        String userIdHeader = request.getHeader("X-User-ID");
        if (userIdHeader != null && !userIdHeader.isEmpty()) {
            try {
                return Long.parseLong(userIdHeader);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        
        // 测试用默认用户ID
        return 1L;
    }
    
    /**
     * 创建错误响应
     */
    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", -1);
        response.put("message", message);
        response.put("data", null);
        return response;
    }
}