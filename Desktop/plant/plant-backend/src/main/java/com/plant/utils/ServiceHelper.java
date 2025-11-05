package com.plant.utils;

import com.plant.common.BusinessException;
import com.plant.entity.UserPlant;
import com.plant.mapper.UserPlantMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 服务层辅助工具类
 * 提供公共的权限验证、数据查询等方法
 */
@Slf4j
@Component
public class ServiceHelper {
    
    @Autowired
    private UserPlantMapper userPlantMapper;
    
    /**
     * 验证并获取用户植物（权限验证）
     * @param userPlantId 用户植物ID
     * @param userId 用户ID
     * @param errorMessage 错误提示信息
     * @return 用户植物实体
     * @throws BusinessException 如果植物不存在或无权操作
     */
    public UserPlant validateAndGetUserPlant(Long userPlantId, Long userId, String errorMessage) {
        UserPlant userPlant = userPlantMapper.selectById(userPlantId);
        if (userPlant == null) {
            throw new BusinessException("植物不存在");
        }
        if (!userPlant.getUserId().equals(userId)) {
            throw new BusinessException(errorMessage != null ? errorMessage : "无权操作此植物");
        }
        return userPlant;
    }
    
    /**
     * 验证并获取用户植物（权限验证）- 默认错误信息
     */
    public UserPlant validateAndGetUserPlant(Long userPlantId, Long userId) {
        return validateAndGetUserPlant(userPlantId, userId, "无权操作此植物");
    }
    
    /**
     * 批量获取用户植物ID列表（用于批量查询）
     * @param userId 用户ID
     * @return 用户植物ID列表
     */
    public List<Long> getUserPlantIds(Long userId) {
        return userPlantMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UserPlant>()
                .eq(UserPlant::getUserId, userId)
                .select(UserPlant::getId)
        ).stream()
        .map(UserPlant::getId)
        .collect(Collectors.toList());
    }
    
    /**
     * 批量获取用户植物Map（ID -> UserPlant）
     * @param userPlantIds 用户植物ID列表
     * @return Map<用户植物ID, 用户植物实体>
     */
    public Map<Long, UserPlant> getUserPlantMap(List<Long> userPlantIds) {
        if (userPlantIds == null || userPlantIds.isEmpty()) {
            return java.util.Collections.emptyMap();
        }
        return userPlantMapper.selectBatchIds(userPlantIds)
            .stream()
            .collect(Collectors.toMap(UserPlant::getId, Function.identity()));
    }
    
    /**
     * 验证用户植物是否属于该用户
     * @param userPlantId 用户植物ID
     * @param userId 用户ID
     * @param errorMessage 错误提示信息
     * @throws BusinessException 如果无权操作
     */
    public void validateUserPlantOwnership(Long userPlantId, Long userId, String errorMessage) {
        UserPlant userPlant = userPlantMapper.selectById(userPlantId);
        if (userPlant == null || !userPlant.getUserId().equals(userId)) {
            throw new BusinessException(errorMessage != null ? errorMessage : "无权操作此植物");
        }
    }
    
    /**
     * 验证用户植物是否属于该用户 - 默认错误信息
     */
    public void validateUserPlantOwnership(Long userPlantId, Long userId) {
        validateUserPlantOwnership(userPlantId, userId, "无权操作此植物");
    }
}

