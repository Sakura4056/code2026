package com.plant.job;

import com.plant.entity.CarePlan;
import com.plant.entity.User;
import com.plant.entity.UserPlant;
import com.plant.entity.UserSetting;
import com.plant.mapper.CarePlanMapper;
import com.plant.mapper.UserMapper;
import com.plant.service.MailService;
import com.plant.service.UserSettingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 邮箱提醒定时任务
 * 每分钟检查一次，如果当前时间匹配用户设置的提醒时间，则发送邮件
 */
@Slf4j
@Component
public class EmailRemindJob {
    
    @Autowired
    private UserSettingService userSettingService;
    
    @Autowired
    private CarePlanMapper carePlanMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private MailService mailService;
    
    @Autowired
    private com.plant.utils.ServiceHelper serviceHelper;
    
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    
    /**
     * 每分钟执行一次，检查是否需要发送邮件提醒
     */
    @Scheduled(cron = "0 * * * * ?") // 每分钟的第0秒执行
    public void checkAndSendEmailReminds() {
        try {
            LocalDateTime now = LocalDateTime.now();
            String currentTime = now.format(TIME_FORMATTER);
            
            // 获取所有启用了邮箱提醒的用户设置
            List<UserSetting> settings = userSettingService.getEnabledEmailRemindSettings();
            
            for (UserSetting setting : settings) {
                // 检查当前时间是否匹配用户设置的提醒时间
                if (currentTime.equals(setting.getEmailRemindTime())) {
                    log.info("检测到用户设置提醒时间，userId: {}, remindTime: {}", 
                            setting.getUserId(), setting.getEmailRemindTime());
                    sendDailyRemindEmail(setting.getUserId());
                }
            }
        } catch (Exception e) {
            log.error("邮箱提醒检查任务执行失败", e);
        }
    }
    
    /**
     * 发送每日养护提醒邮件
     */
    private void sendDailyRemindEmail(Long userId) {
        try {
            // 获取用户信息
            User user = userMapper.selectById(userId);
            if (user == null || user.getEmail() == null || user.getEmail().isEmpty()) {
                log.warn("用户不存在或未设置邮箱，userId: {}", userId);
                return;
            }
            
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime today = now.toLocalDate().atStartOfDay();
            LocalDateTime tomorrow = today.plusDays(1);
            LocalDateTime dayAfterTomorrow = today.plusDays(2);
            
            // 查询今日和明日的养护计划
            List<CarePlan> todayPlans = carePlanMapper.selectRemindPlans(today, tomorrow.minusSeconds(1));
            List<CarePlan> tomorrowPlans = carePlanMapper.selectRemindPlans(tomorrow, dayAfterTomorrow.minusSeconds(1));
            
            // 获取用户所有植物ID（优化查询）
            List<Long> userPlantIds = serviceHelper.getUserPlantIds(userId);
            if (userPlantIds.isEmpty()) {
                log.debug("用户无植物，userId: {}", userId);
                return;
            }
            
            // 过滤出该用户的计划（使用批量查询优化）
            List<CarePlan> userTodayPlans = todayPlans.stream()
                    .filter(plan -> userPlantIds.contains(plan.getUserPlantId()))
                    .toList();
            
            List<CarePlan> userTomorrowPlans = tomorrowPlans.stream()
                    .filter(plan -> userPlantIds.contains(plan.getUserPlantId()))
                    .toList();
            
            if (userTodayPlans.isEmpty() && userTomorrowPlans.isEmpty()) {
                log.debug("用户无待提醒的养护计划，userId: {}", userId);
                return;
            }
            
            // 批量获取用户植物Map（优化N+1查询）
            java.util.Map<Long, UserPlant> userPlantMap = serviceHelper.getUserPlantMap(userPlantIds);
            
            // 构建提醒详情
            StringBuilder details = new StringBuilder();
            
            if (!userTodayPlans.isEmpty()) {
                details.append("【今日提醒】\n");
                for (CarePlan plan : userTodayPlans) {
                    UserPlant userPlant = userPlantMap.get(plan.getUserPlantId());
                    if (userPlant != null) {
                        String execTime = plan.getNextExecTime().format(DateTimeFormatter.ofPattern("HH:mm"));
                        details.append(String.format("- %s：%s（建议时间：%s）\n", 
                                userPlant.getNickname(), plan.getPlanType(), execTime));
                    }
                }
                details.append("\n");
            }
            
            if (!userTomorrowPlans.isEmpty()) {
                details.append("【明日提醒】\n");
                for (CarePlan plan : userTomorrowPlans) {
                    UserPlant userPlant = userPlantMap.get(plan.getUserPlantId());
                    if (userPlant != null) {
                        String execTime = plan.getNextExecTime().format(DateTimeFormatter.ofPattern("HH:mm"));
                        details.append(String.format("- %s：%s（建议时间：%s）\n", 
                                userPlant.getNickname(), plan.getPlanType(), execTime));
                    }
                }
            }
            
            // 发送邮件（使用用户自定义邮箱配置）
            boolean success = mailService.sendDailyRemindSummary(
                    user.getEmail(),
                    user.getNickname() != null ? user.getNickname() : user.getUsername(),
                    userTodayPlans.size(),
                    userTomorrowPlans.size(),
                    details.toString(),
                    userId
            );
            
            if (success) {
                log.info("每日养护提醒邮件发送成功，userId: {}, 今日任务: {}, 明日任务: {}", 
                        userId, userTodayPlans.size(), userTomorrowPlans.size());
            } else {
                log.warn("每日养护提醒邮件发送失败，userId: {}", userId);
            }
            
        } catch (Exception e) {
            log.error("发送每日养护提醒邮件失败，userId: {}", userId, e);
        }
    }
}

