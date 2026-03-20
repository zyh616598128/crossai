package com.crossai.repository;

import com.crossai.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    Optional<User> findByOpenid(String openid);
    
    boolean existsByEmail(String email);
    
    boolean existsByOpenid(String openid);
    
    @Modifying
    @Query("UPDATE User u SET u.quotaUsed = u.quotaUsed + :deduct WHERE u.id = :userId")
    int deductQuota(Long userId, Integer deduct);
    
    @Modifying
    @Query("UPDATE User u SET u.quotaUsed = 0, u.updatedAt = NOW() WHERE u.id = :userId")
    int resetQuota(Long userId);
}
