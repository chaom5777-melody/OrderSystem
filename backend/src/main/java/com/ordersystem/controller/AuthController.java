package com.ordersystem.controller;

import com.ordersystem.config.JwtUtil;
import com.ordersystem.model.User;
import com.ordersystem.service.AdminAuthService;
import com.ordersystem.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthService authService;

    @Autowired
    private AdminAuthService adminAuthService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/admin/login")
    public ResponseEntity<?> adminLogin(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");

        logger.info("管理员登录请求: {}", username);

        Map<String, Object> result = adminAuthService.login(username, password);

        if (result == null) {
            logger.warn("管理员登录失败: {}", username);
            Map<String, Object> error = new HashMap<>();
            error.put("code", 401);
            error.put("message", "用户名或密码错误");
            return ResponseEntity.status(401).body(error);
        }

        logger.info("管理员登录成功: {}", username);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/admin/register")
    public ResponseEntity<?> adminRegister(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");
        String nickname = request.get("nickname");

        try {
            var admin = adminAuthService.createAdmin(username, password, nickname);
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "注册成功");
            result.put("adminId", admin.getId());
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("code", 400);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PutMapping("/admin/profile")
    public ResponseEntity<?> updateAdminProfile(@RequestBody Map<String, String> request) {
        String adminIdStr = request.get("adminId");
        String nickname = request.get("nickname");

        if (adminIdStr == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("code", 400);
            error.put("message", "管理员ID不能为空");
            return ResponseEntity.badRequest().body(error);
        }

        try {
            Long adminId = Long.parseLong(adminIdStr);
            var admin = adminAuthService.updateNickname(adminId, nickname);
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "昵称更新成功");
            result.put("nickname", admin.getNickname());
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("code", 404);
            error.put("message", e.getMessage());
            return ResponseEntity.status(404).body(error);
        }
    }

    @PutMapping("/admin/password")
    public ResponseEntity<?> updateAdminPassword(@RequestBody Map<String, String> request) {
        String adminIdStr = request.get("adminId");
        String oldPassword = request.get("oldPassword");
        String newPassword = request.get("newPassword");

        if (adminIdStr == null || oldPassword == null || newPassword == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("code", 400);
            error.put("message", "参数不能为空");
            return ResponseEntity.badRequest().body(error);
        }

        if (newPassword.length() < 6) {
            Map<String, Object> error = new HashMap<>();
            error.put("code", 400);
            error.put("message", "新密码长度不能少于6位");
            return ResponseEntity.badRequest().body(error);
        }

        try {
            Long adminId = Long.parseLong(adminIdStr);
            boolean success = adminAuthService.updatePassword(adminId, oldPassword, newPassword);
            if (success) {
                Map<String, Object> result = new HashMap<>();
                result.put("code", 200);
                result.put("message", "密码更新成功");
                return ResponseEntity.ok(result);
            } else {
                Map<String, Object> error = new HashMap<>();
                error.put("code", 401);
                error.put("message", "原密码错误");
                return ResponseEntity.status(401).body(error);
            }
        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("code", 404);
            error.put("message", e.getMessage());
            return ResponseEntity.status(404).body(error);
        }
    }

    // 手机号登录
    @PostMapping("/login/phone")
    public ResponseEntity<?> loginWithPhone(@RequestBody Map<String, String> request) {
        String code = request.get("code");
        logger.info("开始手机号登录，验证码: {}", code);

        // 这里应该调用微信接口获取手机号，实际应用中需要实现
        String phone = "13800138000"; // 模拟手机号
        logger.info("模拟获取手机号: {}", phone);

        User user = authService.loginWithPhone(phone);
        String token = jwtUtil.generateToken(user.getId());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId());

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("refreshToken", refreshToken);
        response.put("user", user);

        logger.info("手机号登录成功，用户ID: {}", user.getId());
        return ResponseEntity.ok(response);
    }

    // 微信登录
    @PostMapping("/login/wechat")
    public ResponseEntity<?> loginWithWechat(@RequestBody Map<String, String> request) {
        String code = request.get("code");
        logger.info("开始微信登录，code: {}", code);

        // 这里应该调用微信接口获取openid，实际应用中需要实现
        String openid = "openid123456"; // 模拟openid
        logger.info("模拟获取openid: {}", openid);

        User user = authService.loginWithWechat(openid);
        String token = jwtUtil.generateToken(user.getId());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId());

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("refreshToken", refreshToken);
        response.put("user", user);

        logger.info("微信登录成功，用户ID: {}", user.getId());
        return ResponseEntity.ok(response);
    }

    // 用户名登录
    @PostMapping("/login")
    public ResponseEntity<?> loginWithUsername(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");
        logger.info("开始用户名登录，用户名: {}", username);

        if (username == null || password == null) {
            logger.warn("用户名或密码不能为空");
            Map<String, Object> error = new HashMap<>();
            error.put("code", 400);
            error.put("message", "用户名和密码不能为空");
            return ResponseEntity.badRequest().body(error);
        }

        var userOptional = authService.loginWithUsername(username, password);
        if (userOptional.isEmpty()) {
            logger.warn("用户名或密码错误");
            Map<String, Object> error = new HashMap<>();
            error.put("code", 401);
            error.put("message", "用户名或密码错误");
            return ResponseEntity.status(401).body(error);
        }

        User user = userOptional.get();
        String token = jwtUtil.generateToken(user.getId());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId());

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("refreshToken", refreshToken);
        response.put("user", user);

        logger.info("用户名登录成功，用户ID: {}", user.getId());
        return ResponseEntity.ok(response);
    }

    // 用户注册
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");
        String phone = request.get("phone");
        String nickname = request.get("nickname");
        logger.info("开始用户注册，用户名: {}", username);

        if (username == null || password == null || phone == null) {
            logger.warn("用户名、密码或手机号不能为空");
            Map<String, Object> error = new HashMap<>();
            error.put("code", 400);
            error.put("message", "用户名、密码和手机号不能为空");
            return ResponseEntity.badRequest().body(error);
        }

        var userOptional = authService.registerUser(username, password, phone, nickname);
        if (userOptional.isEmpty()) {
            logger.warn("用户名或手机号已存在");
            Map<String, Object> error = new HashMap<>();
            error.put("code", 409);
            error.put("message", "用户名或手机号已存在");
            return ResponseEntity.status(409).body(error);
        }

        User user = userOptional.get();
        String token = jwtUtil.generateToken(user.getId());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId());

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("refreshToken", refreshToken);
        response.put("user", user);

        logger.info("用户注册成功，用户ID: {}", user.getId());
        return ResponseEntity.ok(response);
    }

    // 密码重置
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> request) {
        String usernameOrPhone = request.get("usernameOrPhone");
        String newPassword = request.get("newPassword");
        logger.info("开始密码重置，用户名或手机号: {}", usernameOrPhone);

        if (usernameOrPhone == null || newPassword == null) {
            logger.warn("用户名/手机号或新密码不能为空");
            Map<String, Object> error = new HashMap<>();
            error.put("code", 400);
            error.put("message", "用户名/手机号和新密码不能为空");
            return ResponseEntity.badRequest().body(error);
        }

        boolean success = authService.resetPassword(usernameOrPhone, newPassword);
        if (!success) {
            logger.warn("用户不存在");
            Map<String, Object> error = new HashMap<>();
            error.put("code", 404);
            error.put("message", "用户不存在");
            return ResponseEntity.status(404).body(error);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "密码重置成功");

        logger.info("密码重置成功");
        return ResponseEntity.ok(response);
    }

    // 刷新令牌
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody Map<String, String> request) {
        String refreshToken = request.get("refreshToken");
        logger.info("开始刷新令牌");

        if (!jwtUtil.validateRefreshToken(refreshToken)) {
            logger.warn("刷新令牌无效");
            Map<String, Object> error = new HashMap<>();
            error.put("code", 401);
            error.put("message", "刷新令牌无效");
            return ResponseEntity.status(401).body(error);
        }

        String tokenType = jwtUtil.getTokenType(refreshToken);
        Map<String, Object> response = new HashMap<>();

        if ("refresh".equals(tokenType)) {
            Long userId = jwtUtil.getUserIdFromToken(refreshToken);
            String newToken = jwtUtil.generateToken(userId);
            response.put("token", newToken);
            response.put("refreshToken", jwtUtil.generateRefreshToken(userId));
        } else if ("admin_refresh".equals(tokenType)) {
            Map<String, Object> adminInfo = jwtUtil.getAdminInfoFromToken(refreshToken);
            Long adminId = Long.parseLong(adminInfo.get("adminId").toString());
            String username = adminInfo.get("username").toString();
            String newToken = jwtUtil.generateAdminToken(adminId, username);
            response.put("token", newToken);
            response.put("refreshToken", jwtUtil.generateAdminRefreshToken(adminId, username));
        }

        logger.info("令牌刷新成功");
        return ResponseEntity.ok(response);
    }
}