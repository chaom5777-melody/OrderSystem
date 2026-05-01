package com.ordersystem.service;

import com.ordersystem.model.User;
import com.ordersystem.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {
    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    
    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }
    
    // 手机号登录
    public User loginWithPhone(String phone) {
        logger.info("手机号登录，手机号: {}", phone);
        Optional<User> userOptional = userRepository.findByPhone(phone);
        
        if (userOptional.isPresent()) {
            logger.info("用户已存在，ID: {}", userOptional.get().getId());
            return userOptional.get();
        } else {
            // 创建新用户
            logger.info("创建新用户，手机号: {}", phone);
            User user = new User();
            user.setPhone(phone);
            user.setNickname("用户" + phone.substring(7));
            user.setRole("USER");
            User savedUser = userRepository.save(user);
            logger.info("新用户创建成功，ID: {}", savedUser.getId());
            return savedUser;
        }
    }
    
    // 微信登录
    public User loginWithWechat(String openid) {
        logger.info("微信登录，openid: {}", openid);
        Optional<User> userOptional = userRepository.findByOpenid(openid);
        
        if (userOptional.isPresent()) {
            logger.info("用户已存在，ID: {}", userOptional.get().getId());
            return userOptional.get();
        } else {
            // 创建新用户
            logger.info("创建新用户，openid: {}", openid);
            User user = new User();
            user.setOpenid(openid);
            user.setNickname("微信用户");
            user.setRole("USER");
            User savedUser = userRepository.save(user);
            logger.info("新用户创建成功，ID: {}", savedUser.getId());
            return savedUser;
        }
    }
    
    // 用户名和密码登录
    public Optional<User> loginWithUsername(String username, String password) {
        logger.info("用户名登录，用户名: {}", username);
        Optional<User> userOptional = userRepository.findByUsername(username);
        
        if (userOptional.isPresent() && passwordEncoder.matches(password, userOptional.get().getPassword())) {
            logger.info("登录成功，用户ID: {}", userOptional.get().getId());
            return userOptional;
        } else {
            logger.warn("登录失败，用户名或密码错误");
            return Optional.empty();
        }
    }
    
    // 用户注册
    public Optional<User> registerUser(String username, String password, String phone, String nickname) {
        logger.info("用户注册，用户名: {}", username);
        
        // 检查用户名是否已存在
        if (userRepository.findByUsername(username).isPresent()) {
            logger.warn("注册失败，用户名已存在");
            return Optional.empty();
        }
        
        // 检查手机号是否已存在
        if (userRepository.findByPhone(phone).isPresent()) {
            logger.warn("注册失败，手机号已存在");
            return Optional.empty();
        }
        
        // 创建新用户
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setPhone(phone);
        user.setNickname(nickname != null ? nickname : "用户" + phone.substring(7));
        user.setRole("USER");
        
        User savedUser = userRepository.save(user);
        logger.info("用户注册成功，ID: {}", savedUser.getId());
        return Optional.of(savedUser);
    }
    
    // 密码重置
    public boolean resetPassword(String usernameOrPhone, String newPassword) {
        logger.info("密码重置，用户名或手机号: {}", usernameOrPhone);
        Optional<User> userOptional = userRepository.findByUsernameOrPhone(usernameOrPhone, usernameOrPhone);
        
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
            logger.info("密码重置成功，用户ID: {}", user.getId());
            return true;
        } else {
            logger.warn("密码重置失败，用户不存在");
            return false;
        }
    }
    
    // 根据ID获取用户
    public Optional<User> getUserById(Long id) {
        logger.info("根据ID获取用户，ID: {}", id);
        return userRepository.findById(id);
    }
}