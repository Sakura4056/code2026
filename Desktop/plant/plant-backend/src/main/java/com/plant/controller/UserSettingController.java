package com.plant.controller;

import com.plant.common.Result;
import com.plant.entity.UserSetting;
import com.plant.service.UserSettingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 用户设置控制器
 */
@Slf4j
@RestController
@RequestMapping("/user/setting")
public class UserSettingController {
    
    @Autowired
    private UserSettingService userSettingService;
    
    @Autowired
    private com.plant.service.UserService userService;
    
    @Autowired
    private com.plant.service.MailService mailService;
    
    /**
     * 获取用户设置
     */
    @GetMapping
    public Result<UserSetting> getUserSetting(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        UserSetting setting = userSettingService.getUserSetting(userId);
        return Result.success(setting);
    }
    
    /**
     * 更新用户设置
     */
    @PutMapping
    public Result<?> updateUserSetting(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        
        Boolean emailRemindEnabled = null;
        String emailRemindTime = null;
        
        if (params.get("emailRemindEnabled") != null) {
            emailRemindEnabled = Boolean.valueOf(params.get("emailRemindEnabled").toString());
        }
        
        if (params.get("emailRemindTime") != null) {
            emailRemindTime = params.get("emailRemindTime").toString();
        }
        
        try {
            userSettingService.updateUserSetting(userId, emailRemindEnabled, emailRemindTime);
            return Result.success("设置更新成功");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("更新用户设置失败", e);
            return Result.error("更新设置失败");
        }
    }
    
    /**
     * 更新自定义邮箱配置
     */
    @PutMapping("/custom-email")
    public Result<?> updateCustomEmailSetting(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        
        Boolean customEmailEnabled = null;
        String customSmtpHost = null;
        Integer customSmtpPort = null;
        String customEmailUsername = null;
        String customEmailPassword = null;
        
        if (params.get("customEmailEnabled") != null) {
            customEmailEnabled = Boolean.valueOf(params.get("customEmailEnabled").toString());
        }
        
        if (params.get("customSmtpHost") != null) {
            customSmtpHost = params.get("customSmtpHost").toString();
        }
        
        if (params.get("customSmtpPort") != null) {
            try {
                customSmtpPort = Integer.valueOf(params.get("customSmtpPort").toString());
            } catch (NumberFormatException e) {
                return Result.error("SMTP端口必须是数字");
            }
        }
        
        if (params.get("customEmailUsername") != null) {
            customEmailUsername = params.get("customEmailUsername").toString();
        }
        
        if (params.get("customEmailPassword") != null) {
            customEmailPassword = params.get("customEmailPassword").toString();
        }
        
        try {
            userSettingService.updateCustomEmailSetting(userId, customEmailEnabled, 
                    customSmtpHost, customSmtpPort, customEmailUsername, customEmailPassword);
            return Result.success("自定义邮箱配置更新成功");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("更新自定义邮箱配置失败", e);
            return Result.error("更新配置失败");
        }
    }
    
    /**
     * 测试自定义邮箱配置
     */
    @PostMapping("/custom-email/test")
    public Result<?> testCustomEmail(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        
        // 获取用户邮箱
        com.plant.entity.User user = userService.getUserInfo(userId);
        if (user.getEmail() == null || user.getEmail().isEmpty()) {
            return Result.error("请先设置接收邮箱地址");
        }
        
        // 临时更新配置进行测试
        try {
            String customSmtpHost = params.get("customSmtpHost").toString();
            Integer customSmtpPort = Integer.valueOf(params.get("customSmtpPort").toString());
            String customEmailUsername = params.get("customEmailUsername").toString();
            String customEmailPassword = params.get("customEmailPassword").toString();
            
            // 验证必填字段
            if (customSmtpHost == null || customSmtpHost.isEmpty() 
                || customEmailUsername == null || customEmailUsername.isEmpty()
                || customEmailPassword == null || customEmailPassword.isEmpty()) {
                return Result.error("请填写完整的邮箱配置信息");
            }
            
            // 临时保存配置进行测试
            userSettingService.updateCustomEmailSetting(userId, true, 
                    customSmtpHost, customSmtpPort, customEmailUsername, customEmailPassword);
            
            // 发送测试邮件
            boolean success = mailService.sendSimpleMail(
                user.getEmail(),
                "【测试邮件】自定义邮箱配置测试",
                "这是一封测试邮件，如果您收到此邮件，说明您的自定义邮箱配置正确！",
                userId
            );
            
            if (success) {
                return Result.success("测试邮件发送成功，请检查您的邮箱");
            } else {
                return Result.error("测试邮件发送失败，请检查配置信息");
            }
        } catch (Exception e) {
            log.error("测试自定义邮箱失败", e);
            return Result.error("测试失败：" + e.getMessage());
        }
    }
}

