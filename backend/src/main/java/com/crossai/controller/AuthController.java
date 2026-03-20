package com.crossai.controller;

import com.crossai.common.Result;
import com.crossai.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final UserService userService;
    
    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<Map<String, Object>> register(@RequestBody RegisterRequest request) {
        Map<String, Object> result = userService.register(
            request.getEmail(),
            request.getPassword(),
            request.getNickname()
        );
        return Result.success(result);
    }
    
    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginRequest request) {
        Map<String, Object> result = userService.login(
            request.getEmail(),
            request.getPassword()
        );
        return Result.success(result);
    }
    
    @lombok.Data
    public static class RegisterRequest {
        private String email;
        private String password;
        private String nickname;
    }
    
    @lombok.Data
    public static class LoginRequest {
        private String email;
        private String password;
    }
}
