package com.plant.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.plant.entity.UserSetting;
import com.plant.mapper.UserSettingMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.regex.Pattern;

/**
 * 用户设置服务
 */
@Slf4j
@Service
public class UserSettingService {
    
    @Autowired
    private UserSettingMapper userSettingMapper;
    
    private static final Pattern TIME_PATTERN = Pattern.compile("^([0-1]?[0-9]|2[0-3]):[0-5][0-9]$");
    
    /**
     * 获取用户设置，如果不存在则创建默认设置
     */
    public UserSetting getOrCreateUserSetting(Long userId) {
        LambdaQueryWrapper<UserSetting> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserSetting::getUserId, userId);
        UserSetting setting = userSettingMapper.selectOne(wrapper);
        
        if (setting == null) {
            // 创建默认设置
            setting = new UserSetting();
            setting.setUserId(userId);
            setting.setEmailRemindEnabled(false);
            setting.setEmailRemindTime("08:00");
            setting.setCreateTime(LocalDateTime.now());
            setting.setUpdateTime(LocalDateTime.now());
            userSettingMapper.insert(setting);
            log.info("为用户创建默认设置，userId: {}", userId);
        }
        
        return setting;
    }
    
    /**
     * 更新用户设置
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateUserSetting(Long userId, Boolean emailRemindEnabled, String emailRemindTime) {
        UserSetting setting = getOrCreateUserSetting(userId);
        
        if (emailRemindEnabled != null) {
            setting.setEmailRemindEnabled(emailRemindEnabled);
        }
        
        if (emailRemindTime != null && !emailRemindTime.isEmpty()) {
            // 验证时间格式
            if (!TIME_PATTERN.matcher(emailRemindTime).matches()) {
                throw new IllegalArgumentException("时间格式错误，应为 HH:mm 格式，如：08:00");
            }
            setting.setEmailRemindTime(emailRemindTime);
        }
        
        setting.setUpdateTime(LocalDateTime.now());
        userSettingMapper.updateById(setting);
        log.info("更新用户设置，userId: {}, emailRemindEnabled: {}, emailRemindTime: {}", 
                userId, emailRemindEnabled, emailRemindTime);
    }
    
    /**
     * 更新自定义邮箱配置
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateCustomEmailSetting(Long userId, Boolean customEmailEnabled, 
                                         String customSmtpHost, Integer customSmtpPort,
                                         String customEmailUsername, String customEmailPassword) {
        UserSetting setting = getOrCreateUserSetting(userId);
        
        if (customEmailEnabled != null) {
            setting.setCustomEmailEnabled(customEmailEnabled);
        }
        
        if (customSmtpHost != null) {
            setting.setCustomSmtpHost(customSmtpHost);
        }
        
        if (customSmtpPort != null) {
            if (customSmtpPort < 1 || customSmtpPort > 65535) {
                throw new IllegalArgumentException("SMTP端口必须在1-65535之间");
            }
            setting.setCustomSmtpPort(customSmtpPort);
        }
        
        if (customEmailUsername != null) {
            // 验证邮箱格式
            if (!customEmailUsername.isEmpty() && !isValidEmail(customEmailUsername)) {
                throw new IllegalArgumentException("邮箱格式不正确");
            }
            setting.setCustomEmailUsername(customEmailUsername);
        }
        
        if (customEmailPassword != null) {
            // 密码加密存储（简单Base64编码，生产环境建议使用更强的加密方式）
            if (!customEmailPassword.isEmpty()) {
                setting.setCustomEmailPassword(java.util.Base64.getEncoder().encodeToString(customEmailPassword.getBytes()));
            } else {
                setting.setCustomEmailPassword(null);
            }
        }
        
        setting.setUpdateTime(LocalDateTime.now());
        userSettingMapper.updateById(setting);
        log.info("更新用户自定义邮箱配置，userId: {}, enabled: {}", userId, customEmailEnabled);
    }
    
    /**
     * 验证邮箱格式
     */
    private boolean isValidEmail(String email) {
        String emailPattern = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
        return Pattern.matches(emailPattern, email);
    }
    
    /**
     * 获取自定义邮箱密码（解密）
     */
    public String getDecryptedCustomEmailPassword(Long userId) {
        UserSetting setting = getOrCreateUserSetting(userId);
        if (setting.getCustomEmailPassword() == null || setting.getCustomEmailPassword().isEmpty()) {
            return null;
        }
        try {
            return new String(java.util.Base64.getDecoder().decode(setting.getCustomEmailPassword()));
        } catch (Exception e) {
            log.warn("解密自定义邮箱密码失败，userId: {}", userId, e);
            return null;
        }
    }
    
    /**
     * 获取用户设置
     */
    public UserSetting getUserSetting(Long userId) {
        return getOrCreateUserSetting(userId);
    }
    
    /**
     * 获取所有启用了邮箱提醒的用户设置
     */
    public java.util.List<UserSetting> getEnabledEmailRemindSettings() {
        LambdaQueryWrapper<UserSetting> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserSetting::getEmailRemindEnabled, true);
        return userSettingMapper.selectList(wrapper);
    }
}

