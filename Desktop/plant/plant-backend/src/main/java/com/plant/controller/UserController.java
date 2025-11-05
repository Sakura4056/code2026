package com.plant.controller;

import com.plant.common.Result;
import com.plant.dto.UserLoginDTO;
import com.plant.dto.UserRegisterDTO;
import com.plant.entity.User;
import com.plant.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/user")
@Validated
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @PostMapping("/register")
    public Result<Map<String, String>> register(@Valid @RequestBody UserRegisterDTO dto) {
        String token = userService.register(
            dto.getUsername(), 
            dto.getPassword(), 
            dto.getPhone(), 
            dto.getNickname()
        );
        Map<String, String> result = new HashMap<>();
        result.put("token", token);
        return Result.success("注册成功", result);
    }
    
    @PostMapping("/login")
    public Result<Map<String, String>> login(@Valid @RequestBody UserLoginDTO dto) {
        String token = userService.login(dto.getUsername(), dto.getPassword());
        Map<String, String> result = new HashMap<>();
        result.put("token", token);
        return Result.success("登录成功", result);
    }
    
    @GetMapping("/info")
    public Result<User> getUserInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        User user = userService.getUserInfo(userId);
        return Result.success(user);
    }
    
    @PutMapping("/info")
    public Result<?> updateUserInfo(@RequestBody Map<String, String> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String nickname = params.get("nickname");
        String phone = params.get("phone");
        String email = params.get("email");
        String avatar = params.get("avatar");
        
        userService.updateUserInfo(userId, nickname, phone, email, avatar);
        return Result.success("更新成功");
    }
    
    @PutMapping("/password")
    public Result<?> changePassword(@RequestBody Map<String, String> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        
        if (oldPassword == null || newPassword == null) {
            return Result.error("原密码和新密码不能为空");
        }
        
        userService.changePassword(userId, oldPassword, newPassword);
        return Result.success("密码修改成功");
    }
}

