package com.ordersystem.service;

import com.ordersystem.model.User;
import com.ordersystem.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AuthService authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testLoginWithPhone_existingUser() {
        // 准备测试数据
        String phone = "13800138000";
        User existingUser = new User();
        existingUser.setId(1L);
        existingUser.setPhone(phone);
        existingUser.setNickname("用户8000");

        // 模拟行为
        when(userRepository.findByPhone(phone)).thenReturn(Optional.of(existingUser));

        // 执行测试
        User result = authService.loginWithPhone(phone);

        // 验证结果
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(phone, result.getPhone());
        assertEquals("用户8000", result.getNickname());
        verify(userRepository, times(1)).findByPhone(phone);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testLoginWithPhone_newUser() {
        // 准备测试数据
        String phone = "13800138001";

        // 模拟行为
        when(userRepository.findByPhone(phone)).thenReturn(Optional.empty());
        User newUser = new User();
        newUser.setId(2L);
        newUser.setPhone(phone);
        newUser.setNickname("用户8001");
        when(userRepository.save(any(User.class))).thenReturn(newUser);

        // 执行测试
        User result = authService.loginWithPhone(phone);

        // 验证结果
        assertNotNull(result);
        assertEquals(2L, result.getId());
        assertEquals(phone, result.getPhone());
        assertEquals("用户8001", result.getNickname());
        verify(userRepository, times(1)).findByPhone(phone);
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void testLoginWithWechat_existingUser() {
        // 准备测试数据
        String openid = "openid123456";
        User existingUser = new User();
        existingUser.setId(1L);
        existingUser.setOpenid(openid);
        existingUser.setNickname("微信用户");

        // 模拟行为
        when(userRepository.findByOpenid(openid)).thenReturn(Optional.of(existingUser));

        // 执行测试
        User result = authService.loginWithWechat(openid);

        // 验证结果
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(openid, result.getOpenid());
        assertEquals("微信用户", result.getNickname());
        verify(userRepository, times(1)).findByOpenid(openid);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testLoginWithWechat_newUser() {
        // 准备测试数据
        String openid = "openid789012";

        // 模拟行为
        when(userRepository.findByOpenid(openid)).thenReturn(Optional.empty());
        User newUser = new User();
        newUser.setId(2L);
        newUser.setOpenid(openid);
        newUser.setNickname("微信用户");
        when(userRepository.save(any(User.class))).thenReturn(newUser);

        // 执行测试
        User result = authService.loginWithWechat(openid);

        // 验证结果
        assertNotNull(result);
        assertEquals(2L, result.getId());
        assertEquals(openid, result.getOpenid());
        assertEquals("微信用户", result.getNickname());
        verify(userRepository, times(1)).findByOpenid(openid);
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void testGetUserById() {
        // 准备测试数据
        Long userId = 1L;
        User user = new User();
        user.setId(userId);
        user.setPhone("13800138000");

        // 模拟行为
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // 执行测试
        Optional<User> result = authService.getUserById(userId);

        // 验证结果
        assertNotNull(result);
        assertEquals(true, result.isPresent());
        assertEquals(userId, result.get().getId());
        verify(userRepository, times(1)).findById(userId);
    }

    @Test
    void testRegisterUser() {
        // 准备测试数据
        String username = "testuser";
        String password = "password123";
        String phone = "13800138002";
        String nickname = "测试用户";

        // 模拟行为
        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());
        when(userRepository.findByPhone(phone)).thenReturn(Optional.empty());
        User newUser = new User();
        newUser.setId(3L);
        newUser.setUsername(username);
        newUser.setPassword(password);
        newUser.setPhone(phone);
        newUser.setNickname(nickname);
        newUser.setRole("USER");
        when(userRepository.save(any(User.class))).thenReturn(newUser);

        // 执行测试
        Optional<User> result = authService.registerUser(username, password, phone, nickname);

        // 验证结果
        assertNotNull(result);
        assertEquals(true, result.isPresent());
        assertEquals(3L, result.get().getId());
        assertEquals(username, result.get().getUsername());
        assertEquals(phone, result.get().getPhone());
        assertEquals(nickname, result.get().getNickname());
        assertEquals("USER", result.get().getRole());
        verify(userRepository, times(1)).findByUsername(username);
        verify(userRepository, times(1)).findByPhone(phone);
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void testLoginWithUsername_existingUser() {
        // 准备测试数据
        String username = "testuser";
        String password = "password123";
        User existingUser = new User();
        existingUser.setId(1L);
        existingUser.setUsername(username);
        existingUser.setPassword(org.springframework.security.crypto.bcrypt.BCrypt.hashpw(password,
                org.springframework.security.crypto.bcrypt.BCrypt.gensalt()));

        // 模拟行为
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(existingUser));

        // 执行测试
        Optional<User> result = authService.loginWithUsername(username, password);

        // 验证结果
        assertNotNull(result);
        assertEquals(true, result.isPresent());
        assertEquals(1L, result.get().getId());
        assertEquals(username, result.get().getUsername());
        verify(userRepository, times(1)).findByUsername(username);
    }

    @Test
    void testResetPassword() {
        // 准备测试数据
        String usernameOrPhone = "testuser";
        String newPassword = "newpassword123";
        User user = new User();
        user.setId(1L);
        user.setUsername(usernameOrPhone);

        // 模拟行为
        when(userRepository.findByUsernameOrPhone(usernameOrPhone, usernameOrPhone)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        // 执行测试
        boolean result = authService.resetPassword(usernameOrPhone, newPassword);

        // 验证结果
        assertEquals(true, result);
        verify(userRepository, times(1)).findByUsernameOrPhone(usernameOrPhone, usernameOrPhone);
        verify(userRepository, times(1)).save(any(User.class));
    }
}