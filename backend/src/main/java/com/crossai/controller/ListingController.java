package com.crossai.controller;

import com.crossai.common.Result;
import com.crossai.model.Listing;
import com.crossai.service.ListingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/listing")
@RequiredArgsConstructor
public class ListingController {
    
    private final ListingService listingService;
    
    /**
     * 生成 Listing
     */
    @PostMapping("/generate")
    public Result<Map<String, Object>> generate(
            @RequestBody GenerateRequest request,
            @RequestHeader("X-User-Id") Long userId) {
        
        Map<String, Object> result = listingService.generateListing(
            userId,
            request.getKeywords(),
            request.getPlatform() != null ? request.getPlatform() : "amazon",
            request.getLanguage() != null ? request.getLanguage() : "en",
            request.getTone()
        );
        
        return Result.success(result);
    }
    
    /**
     * 优化 Listing
     */
    @PostMapping("/optimize")
    public Result<Map<String, Object>> optimize(
            @RequestBody OptimizeRequest request,
            @RequestHeader("X-User-Id") Long userId) {
        
        Map<String, Object> result = listingService.optimizeListing(
            userId,
            request.getOriginalListing(),
            request.getOptimizeType(),
            request.getTargetKeywords()
        );
        
        return Result.success(result);
    }
    
    /**
     * 翻译
     */
    @PostMapping("/translate")
    public Result<Map<String, Object>> translate(
            @RequestBody TranslateRequest request,
            @RequestHeader("X-User-Id") Long userId) {
        
        Map<String, Object> result = listingService.translate(
            userId,
            request.getText(),
            request.getSourceLang(),
            request.getTargetLang(),
            request.getContext()
        );
        
        return Result.success(result);
    }
    
    /**
     * 获取 Listing 历史
     */
    @GetMapping("/history")
    public Result<List<Listing>> history(
            @RequestParam(required = false) String platform,
            @RequestHeader("X-User-Id") Long userId) {
        
        List<Listing> listings = listingService.getUserListings(userId, platform);
        return Result.success(listings);
    }
    
    @lombok.Data
    public static class GenerateRequest {
        private String keywords;
        private String platform;
        private String language;
        private String tone;
    }
    
    @lombok.Data
    public static class OptimizeRequest {
        private Map<String, Object> originalListing;
        private String optimizeType;  // conversion/seo/readability
        private String targetKeywords;
    }
    
    @lombok.Data
    public static class TranslateRequest {
        private String text;
        private String sourceLang;
        private String targetLang;
        private String context;
    }
}
