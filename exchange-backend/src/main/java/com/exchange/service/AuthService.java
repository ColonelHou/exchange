package com.exchange.service;

import com.exchange.common.ExchangeException;
import com.exchange.common.JwtTokenProvider;
import com.exchange.domain.User;
import com.exchange.dto.LoginRequest;
import com.exchange.dto.LoginResponse;
import com.exchange.dto.RegisterRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 认证服务
 */
@Service
@Transactional
public class AuthService {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    /**
     * 用户登录
     */
    public LoginResponse login(LoginRequest request) {
        try {
            // 查找用户
            User user = userService.findByEmail(request.getEmail());

            // 验证密码
            if (!userService.verifyPassword(request.getEmail(), request.getPassword())) {
                throw new ExchangeException(401, "Invalid email or password");
            }

            // 检查账户状态
            if ("FROZEN".equals(user.getStatus())) {
                throw new ExchangeException(403, "Account is frozen");
            }

            if ("SUSPENDED".equals(user.getStatus())) {
                throw new ExchangeException(403, "Account is suspended");
            }

            // 生成 Token
            String accessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getEmail());
            String refreshToken = jwtTokenProvider.generateRefreshToken(user.getId(), user.getEmail());

            return LoginResponse.builder()
                    .user(user)
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .expiresIn(86400000L)  // 24 hours
                    .build();

        } catch (ExchangeException e) {
            throw e;
        } catch (Exception e) {
            throw new ExchangeException(401, "Invalid email or password");
        }
    }

    /**
     * 用户注册
     */
    public LoginResponse register(RegisterRequest request) {
        // 验证密码是否匹配
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new ExchangeException(400, "Passwords do not match");
        }

        // 检查邮箱是否已存在
        if (userService.emailExists(request.getEmail())) {
            throw new ExchangeException(400, "Email already registered");
        }

        // 创建新用户
        User user = userService.createUser(request.getEmail(), request.getPassword(), request.getNickname());

        // 生成 Token
        String accessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getEmail());
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getId(), user.getEmail());

        return LoginResponse.builder()
                .user(user)
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(86400000L)  // 24 hours
                .build();
    }

    /**
     * 刷新 Token
     */
    public LoginResponse refreshToken(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new ExchangeException(401, "Invalid refresh token");
        }

        Long userId = jwtTokenProvider.getUserIdFromToken(refreshToken);
        String email = jwtTokenProvider.getEmailFromToken(refreshToken);

        User user = userService.findById(userId);

        String newAccessToken = jwtTokenProvider.generateAccessToken(userId, email);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(userId, email);

        return LoginResponse.builder()
                .user(user)
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .expiresIn(86400000L)  // 24 hours
                .build();
    }

    /**
     * 验证 Token
     */
    public boolean validateToken(String token) {
        return jwtTokenProvider.validateToken(token);
    }

    /**
     * 从 Token 获取用户 ID
     */
    public Long getUserIdFromToken(String token) {
        return jwtTokenProvider.getUserIdFromToken(token);
    }
}
