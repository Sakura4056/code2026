package com.plant.utils;

import com.plant.service.CacheService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 缓存辅助工具类
 * 提供统一的缓存清理方法
 */
@Slf4j
@Component
public class CacheHelper {
    
    @Autowired(required = false)
    private CacheService cacheService;
    
    /**
     * 清除用户统计缓存
     */
    public void clearUserStatistics(Long userId) {
        if (cacheService != null) {
            cacheService.deleteUserStatistics(userId);
        }
    }
    
    /**
     * 清除用户植物缓存
     */
    public void clearUserPlants(Long userId) {
        if (cacheService != null) {
            cacheService.deleteUserPlants(userId);
        }
    }
    
    /**
     * 清除用户植物和统计缓存
     */
    public void clearUserPlantAndStatistics(Long userId) {
        if (cacheService != null) {
            cacheService.deleteUserPlants(userId);
            cacheService.deleteUserStatistics(userId);
        }
    }
    
    /**
     * 清除植物信息缓存
     */
    public void clearPlantInfoCache() {
        if (cacheService != null) {
            cacheService.deleteByPrefix("plant:info:");
        }
    }
    
    /**
     * 清除所有统计缓存
     */
    public void clearAllStatisticsCache() {
        if (cacheService != null) {
            cacheService.deleteByPrefix("statistics:");
        }
    }
}

