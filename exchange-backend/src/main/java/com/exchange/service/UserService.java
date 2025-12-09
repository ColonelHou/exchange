package com.exchange.service;

import com.exchange.common.ExchangeException;
import com.exchange.domain.User;
import com.exchange.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

/**
 * 用户服务
 */
@Service
@Transactional
public class UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * 通过邮箱查找用户
     */
    public User findByEmail(String email) {
        User user = userMapper.selectByEmail(email);
        if (user == null) {
            throw new ExchangeException(404, "User not found");
        }
        return user;
    }

    /**
     * 通过 ID 查找用户
     */
    public User findById(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new ExchangeException(404, "User not found");
        }
        return user;
    }

    /**
     * 验证密码
     */
    public boolean verifyPassword(String email, String password) {
        User user = findByEmail(email);
        return passwordEncoder.matches(password, user.getPasswordHash());
    }

    /**
     * 检查邮箱是否已注册
     */
    public boolean emailExists(String email) {
        User user = userMapper.selectByEmail(email);
        return user != null;
    }

    /**
     * 通过手机号查找用户
     */
    public User findByPhone(String phone) {
        User user = userMapper.selectByPhone(phone);
        if (user == null) {
            throw new ExchangeException(404, "User not found");
        }
        return user;
    }

    /**
     * 检查手机号是否已注册
     */
    public boolean phoneExists(String phone) {
        User user = userMapper.selectByPhone(phone);
        return user != null;
    }

    /**
     * 创建新用户
     */
    public User createUser(String email, String password, String nickname) {
        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setNickname(nickname);
        user.setStatus("ACTIVE");
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        userMapper.insert(user);
        return user;
    }
}
