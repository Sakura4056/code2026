package com.plant.controller;

import com.plant.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class IndexController {
    
    @GetMapping("/")
    public Result<Map<String, Object>> index() {
        Map<String, Object> info = new HashMap<>();
        info.put("name", "植物养护管理系统");
        info.put("version", "1.0.0");
        info.put("description", "Plant Management System API");
        info.put("baseUrl", "/api");
        info.put("endpoints", Map.of(
            "用户注册", "POST /api/user/register",
            "用户登录", "POST /api/user/login",
            "植物列表", "GET /api/plant/info/list",
            "我的植物", "GET /api/plant/user/list"
        ));
        return Result.success("欢迎使用植物养护管理系统API", info);
    }
}

