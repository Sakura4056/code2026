package com.plant.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 缓存服务
 * 用于缓存常用数据，减少数据库查询
 */
@Slf4j
@Service
public class CacheService {
    
    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;
    
    /**
     * 检查Redis是否可用
     */
    private boolean isRedisAvailable() {
        return redisTemplate != null;
    }
    
    // 缓存key前缀
    private static final String PLANT_INFO_PREFIX = "plant:info:";
    private static final String USER_PLANTS_PREFIX = "plant:user:";
    private static final String WEATHER_PREFIX = "weather:user:";
    private static final String STATISTICS_PREFIX = "statistics:user:";
    
    // 缓存过期时间（秒）
    private static final long PLANT_INFO_EXPIRE = 3600; // 1小时
    private static final long USER_PLANTS_EXPIRE = 1800; // 30分钟
    private static final long WEATHER_EXPIRE = 1800; // 30分钟
    private static final long STATISTICS_EXPIRE = 600; // 10分钟
    
    /**
     * 获取植物信息列表缓存
     */
    @SuppressWarnings("unchecked")
    public Object getPlantInfoList(String key) {
        if (!isRedisAvailable()) {
            return null;
        }
        try {
            return redisTemplate.opsForValue().get(PLANT_INFO_PREFIX + key);
        } catch (Exception e) {
            log.warn("从Redis获取缓存失败，key: {}", key, e);
            return null;
        }
    }
    
    /**
     * 设置植物信息列表缓存
     */
    public void setPlantInfoList(String key, Object value) {
        if (!isRedisAvailable()) {
            return;
        }
        try {
            redisTemplate.opsForValue().set(PLANT_INFO_PREFIX + key, value, PLANT_INFO_EXPIRE, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("设置Redis缓存失败，key: {}", key, e);
        }
    }
    
    /**
     * 删除植物信息列表缓存
     */
    public void deletePlantInfoList(String key) {
        if (!isRedisAvailable()) {
            return;
        }
        try {
            redisTemplate.delete(PLANT_INFO_PREFIX + key);
        } catch (Exception e) {
            log.warn("删除Redis缓存失败，key: {}", key, e);
        }
    }
    
    /**
     * 获取用户植物列表缓存
     */
    @SuppressWarnings("unchecked")
    public Object getUserPlants(Long userId) {
        if (!isRedisAvailable()) {
            return null;
        }
        try {
            return redisTemplate.opsForValue().get(USER_PLANTS_PREFIX + userId);
        } catch (Exception e) {
            log.warn("从Redis获取缓存失败，userId: {}", userId, e);
            return null;
        }
    }
    
    /**
     * 设置用户植物列表缓存
     */
    @SuppressWarnings("unchecked")
    public void setUserPlants(Long userId, Object value) {
        if (!isRedisAvailable()) {
            return;
        }
        try {
            redisTemplate.opsForValue().set(USER_PLANTS_PREFIX + userId, value, USER_PLANTS_EXPIRE, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("设置Redis缓存失败，userId: {}", userId, e);
        }
    }
    
    /**
     * 删除用户植物列表缓存
     */
    public void deleteUserPlants(Long userId) {
        if (!isRedisAvailable()) {
            return;
        }
        try {
            redisTemplate.delete(USER_PLANTS_PREFIX + userId);
        } catch (Exception e) {
            log.warn("删除Redis缓存失败，userId: {}", userId, e);
        }
    }
    
    /**
     * 获取用户天气缓存
     */
    @SuppressWarnings("unchecked")
    public Object getUserWeather(Long userId) {
        if (!isRedisAvailable()) {
            return null;
        }
        try {
            return redisTemplate.opsForValue().get(WEATHER_PREFIX + userId);
        } catch (Exception e) {
            log.warn("从Redis获取缓存失败，userId: {}", userId, e);
            return null;
        }
    }
    
    /**
     * 设置用户天气缓存
     */
    @SuppressWarnings("unchecked")
    public void setUserWeather(Long userId, Object value) {
        if (!isRedisAvailable()) {
            return;
        }
        try {
            redisTemplate.opsForValue().set(WEATHER_PREFIX + userId, value, WEATHER_EXPIRE, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("设置Redis缓存失败，userId: {}", userId, e);
        }
    }
    
    /**
     * 删除用户天气缓存
     */
    public void deleteUserWeather(Long userId) {
        if (!isRedisAvailable()) {
            return;
        }
        try {
            redisTemplate.delete(WEATHER_PREFIX + userId);
        } catch (Exception e) {
            log.warn("删除Redis缓存失败，userId: {}", userId, e);
        }
    }
    
    /**
     * 获取用户统计缓存
     */
    @SuppressWarnings("unchecked")
    public Object getUserStatistics(Long userId) {
        if (!isRedisAvailable()) {
            return null;
        }
        try {
            return redisTemplate.opsForValue().get(STATISTICS_PREFIX + userId);
        } catch (Exception e) {
            log.warn("从Redis获取缓存失败，userId: {}", userId, e);
            return null;
        }
    }
    
    /**
     * 设置用户统计缓存
     */
    @SuppressWarnings("unchecked")
    public void setUserStatistics(Long userId, Object value) {
        if (!isRedisAvailable()) {
            return;
        }
        try {
            redisTemplate.opsForValue().set(STATISTICS_PREFIX + userId, value, STATISTICS_EXPIRE, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("设置Redis缓存失败，userId: {}", userId, e);
        }
    }
    
    /**
     * 删除用户统计缓存
     */
    public void deleteUserStatistics(Long userId) {
        if (!isRedisAvailable()) {
            return;
        }
        try {
            redisTemplate.delete(STATISTICS_PREFIX + userId);
        } catch (Exception e) {
            log.warn("删除Redis缓存失败，userId: {}", userId, e);
        }
    }
    
    /**
     * 删除指定前缀的所有缓存
     */
    public void deleteByPrefix(String prefix) {
        if (!isRedisAvailable()) {
            return;
        }
        try {
            Set<String> keys = redisTemplate.keys(prefix + "*");
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
            }
        } catch (Exception e) {
            log.warn("删除缓存失败，前缀：{}", prefix, e);
        }
    }
}

