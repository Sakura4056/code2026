package com.plant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户设置实体
 */
@Data
@TableName("t_user_setting")
public class UserSetting {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @TableField("user_id")
    private Long userId; // 用户ID
    
    @TableField("email_remind_enabled")
    private Boolean emailRemindEnabled; // 邮箱提醒开关（0-关闭/1-开启）
    
    @TableField("email_remind_time")
    private String emailRemindTime; // 邮箱提醒时间（格式：HH:mm，如：08:00）
    
    // 自定义邮箱配置
    @TableField("custom_email_enabled")
    private Boolean customEmailEnabled; // 是否使用自定义邮箱发送（0-使用系统默认/1-使用自定义）
    
    @TableField("custom_smtp_host")
    private String customSmtpHost; // 自定义SMTP服务器地址（如：smtp.qq.com）
    
    @TableField("custom_smtp_port")
    private Integer customSmtpPort; // 自定义SMTP端口（587-TLS，465-SSL）
    
    @TableField("custom_email_username")
    private String customEmailUsername; // 自定义发件人邮箱账号
    
    @TableField("custom_email_password")
    private String customEmailPassword; // 自定义邮箱授权码/密码（加密存储）
    
    @TableField("create_time")
    private LocalDateTime createTime;
    
    @TableField("update_time")
    private LocalDateTime updateTime;
}

