package com.yuchang.springdemo.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 测试控制器
 * <p>
 * 提供各种测试接口，用于演示 Spring Security 的权限控制功能
 * </p>
 *
 * @author yuchang
 * @version 1.0
 * @since 2026-02-16
 */
@RestController
public class TestController {

    /**
     * 公共接口 - 无需认证
     * <p>
     * 任何人都可以访问该接口，无需登录
     * </p>
     *
     * @return String 欢迎信息
     */
    @GetMapping("/public/hello")
    public String publicHello() {
        return "Hello, Public!";
    }

    /**
     * 管理员接口 - 仅 ADMIN 角色可访问
     * <p>
     * 只有拥有 ADMIN 角色的用户才能访问该接口
     * </p>
     *
     * @return String 管理员欢迎信息
     */
    @GetMapping("/admin/hello")
    public String adminHello() {
        return "Hello, Admin!";
    }

    /**
     * 普通用户接口 - 仅 USER 角色可访问
     * <p>
     * 只有拥有 USER 角色的用户才能访问该接口
     * </p>
     *
     * @return String 普通用户欢迎信息
     */
    @GetMapping("/user/hello")
    public String userHello() {
        return "Hello, User!";
    }

    /**
     * 获取当前登录用户信息
     * <p>
     * 返回当前已登录用户的用户名和角色信息
     * </p>
     *
     * @param authentication Spring Security 认证对象
     * @return Map&lt;String, Object&gt; 包含用户信息的 Map 对象
     */
    @GetMapping("/user/info")
    public Map<String, Object> getUserInfo(Authentication authentication) {
        Map<String, Object> userInfo = new HashMap<>();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails userDetails) {
            userInfo.put("username", userDetails.getUsername());
            userInfo.put("roles", userDetails.getAuthorities());
        }
        return userInfo;
    }
}
