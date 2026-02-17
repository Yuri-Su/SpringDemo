package com.yuchang.springdemo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security 配置类
 * <p>
 * 该类负责配置 Spring Security 的安全策略，包括：
 * <ul>
 *     <li>密码加密方式</li>
 *     <li>用户认证信息</li>
 *     <li>请求授权规则</li>
 *     <li>登录和退出配置</li>
 *     <li>自定义认证管理器</li>
 * </ul>
 * </p>
 *
 * @author yuchang
 * @version 1.0
 * @since 2026-02-16
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * 配置密码加密器
     * <p>
     * 使用 BCrypt 算法对密码进行加密存储，提高安全性
     * </p>
     *
     * @return PasswordEncoder BCrypt 密码加密器实例
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 配置用户详情服务
     * <p>
     * 使用内存存储方式创建测试用户，包含：
     * <ul>
     *     <li>admin - 管理员角色（ADMIN）</li>
     *     <li>user - 普通用户角色（USER）</li>
     * </ul>
     * </p>
     *
     * @return UserDetailsService 内存用户详情管理器
     */
    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails admin = User.withUsername("admin")
                .password(passwordEncoder().encode("123456"))
                .roles("ADMIN", "USER")
                .build();

        UserDetails user = User.withUsername("user")
                .password(passwordEncoder().encode("123456"))
                .roles("USER")
                .build();

        return new InMemoryUserDetailsManager(admin, user);
    }

    /**
     * 配置认证管理器
     * <p>
     * 创建自定义的 AuthenticationManager，使用 DaoAuthenticationProvider，
     * 并显式设置密码编码器
     * </p>
     *
     * @param userDetailsService 用户详情服务
     * @param passwordEncoder    密码加密器
     * @return AuthenticationManager 认证管理器实例
     */
    @Bean
    public AuthenticationManager authenticationManager(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider(userDetailsService);
        authenticationProvider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(authenticationProvider);
    }

    /**
     * 配置安全过滤链
     * <p>
     * 定义 HTTP 请求的安全规则，包括：
     * <ul>
     *     <li>禁用 CSRF 保护（演示环境）</li>
     *     <li>配置接口访问权限</li>
     *     <li>放行自定义登录接口</li>
     *     <li>配置其他请求的认证规则</li>
     * </ul>
     * </p>
     *
     * @param http HttpSecurity 配置对象
     * @return SecurityFilterChain 安全过滤链实例
     * @throws Exception 配置异常
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/public/**").permitAll()
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/user/**").hasRole("USER")
                        .anyRequest().authenticated())
                .securityContext(securityContext -> securityContext.requireExplicitSave(false));
        return http.build();
    }
}
