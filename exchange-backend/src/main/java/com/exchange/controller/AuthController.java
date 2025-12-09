package com.exchange.controller;

import com.exchange.common.ApiResponse;
import com.exchange.common.Constants;
import com.exchange.dto.LoginRequest;
import com.exchange.dto.LoginResponse;
import com.exchange.dto.RegisterRequest;
import com.exchange.service.AuthService;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {

    private final AuthService authService;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<LoginResponse>> register(@Valid @RequestBody RegisterRequest request) {
        LoginResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Registration successful", response));
    }

    /**
     * 刷新 Token
     */
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<LoginResponse>> refresh(@RequestBody Map<String, String> request) {
        String refreshToken = request.get("refresh_token");
        if (refreshToken == null || refreshToken.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.fail(Constants.ResponseCode.BAD_REQUEST, "Refresh token is required"));
        }

        LoginResponse response = authService.refreshToken(refreshToken);
        return ResponseEntity.ok(ApiResponse.success("Token refreshed", response));
    }

    /**
     * 验证 Token
     */
    @PostMapping("/validate")
    public ResponseEntity<ApiResponse<Map<String, Object>>> validateToken(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.fail(Constants.ResponseCode.UNAUTHORIZED, "Token is missing"));
        }

        String token = authHeader.substring(7);
        boolean isValid = authService.validateToken(token);

        Map<String, Object> result = new HashMap<>();
        result.put("valid", isValid);

        if (isValid) {
            result.put("user_id", authService.getUserIdFromToken(token));
        }

        return ResponseEntity.ok(ApiResponse.success(result));
    }

    /**
     * 检查邮箱是否已存在
     */
    @GetMapping("/check-email")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> checkEmail(@RequestParam String email) {
        // TODO: 实现检查邮箱逻辑
        Map<String, Boolean> result = new HashMap<>();
        result.put("exists", false);
        return ResponseEntity.ok(ApiResponse.success(result));
    }
}
