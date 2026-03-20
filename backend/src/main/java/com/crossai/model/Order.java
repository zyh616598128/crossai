package com.crossai.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@Entity
@Table(name = "orders")
public class Order {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long userId;
    
    @Column(unique = true, length = 64)
    private String orderNo;
    
    @Column(length = 32)
    private String productType;  // subscription/recharge
    
    @Column(length = 32)
    private String planId;
    
    @Column(nullable = false)
    private Integer amount;  // 分
    
    @Column(nullable = false)
    private Integer status = 0;  // 0-待支付 1-已支付 2-已取消 3-已退款
    
    @Column
    private LocalDateTime payTime;
    
    @Column
    private LocalDateTime expireTime;
    
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
