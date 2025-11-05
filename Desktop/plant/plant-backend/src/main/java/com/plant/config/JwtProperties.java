package com.plant.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {
    /**
     * JWT密钥（HS256算法需要至少256位，建议使用64字符以上的随机字符串）
     * 生产环境请务必修改为强密钥，建议使用环境变量或配置中心管理
     */
    private String secret;
    
    /**
     * JWT过期时间（毫秒），默认24小时
     */
    private Long expiration;
}

