package com.plant.job;

import com.plant.entity.CarePlan;
import com.plant.entity.LocationWeather;
import com.plant.mapper.CarePlanMapper;
import com.plant.mapper.LocationWeatherMapper;
import com.plant.service.WeatherService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
public class WeatherPlanAdjustJob {
    
    @Autowired
    private LocationWeatherMapper locationWeatherMapper;
    
    @Autowired
    private CarePlanMapper carePlanMapper;
    
    @Autowired
    private WeatherService weatherService;
    
    // 每天凌晨1点执行
    @Scheduled(cron = "0 0 1 * * ?")
    public void adjustCarePlanByWeather() {
        log.info("开始执行天气联动养护计划调整任务");
        
        try {
            // 1. 查询所有用户的定位天气数据
            List<LocationWeather> weatherList = locationWeatherMapper.selectAll();
            
            for (LocationWeather weather : weatherList) {
                try {
                    // 2. 重新获取最新天气
                    WeatherService.WeatherDTO newWeather = weatherService.getWeatherByLocation(
                        weather.getLongitude().doubleValue(),
                        weather.getLatitude().doubleValue()
                    );
                    weatherService.saveOrUpdateWeather(weather.getUserId(), newWeather,
                        weather.getLongitude().doubleValue(), weather.getLatitude().doubleValue());
                    
                    // 3. 根据天气调整养护计划（以浇水计划为例）
                    List<CarePlan> waterPlans = carePlanMapper.selectByUserIdAndType(weather.getUserId(), "浇水");
                    
                    for (CarePlan plan : waterPlans) {
                        try {
                            boolean updated = false;
                            LocalDateTime now = LocalDateTime.now();
                            String originalReason = plan.getAdjustReason();
                            
                            // 解析天气数据
                            double temp = 0;
                            double precip = 0;
                            try {
                                if (newWeather.getTemp() != null && !newWeather.getTemp().isEmpty()) {
                                    temp = Double.parseDouble(newWeather.getTemp());
                                }
                                if (newWeather.getPrecip() != null && !newWeather.getPrecip().isEmpty()) {
                                    precip = Double.parseDouble(newWeather.getPrecip());
                                }
                            } catch (Exception e) {
                                log.warn("解析天气数据失败，计划ID：{}", plan.getId(), e);
                            }
                            
                            String weatherText = newWeather.getText();
                            
                            // 天气调整逻辑
                            // 1. 雨天：正在下雨或降水量>5mm，延后浇水计划2天
                            if (weatherText != null && (weatherText.contains("雨") || weatherText.contains("雷")) || precip > 5) {
                                LocalDateTime nextTime = plan.getNextExecTime();
                                // 如果计划时间还没到，延后；如果已过期，从今天开始延后
                                if (nextTime.isAfter(now)) {
                                    plan.setNextExecTime(nextTime.plusDays(2));
                                } else {
                                    plan.setNextExecTime(now.plusDays(2));
                                }
                                plan.setAdjustReason("今日有雨，浇水计划延后2天");
                                updated = true;
                            }
                            // 2. 高温（>35℃）：缩短浇水周期1天，提前执行
                            else if (temp > 35) {
                                int originalCycle = plan.getCycle();
                                int newCycle = Math.max(1, originalCycle - 1);
                                plan.setCycle(newCycle);
                                // 如果计划时间还没到，提前1天；如果已过期，立即执行
                                LocalDateTime nextTime = plan.getNextExecTime();
                                if (nextTime.isAfter(now.plusDays(1))) {
                                    plan.setNextExecTime(nextTime.minusDays(1));
                                } else {
                                    plan.setNextExecTime(now.plusDays(1));
                                }
                                plan.setAdjustReason(String.format("今日高温(%.1f℃)，浇水周期从%d天缩短为%d天", temp, originalCycle, newCycle));
                                updated = true;
                            }
                            // 3. 低温（<5℃）：延后浇水，避免冻伤
                            else if (temp < 5 && temp > 0) {
                                LocalDateTime nextTime = plan.getNextExecTime();
                                if (nextTime.isBefore(now.plusDays(3))) {
                                    plan.setNextExecTime(now.plusDays(3));
                                    plan.setAdjustReason(String.format("今日低温(%.1f℃)，浇水计划延后至3天后", temp));
                                    updated = true;
                                }
                            }
                            // 4. 如果之前有调整，但现在天气正常，可以恢复原计划
                            else if (originalReason != null && !originalReason.isEmpty()) {
                                // 可以选择清除调整原因，但保持当前计划时间
                                // plan.setAdjustReason(null);
                                // updated = true;
                            }
                            
                            if (updated) {
                                plan.setUpdateTime(now);
                                carePlanMapper.updateById(plan);
                                log.debug("调整养护计划ID：{}，原因：{}", plan.getId(), plan.getAdjustReason());
                            }
                        } catch (Exception e) {
                            log.error("调整计划失败，计划ID：{}", plan.getId(), e);
                        }
                    }
                } catch (Exception e) {
                    log.error("处理用户{}的天气计划调整失败", weather.getUserId(), e);
                }
            }
            
            log.info("天气联动养护计划调整任务执行完成");
        } catch (Exception e) {
            log.error("天气联动养护计划调整任务执行失败", e);
        }
    }
}

