package com.crossai.service;

import com.crossai.common.exception.BusinessException;
import com.crossai.common.exception.QuotaExceededException;
import com.crossai.common.utils.JwtUtil;
import com.crossai.model.User;
import com.crossai.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    @Value("${quota.free.monthly}")
    private Integer freeMonthlyQuota;
    
    /**
     * 用户注册
     */
    @Transactional
    public Map<String, Object> register(String email, String password, String nickname) {
        if (userRepository.existsByEmail(email)) {
            throw new BusinessException("邮箱已被注册");
        }
        
        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setNickname(nickname != null ? nickname : email.split("@")[0]);
        user.setQuotaTotal(freeMonthlyQuota);
        user.setQuotaUsed(0);
        user.setSubscriptionStatus(1);  // 试用状态
        user.setSubscriptionExpire(LocalDateTime.now().plusDays(7));  // 7 天试用
        
        userRepository.save(user);
        
        String token = jwtUtil.generateToken(user.getId());
        
        Map<String, Object> result = new HashMap<>();
        result.put("userId", user.getId());
        result.put("token", token);
        result.put("email", user.getEmail());
        result.put("nickname", user.getNickname());
        
        return result;
    }
    
    /**
     * 用户登录
     */
    public Map<String, Object> login(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new BusinessException("密码错误");
        }
        
        String token = jwtUtil.generateToken(user.getId());
        
        Map<String, Object> result = new HashMap<>();
        result.put("userId", user.getId());
        result.put("token", token);
        result.put("email", user.getEmail());
        result.put("nickname", user.getNickname());
        result.put("subscriptionStatus", user.getSubscriptionStatus());
        result.put("quotaTotal", user.getQuotaTotal());
        result.put("quotaUsed", user.getQuotaUsed());
        
        return result;
    }
    
    /**
     * 检查额度
     */
    public void checkQuota(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        if (user.getQuotaUsed() >= user.getQuotaTotal()) {
            throw new QuotaExceededException("额度已用完，请续费");
        }
        
        // 检查试用是否过期
        if (user.getSubscriptionStatus() == 1 && 
            user.getSubscriptionExpire() != null &&
            user.getSubscriptionExpire().isBefore(LocalDateTime.now())) {
            throw new BusinessException("试用已过期，请订阅后使用");
        }
    }
    
    /**
     * 扣减额度
     */
    @Transactional
    public void deductQuota(Long userId, int tokenUsed) {
        // 简单计算：1000 tokens = 1 次额度
        int quotaDeduct = (tokenUsed + 999) / 1000;
        userRepository.deductQuota(userId, quotaDeduct);
        log.info("用户 {} 扣减额度 {}，消耗 token {}", userId, quotaDeduct, tokenUsed);
    }
    
    /**
     * 获取用户额度信息
     */
    public Map<String, Object> getQuotaInfo(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        Map<String, Object> result = new HashMap<>();
        result.put("quotaTotal", user.getQuotaTotal());
        result.put("quotaUsed", user.getQuotaUsed());
        result.put("quotaRemaining", user.getQuotaTotal() - user.getQuotaUsed());
        result.put("subscriptionStatus", user.getSubscriptionStatus());
        result.put("subscriptionExpire", user.getSubscriptionExpire());
        
        return result;
    }
    
    /**
     * 升级订阅
     */
    @Transactional
    public void upgradeSubscription(Long userId, String planId, Integer quota) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        user.setSubscriptionStatus(2);  // 付费状态
        user.setQuotaTotal(quota);
        user.setQuotaUsed(0);  // 重置已用额度
        user.setSubscriptionExpire(LocalDateTime.now().plusMonths(1));
        
        userRepository.save(user);
        log.info("用户 {} 升级订阅，planId: {}, quota: {}", userId, planId, quota);
    }
    
    /**
     * 获取用户信息
     */
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
    }
}
