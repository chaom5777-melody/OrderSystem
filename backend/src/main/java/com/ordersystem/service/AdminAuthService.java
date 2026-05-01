package com.ordersystem.service;

import com.ordersystem.config.JwtUtil;
import com.ordersystem.model.AdminUser;
import com.ordersystem.repository.AdminUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AdminAuthService {

    private static final Logger logger = LoggerFactory.getLogger(AdminAuthService.class);

    private final AdminUserRepository adminUserRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public AdminAuthService(AdminUserRepository adminUserRepository, JwtUtil jwtUtil, PasswordEncoder passwordEncoder) {
        this.adminUserRepository = adminUserRepository;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    public Map<String, Object> login(String username, String password) {
        logger.info("管理员登录: {}", username);

        AdminUser admin = adminUserRepository.findByUsernameAndEnabled(username, true)
                .orElse(null);

        if (admin == null) {
            logger.warn("管理员不存在: {}", username);
            return null;
        }

        if (!passwordEncoder.matches(password, admin.getPassword())) {
            logger.warn("管理员密码错误: {}", username);
            return null;
        }

        String token = jwtUtil.generateAdminToken(admin.getId(), admin.getUsername());
        String refreshToken = jwtUtil.generateAdminRefreshToken(admin.getId(), admin.getUsername());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("refreshToken", refreshToken);
        result.put("adminId", admin.getId());
        result.put("username", admin.getUsername());
        result.put("nickname", admin.getNickname());

        logger.info("管理员登录成功: {}", username);
        return result;
    }

    public boolean validateAdminToken(String token) {
        return jwtUtil.validateAdminToken(token);
    }

    public Map<String, Object> getAdminInfoFromToken(String token) {
        return jwtUtil.getAdminInfoFromToken(token);
    }

    public AdminUser createAdmin(String username, String password, String nickname) {
        if (adminUserRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("用户名已存在");
        }

        AdminUser admin = new AdminUser();
        admin.setUsername(username);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setNickname(nickname);
        admin.setEnabled(true);

        return adminUserRepository.save(admin);
    }

    public AdminUser getAdminById(Long id) {
        return adminUserRepository.findById(id).orElse(null);
    }

    public AdminUser updateNickname(Long id, String nickname) {
        AdminUser admin = adminUserRepository.findById(id).orElse(null);
        if (admin == null) {
            throw new IllegalArgumentException("管理员不存在");
        }
        admin.setNickname(nickname);
        return adminUserRepository.save(admin);
    }

    public boolean updatePassword(Long id, String oldPassword, String newPassword) {
        AdminUser admin = adminUserRepository.findById(id).orElse(null);
        if (admin == null) {
            throw new IllegalArgumentException("管理员不存在");
        }
        if (!passwordEncoder.matches(oldPassword, admin.getPassword())) {
            return false;
        }
        admin.setPassword(passwordEncoder.encode(newPassword));
        adminUserRepository.save(admin);
        return true;
    }
}