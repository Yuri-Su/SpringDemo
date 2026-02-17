package com.yuchang.jwtdemo.controller;

import com.yuchang.jwtdemo.dto.LoginRequest;
import com.yuchang.jwtdemo.dto.LoginResponse;
import com.yuchang.jwtdemo.util.JwtUtils;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 认证控制器
 * <p>
 * 提供用户登录和获取用户信息等认证相关接口
 * </p>
 *
 * @author yuchang
 * @version 1.0
 * @since 2026-02-16
 */
@RestController
@RequestMapping
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    /**
     * 构造函数
     *
     * @param authenticationManager 认证管理器
     * @param jwtUtils              JWT 工具类
     */
    public AuthController(AuthenticationManager authenticationManager, JwtUtils jwtUtils) {
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
    }

    /**
     * 用户登录接口
     * <p>
     * 使用用户名和密码进行认证，认证成功后返回 JWT Token
     * </p>
     *
     * @param loginRequest 登录请求对象
     * @return LoginResponse 登录响应对象
     */
    @PostMapping("/api/auth/login")
    public LoginResponse login(@RequestBody LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String token = jwtUtils.generateToken(userDetails);

            return new LoginResponse(
                    true,
                    "登录成功",
                    token,
                    userDetails.getUsername()
            );
        } catch (AuthenticationException e) {
            return new LoginResponse(
                    false,
                    "登录失败：用户名或密码错误",
                    null,
                    null
            );
        }
    }

    /**
     * 获取当前登录用户信息
     * <p>
     * 返回当前已登录用户的用户名和角色信息
     * </p>
     *
     * @param authentication 认证对象
     * @return Map 用户信息
     */
    @GetMapping("/user/info")
    public Map<String, Object> getUserInfo(Authentication authentication) {
        if (authentication != null) {
            return Map.of(
                    "username", authentication.getName(),
                    "authorities", authentication.getAuthorities()
            );
        }
        return Map.of("error", "未登录");
    }
}
