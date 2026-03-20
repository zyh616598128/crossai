package com.crossai.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@Entity
@Table(name = "listings")
public class Listing {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long userId;
    
    @Column(length = 512)
    private String title;
    
    @Column(columnDefinition = "JSON")
    private String bulletPoints;  // JSON 数组
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(columnDefinition = "TEXT")
    private String keywords;
    
    @Column(length = 32)
    private String platform = "amazon";
    
    @Column(length = 16)
    private String language = "en";
    
    @Column(length = 32)
    private String optimizeType;  // generate/optimize/translate
    
    @Column
    private Integer tokenUsed;
    
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
