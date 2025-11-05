package com.plant.config;

import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;

/**
 * 字符编码配置类
 * 确保应用使用 UTF-8 编码
 */
@Configuration
public class CharsetConfig {

    @PostConstruct
    public void setDefaultCharset() {
        // 设置系统默认字符集为 UTF-8
        System.setProperty("file.encoding", "UTF-8");
        System.setProperty("sun.jnu.encoding", "UTF-8");
        
        // 确保标准输出使用 UTF-8
        System.setOut(new java.io.PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new java.io.PrintStream(System.err, true, StandardCharsets.UTF_8));
    }
}

