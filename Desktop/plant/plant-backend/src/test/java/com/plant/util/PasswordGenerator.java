package com.plant.util;

import cn.hutool.crypto.digest.BCrypt;

/**
 * 密码生成工具类
 * 用于生成测试用户的BCrypt密码哈希
 */
public class PasswordGenerator {
    
    public static void main(String[] args) {
        String password = "123456";
        
        // 生成BCrypt哈希（每次生成都不同，因为盐值随机）
        // 但都可以用于验证原始密码
        String hash1 = BCrypt.hashpw(password);
        String hash2 = BCrypt.hashpw(password);
        String hash3 = BCrypt.hashpw(password);
        
        System.out.println("原始密码: " + password);
        System.out.println("哈希值1: " + hash1);
        System.out.println("哈希值2: " + hash2);
        System.out.println("哈希值3: " + hash3);
        
        // 验证
        System.out.println("\n验证结果:");
        System.out.println("hash1验证: " + BCrypt.checkpw(password, hash1));
        System.out.println("hash2验证: " + BCrypt.checkpw(password, hash2));
        System.out.println("hash3验证: " + BCrypt.checkpw(password, hash3));
    }
}

