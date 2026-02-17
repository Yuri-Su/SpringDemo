package com.yuchang.springdemo.dto;

import lombok.Data;

/**
 * 登录请求DTO
 * <p>
 * 用于接收用户登录请求的用户名和密码
 * </p>
 *
 * @author yuchang
 * @version 1.0
 * @since 2026-02-16
 */
@Data
public class LoginRequest {

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码
     */
    private String password;
}
