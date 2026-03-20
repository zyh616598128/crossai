package com.crossai.controller;

import com.crossai.common.Result;
import com.crossai.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    
    /**
     * 获取用户信息
     */
    @GetMapping("/info")
    public Result<Map<String, Object>> info(@RequestHeader("X-User-Id") Long userId) {
        return Result.success(userService.getQuotaInfo(userId));
    }
    
    /**
     * 获取额度信息
     */
    @GetMapping("/quota")
    public Result<Map<String, Object>> quota(@RequestHeader("X-User-Id") Long userId) {
        return Result.success(userService.getQuotaInfo(userId));
    }
}
