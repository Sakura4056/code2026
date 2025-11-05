package com.plant.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.plant.entity.CareRecord;
import com.plant.entity.UserPlant;
import com.plant.mapper.CareRecordMapper;
import com.plant.mapper.UserPlantMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计服务
 */
@Slf4j
@Service
public class StatisticsService {
    
    @Autowired
    private CareRecordMapper careRecordMapper;
    
    @Autowired
    private UserPlantMapper userPlantMapper;
    
    @Autowired(required = false)
    private CacheService cacheService;
    
    @Autowired
    private com.plant.utils.ServiceHelper serviceHelper;
    
    /**
     * 获取用户植物统计信息（支持时间范围筛选）
     */
    public Map<String, Object> getUserPlantStatistics(Long userId, String startDate, String endDate) {
        // 尝试从缓存获取
        if (cacheService != null) {
            Object cached = cacheService.getUserStatistics(userId);
            if (cached != null) {
                log.debug("从缓存获取用户统计信息，userId: {}", userId);
                @SuppressWarnings("unchecked")
                Map<String, Object> cachedStats = (Map<String, Object>) cached;
                return cachedStats;
            }
        }
        Map<String, Object> stats = new HashMap<>();
        
        // 查询用户所有植物
        LambdaQueryWrapper<UserPlant> plantWrapper = new LambdaQueryWrapper<>();
        plantWrapper.eq(UserPlant::getUserId, userId);
        List<UserPlant> plants = userPlantMapper.selectList(plantWrapper);
        
        // 统计植物数量
        stats.put("totalPlants", plants.size());
        stats.put("alivePlants", plants.stream().filter(p -> p.getStatus() == 0).count());
        stats.put("witheredPlants", plants.stream().filter(p -> p.getStatus() == 1).count());
        stats.put("transplantedPlants", plants.stream().filter(p -> p.getStatus() == 2).count());
        
        // 获取所有植物ID（使用ServiceHelper优化）
        List<Long> plantIds = serviceHelper.getUserPlantIds(userId);
        
        if (!plantIds.isEmpty()) {
            // 统计养护记录
            LambdaQueryWrapper<CareRecord> recordWrapper = new LambdaQueryWrapper<>();
            recordWrapper.in(CareRecord::getUserPlantId, plantIds);
            
            // 时间范围筛选
            LocalDateTime startTime = null;
            LocalDateTime endTime = null;
            if (startDate != null && !startDate.isEmpty()) {
                try {
                    startTime = LocalDateTime.parse(startDate + "T00:00:00", DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                    recordWrapper.ge(CareRecord::getCareTime, startTime);
                } catch (Exception e) {
                    log.warn("解析开始日期失败: {}", startDate, e);
                }
            }
            if (endDate != null && !endDate.isEmpty()) {
                try {
                    endTime = LocalDateTime.parse(endDate + "T23:59:59", DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                    recordWrapper.le(CareRecord::getCareTime, endTime);
                } catch (Exception e) {
                    log.warn("解析结束日期失败: {}", endDate, e);
                }
            }
            
            List<CareRecord> records = careRecordMapper.selectList(recordWrapper);
            
            stats.put("totalRecords", records.size());
            
            // 统计最近30天的记录（如果未指定时间范围）
            LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
            long recentRecords = records.stream()
                    .filter(r -> r.getCareTime() != null && r.getCareTime().isAfter(thirtyDaysAgo))
                    .count();
            stats.put("recentRecords", recentRecords);
            
            // 统计各类型养护次数
            Map<String, Long> careTypeCount = new HashMap<>();
            records.forEach(r -> {
                String type = r.getCareType();
                careTypeCount.put(type, careTypeCount.getOrDefault(type, 0L) + 1);
            });
            stats.put("careTypeStats", careTypeCount);
            
            // 统计总浇水量
            BigDecimal totalWater = records.stream()
                    .filter(r -> r.getWaterVolume() != null)
                    .map(CareRecord::getWaterVolume)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            stats.put("totalWaterVolume", totalWater);
        } else {
            stats.put("totalRecords", 0);
            stats.put("recentRecords", 0);
            stats.put("careTypeStats", new HashMap<>());
            stats.put("totalWaterVolume", BigDecimal.ZERO);
        }
        
        // 缓存结果
        if (cacheService != null) {
            cacheService.setUserStatistics(userId, stats);
        }
        
        return stats;
    }
    
    /**
     * 获取单个植物的统计信息
     */
    public Map<String, Object> getPlantStatistics(Long userPlantId, Long userId) {
        // 验证权限
        serviceHelper.validateUserPlantOwnership(userPlantId, userId, "无权查看此植物统计");
        
        Map<String, Object> stats = new HashMap<>();
        
        // 查询该植物的所有记录
        LambdaQueryWrapper<CareRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CareRecord::getUserPlantId, userPlantId);
        wrapper.orderByDesc(CareRecord::getCareTime);
        List<CareRecord> records = careRecordMapper.selectList(wrapper);
        
        stats.put("totalRecords", records.size());
        
        // 最近一次养护时间
        if (!records.isEmpty()) {
            stats.put("lastCareTime", records.get(0).getCareTime());
        }
        
        // 统计各类型养护次数
        Map<String, Long> careTypeCount = new HashMap<>();
        records.forEach(r -> {
            String type = r.getCareType();
            careTypeCount.put(type, careTypeCount.getOrDefault(type, 0L) + 1);
        });
        stats.put("careTypeStats", careTypeCount);
        
        // 总浇水量
        BigDecimal totalWater = records.stream()
                .filter(r -> r.getWaterVolume() != null)
                .map(CareRecord::getWaterVolume)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalWaterVolume", totalWater);
        
        return stats;
    }
}

