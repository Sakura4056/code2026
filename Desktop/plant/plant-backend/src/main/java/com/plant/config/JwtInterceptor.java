package com.plant.config;

import com.plant.common.BusinessException;
import com.plant.utils.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;

@Slf4j
@Component
public class JwtInterceptor implements HandlerInterceptor {
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) {
        String method = request.getMethod();
        String path = request.getRequestURI();
        
        // 放行OPTIONS请求（CORS预检请求）
        if ("OPTIONS".equals(method)) {
            return true;
        }
        
        // 放行根路径和错误页面
        if (path.equals("/") || path.equals("/api") || path.equals("/api/") || path.startsWith("/error")) {
            return true;
        }
        
        // 放行登录、注册等公开接口
        if (isPublicPath(path)) {
            return true;
        }
        
        // 放行Swagger相关路径
        if (path.contains("/swagger-ui") || path.contains("/v3/api-docs") || path.contains("/swagger-ui.html")) {
            return true;
        }
        
        // 获取token
        String authHeader = request.getHeader("Authorization");
        if (!StringUtils.hasText(authHeader)) {
            log.warn("请求路径 {} 需要认证，但未提供Authorization头", path);
            throw new BusinessException(401, "未登录或token无效");
        }
        
        if (!authHeader.startsWith("Bearer ")) {
            log.warn("请求路径 {} 的Authorization头格式错误: {}", path, authHeader);
            throw new BusinessException(401, "未登录或token无效");
        }
        
        String token = authHeader.substring(7);
        
        // 验证token
        if (!jwtUtil.validateToken(token)) {
            log.warn("请求路径 {} 的token验证失败", path);
            throw new BusinessException(401, "token已过期");
        }
        
        // 将用户信息存入request
        try {
            Long userId = jwtUtil.getUserIdFromToken(token);
            request.setAttribute("userId", userId);
            log.debug("用户 {} 访问路径: {}", userId, path);
        } catch (Exception e) {
            log.error("从token中获取用户信息失败", e);
            throw new BusinessException(401, "token解析失败");
        }
        
        return true;
    }
    
        /**
         * 判断是否为公开路径（不需要认证）
         */
        private boolean isPublicPath(String path) {
            return path.contains("/user/login") || 
                   path.contains("/user/register") || 
                   path.contains("/plant/info/list") || 
                   path.contains("/plant/info/detail") ||
                   path.contains("/test/"); // 测试工具接口（仅开发环境）
        }
}

