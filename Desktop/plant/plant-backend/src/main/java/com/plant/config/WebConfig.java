package com.plant.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Autowired
    private JwtInterceptor jwtInterceptor;
    
    @Override
    public void addInterceptors(@NonNull InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                    "/",                    // 根路径
                    "/api",                 // API根路径
                    "/api/",                // API根路径（带斜杠）
                    "/api/user/login",      // 登录接口
                    "/api/user/register",   // 注册接口
                    "/api/plant/info/list", // 植物信息列表（公开）
                    "/api/plant/info/detail/**", // 植物详情（公开）
                    "/api/test/**",         // 测试工具接口
                    "/error",               // Spring Boot错误页面
                    "/error/**",            // 所有错误页面
                    "/favicon.ico",         // 网站图标
                    "/swagger-ui/**",       // Swagger UI
                    "/v3/api-docs/**",      // OpenAPI文档
                    "/swagger-ui.html"      // Swagger UI页面
                );
    }
}

