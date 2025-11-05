package com.plant.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Service;

import java.util.Properties;

/**
 * 邮件服务
 */
@Slf4j
@Service
public class MailService {
    
    @Autowired(required = false)
    private JavaMailSender mailSender;
    
    @Autowired
    private UserSettingService userSettingService;
    
    @Value("${spring.mail.username:}")
    private String fromEmail;
    
    /**
     * 获取邮件发送器（支持自定义邮箱配置）
     */
    private JavaMailSender getMailSender(Long userId) {
        if (userId == null) {
            return mailSender;
        }
        
        // 获取用户设置
        com.plant.entity.UserSetting setting = userSettingService.getOrCreateUserSetting(userId);
        
        // 如果用户启用了自定义邮箱，使用自定义配置
        if (setting.getCustomEmailEnabled() != null && setting.getCustomEmailEnabled() 
            && setting.getCustomSmtpHost() != null && !setting.getCustomSmtpHost().isEmpty()
            && setting.getCustomEmailUsername() != null && !setting.getCustomEmailUsername().isEmpty()) {
            
            try {
                JavaMailSenderImpl customMailSender = new JavaMailSenderImpl();
                customMailSender.setHost(setting.getCustomSmtpHost());
                customMailSender.setPort(setting.getCustomSmtpPort() != null ? setting.getCustomSmtpPort() : 587);
                customMailSender.setUsername(setting.getCustomEmailUsername());
                
                // 解密密码
                String password = userSettingService.getDecryptedCustomEmailPassword(userId);
                if (password != null && !password.isEmpty()) {
                    customMailSender.setPassword(password);
                } else {
                    log.warn("用户自定义邮箱密码为空，userId: {}", userId);
                    return mailSender; // 回退到系统默认
                }
                
                Properties props = customMailSender.getJavaMailProperties();
                props.put("mail.transport.protocol", "smtp");
                props.put("mail.smtp.auth", "true");
                props.put("mail.smtp.starttls.enable", "true");
                props.put("mail.smtp.starttls.required", "true");
                props.put("mail.smtp.connectiontimeout", "5000");
                props.put("mail.smtp.timeout", "5000");
                props.put("mail.smtp.writetimeout", "5000");
                
                // 如果是SSL端口（465），使用SSL
                if (setting.getCustomSmtpPort() != null && setting.getCustomSmtpPort() == 465) {
                    props.put("mail.smtp.socketFactory.port", "465");
                    props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
                    props.put("mail.smtp.socketFactory.fallback", "false");
                }
                
                log.debug("使用用户自定义邮箱发送，userId: {}, host: {}", userId, setting.getCustomSmtpHost());
                return customMailSender;
            } catch (Exception e) {
                log.error("创建自定义邮件发送器失败，回退到系统默认，userId: {}", userId, e);
                return mailSender;
            }
        }
        
        // 使用系统默认
        return mailSender;
    }
    
    /**
     * 获取发件人邮箱（支持自定义邮箱）
     */
    private String getFromEmail(Long userId) {
        if (userId == null) {
            return fromEmail;
        }
        
        com.plant.entity.UserSetting setting = userSettingService.getOrCreateUserSetting(userId);
        if (setting.getCustomEmailEnabled() != null && setting.getCustomEmailEnabled() 
            && setting.getCustomEmailUsername() != null && !setting.getCustomEmailUsername().isEmpty()) {
            return setting.getCustomEmailUsername();
        }
        
        return fromEmail;
    }
    
    /**
     * 发送简单文本邮件
     * @param to 收件人
     * @param subject 主题
     * @param content 内容
     * @param userId 用户ID（可选，用于使用自定义邮箱）
     */
    public boolean sendSimpleMail(String to, String subject, String content, Long userId) {
        JavaMailSender sender = getMailSender(userId);
        String from = getFromEmail(userId);
        
        if (sender == null) {
            log.warn("邮件服务未配置，跳过发送邮件到：{}", to);
            return false;
        }
        
        if (from == null || from.isEmpty()) {
            log.warn("发件人邮箱未配置，无法发送邮件");
            return false;
        }
        
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(content);
            
            sender.send(message);
            log.info("邮件发送成功，收件人：{}，主题：{}，发件人：{}", to, subject, from);
            return true;
        } catch (Exception e) {
            log.error("邮件发送失败，收件人：{}，发件人：{}", to, from, e);
            return false;
        }
    }
    
    /**
     * 发送简单文本邮件（使用系统默认邮箱）
     */
    public boolean sendSimpleMail(String to, String subject, String content) {
        return sendSimpleMail(to, subject, content, null);
    }
    
    /**
     * 发送养护提醒邮件
     */
    public boolean sendCareRemindMail(String to, String plantNickname, String careType, String nextExecTime) {
        String subject = "【植物养护提醒】" + plantNickname + "需要" + careType;
        String content = String.format(
            "亲爱的用户，\n\n" +
            "您的植物「%s」需要进行「%s」操作。\n" +
            "建议执行时间：%s\n\n" +
            "请记得按时养护您的植物，让它们健康成长！\n\n" +
            "植物养护管理系统\n" +
            "（这是一封自动提醒邮件，请勿回复）",
            plantNickname, careType, nextExecTime
        );
        
        return sendSimpleMail(to, subject, content);
    }
    
    /**
     * 发送每日养护提醒汇总邮件
     */
    public boolean sendDailyRemindSummary(String to, String username, int todayCount, int tomorrowCount, String remindDetails, Long userId) {
        String subject = "【每日养护提醒】您有" + (todayCount + tomorrowCount) + "个养护任务";
        String content = String.format(
            "亲爱的%s，\n\n" +
            "以下是您今日和明日的养护提醒：\n\n" +
            "今日需要完成：%d个任务\n" +
            "明日需要完成：%d个任务\n\n" +
            "%s\n\n" +
            "请合理安排时间，及时完成养护任务。\n\n" +
            "植物养护管理系统\n" +
            "（这是一封自动提醒邮件，请勿回复）",
            username, todayCount, tomorrowCount, remindDetails
        );
        
        return sendSimpleMail(to, subject, content, userId);
    }
}

