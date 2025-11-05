package com.plant.job;

import com.plant.entity.CarePlan;
import com.plant.entity.User;
import com.plant.entity.UserPlant;
import com.plant.mapper.CarePlanMapper;
import com.plant.mapper.UserMapper;
import com.plant.mapper.UserPlantMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.LocalDateTime;
import java.util.List;

/**
 * APP和短信推送任务（已禁用，仅使用邮件通知）
 * 如需启用，请取消注释 @Component 注解
 */
@Slf4j
// @Component  // 已禁用：仅保留邮件通知功能
public class CareRemindJob {
    
    @Autowired
    private CarePlanMapper carePlanMapper;
    
    @Autowired
    private UserPlantMapper userPlantMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    // 每天上午8点推送当日及次日计划
    @Scheduled(cron = "0 0 8 * * ?")
    public void pushCareRemind() {
        log.info("开始执行养护提醒推送任务");
        
        try {
            LocalDateTime today = LocalDateTime.now();
            LocalDateTime tomorrow = today.plusDays(1);
            
            // 查询所有需要推送的计划
            List<CarePlan> remindPlans = carePlanMapper.selectRemindPlans(today, tomorrow);
            
            for (CarePlan plan : remindPlans) {
                try {
                    // 获取用户信息
                    UserPlant userPlant = userPlantMapper.selectById(plan.getUserPlantId());
                    if (userPlant == null) {
                        continue;
                    }
                    
                    User user = userMapper.selectById(userPlant.getUserId());
                    if (user == null) {
                        continue;
                    }
                    
                    // 构建提醒内容
                    String content = String.format(
                        "【植物养护提醒】您的植物「%s」需要进行「%s」操作，记得按时养护哦！",
                        userPlant.getNickname(), plan.getPlanType()
                    );
                    
                    // 注意：APP和短信推送功能已移除，仅保留邮件通知
                    // 邮件提醒由 EmailRemindJob 统一处理
                    log.info("提醒信息（仅邮件通知）：用户{}，内容：{}", user.getUsername(), content);
                    
                } catch (Exception e) {
                    log.error("推送提醒失败，计划ID：{}", plan.getId(), e);
                }
            }
            
            log.info("养护提醒推送任务执行完成，共推送{}条提醒", remindPlans.size());
        } catch (Exception e) {
            log.error("养护提醒推送任务执行失败", e);
        }
    }
}

