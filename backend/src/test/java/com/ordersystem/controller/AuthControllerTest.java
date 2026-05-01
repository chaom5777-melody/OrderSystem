package com.ordersystem.controller;

import com.ordersystem.config.JwtUtil;
import com.ordersystem.service.AuthService;
import com.ordersystem.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthControllerTest {

    @Mock
    private AuthService authService;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthController authController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(authController).build();
        // 模拟JWT token生成
        when(jwtUtil.generateToken(anyLong())).thenReturn("test-token");
    }

    @Test
    void testLoginWithPhone() throws Exception {
        // 准备测试数据
        User user = new User();
        user.setId(1L);
        user.setPhone("13800138000");

        // 模拟行为
        when(authService.loginWithPhone("13800138000")).thenReturn(user);

        // 执行测试
        mockMvc.perform(post("/api/auth/login/phone")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\":\"123456\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.user.id").value(1))
                .andExpect(jsonPath("$.user.phone").value("13800138000"));

        // 验证结果
        verify(authService, times(1)).loginWithPhone("13800138000");
    }

    @Test
    void testLoginWithWechat() throws Exception {
        // 准备测试数据
        User user = new User();
        user.setId(1L);
        user.setOpenid("openid123456");

        // 模拟行为
        when(authService.loginWithWechat("openid123456")).thenReturn(user);

        // 执行测试
        mockMvc.perform(post("/api/auth/login/wechat")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\":\"123456\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.user.id").value(1))
                .andExpect(jsonPath("$.user.openid").value("openid123456"));

        // 验证结果
        verify(authService, times(1)).loginWithWechat("openid123456");
    }
}
