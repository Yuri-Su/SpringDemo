package com.yuchang.springdemo.controller;

import com.yuchang.springdemo.dto.LoginRequest;
import com.yuchang.springdemo.dto.LoginResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 认证控制器
 * <p>
 * 提供用户登录和登出等认证相关接口
 * </p>
 *
 * @author yuchang
 * @version 1.0
 * @since 2026-02-16
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;

    /**
     * 构造函数
     * <p>
     * 注入 AuthenticationManager 用于用户认证
     * </p>
     *
     * @param authenticationManager Spring Security 认证管理器
     */
    public AuthController(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    /**
     * 用户登录接口
     * <p>
     * 使用用户名和密码进行认证，认证成功后将认证信息保存到 SecurityContext 和 Session 中，并返回用户信息
     * </p>
     *
     * @param loginRequest 登录请求对象，包含用户名和密码
     * @param request      HTTP 请求对象，用于获取 Session
     * @return LoginResponse 登录响应对象
     */
    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest loginRequest, HttpServletRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );

            SecurityContext securityContext = SecurityContextHolder.getContext();
            securityContext.setAuthentication(authentication);

            request.getSession(true).setAttribute(
                    HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                    securityContext
            );

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            List<String> roles = userDetails.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toList());

            return new LoginResponse(
                    true,
                    "登录成功",
                    userDetails.getUsername(),
                    roles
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
}
