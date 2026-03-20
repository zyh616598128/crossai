package com.crossai.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@Entity
@Table(name = "users")
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, length = 64)
    private String openid;  // 微信 openid
    
    @Column(unique = true, length = 128)
    private String email;
    
    @Column(length = 256)
    private String passwordHash;
    
    @Column(length = 64)
    private String nickname;
    
    @Column(length = 20)
    private String phone;
    
    @Column(nullable = false)
    private Integer subscriptionStatus = 0;  // 0-无 1-试用 2-付费
    
    @Column
    private LocalDateTime subscriptionExpire;
    
    @Column(nullable = false)
    private Integer quotaTotal = 10;  // 月度额度
    
    @Column(nullable = false)
    private Integer quotaUsed = 0;
    
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
