package com.yuchang.jwtdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring JWT Demo 项目启动类
 * <p>
 * 这是一个演示 Spring Security + JWT 认证的示例项目
 * </p>
 *
 * @author yuchang
 * @version 1.0
 * @since 2026-02-16
 */
@SpringBootApplication
public class SpringJwtDemoApplication {

    /**
     * 应用程序主入口方法
     * <p>
     * 启动 Spring Boot 应用程序，初始化 Spring 上下文
     * </p>
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(SpringJwtDemoApplication.class, args);
    }

}
