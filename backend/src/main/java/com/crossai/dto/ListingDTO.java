package com.crossai.dto;

import java.util.List;

/**
 * Listing 数据传输对象
 */
public class ListingDTO {
    private String title;
    private List<String> bulletPoints;
    private Integer tokenUsed;
    private Integer quotaRemaining;
    
    // 构造函数
    public ListingDTO() {}
    
    public ListingDTO(String title, List<String> bulletPoints) {
        this.title = title;
        this.bulletPoints = bulletPoints;
    }
    
    // Getter 和 Setter
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public List<String> getBulletPoints() {
        return bulletPoints;
    }
    
    public void setBulletPoints(List<String> bulletPoints) {
        this.bulletPoints = bulletPoints;
    }
    
    public Integer getTokenUsed() {
        return tokenUsed;
    }
    
    public void setTokenUsed(Integer tokenUsed) {
        this.tokenUsed = tokenUsed;
    }
    
    public Integer getQuotaRemaining() {
        return quotaRemaining;
    }
    
    public void setQuotaRemaining(Integer quotaRemaining) {
        this.quotaRemaining = quotaRemaining;
    }
    
    @Override
    public String toString() {
        return "ListingDTO{" +
                "title='" + title + '\'' +
                ", bulletPoints=" + bulletPoints +
                ", tokenUsed=" + tokenUsed +
                ", quotaRemaining=" + quotaRemaining +
                '}';
    }
}