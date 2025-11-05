package com.plant.controller;

import cn.hutool.crypto.digest.BCrypt;
import com.plant.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 测试工具Controller
 * 用于生成BCrypt密码哈希（仅开发环境使用）
 */
@RestController
@RequestMapping("/test")
public class TestController {
    
    /**
     * 生成BCrypt密码哈希
     * 仅用于开发环境生成测试用户密码
     * 
     * @param password 原始密码，默认为"123456"
     * @return 密码哈希值
     */
    @GetMapping("/generate-password")
    public Result<Map<String, String>> generatePassword(@RequestParam(defaultValue = "123456") String password) {
        String hash = BCrypt.hashpw(password);
        boolean verified = BCrypt.checkpw(password, hash);
        
        Map<String, String> result = new HashMap<>();
        result.put("originalPassword", password);
        result.put("bcryptHash", hash);
        result.put("verified", String.valueOf(verified));
        result.put("sql", String.format("'%s'", hash));
        
        return Result.success("密码哈希生成成功", result);
    }
}

