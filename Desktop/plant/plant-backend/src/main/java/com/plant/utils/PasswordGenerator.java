package com.plant.utils;

import cn.hutool.crypto.digest.BCrypt;

/**
 * 密码生成工具类
 * 用于生成测试用户的BCrypt密码哈希
 * 
 * 运行方式：
 * 1. IDE中直接运行 main 方法
 * 2. 命令行：mvn exec:java -Dexec.mainClass="com.plant.utils.PasswordGenerator"
 */
public class PasswordGenerator {
    
    public static void main(String[] args) {
        String password = args.length > 0 ? args[0] : "123456";
        
        System.out.println("=== BCrypt密码哈希生成器 ===");
        System.out.println("原始密码: " + password);
        System.out.println("\n生成的哈希值（用于SQL文件）:");
        
        for (int i = 0; i < 3; i++) {
            String hash = BCrypt.hashpw(password);
            System.out.println("'" + hash + "'");
            
            // 验证
            boolean verified = BCrypt.checkpw(password, hash);
            System.out.println("  验证: " + verified);
        }
        
        System.out.println("\n提示：BCrypt每次生成的哈希值都不同，但都可以验证原始密码");
    }
}

