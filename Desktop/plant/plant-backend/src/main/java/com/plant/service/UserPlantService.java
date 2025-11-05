package com.plant.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.plant.common.BusinessException;
import com.plant.entity.PlantInfo;
import com.plant.entity.UserPlant;
import com.plant.mapper.PlantInfoMapper;
import com.plant.mapper.UserPlantMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class UserPlantService {
    
    @Autowired
    private UserPlantMapper userPlantMapper;
    
    @Autowired
    private PlantInfoMapper plantInfoMapper;
    
    @Autowired
    private CarePlanService carePlanService;
    
    @Autowired
    private PlantInfoService plantInfoService;
    
    @Autowired(required = false)
    private CacheService cacheService;
    
    @Autowired
    private com.plant.utils.CacheHelper cacheHelper;
    
    @Autowired
    private com.plant.utils.ServiceHelper serviceHelper;
    
    public List<UserPlant> getUserPlants(Long userId) {
        // 尝试从缓存获取
        if (cacheService != null) {
            Object cached = cacheService.getUserPlants(userId);
            if (cached != null) {
                log.debug("从缓存获取用户植物列表，userId: {}", userId);
                @SuppressWarnings("unchecked")
                List<UserPlant> cachedList = (List<UserPlant>) cached;
                return cachedList;
            }
        }
        
        LambdaQueryWrapper<UserPlant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserPlant::getUserId, userId);
        wrapper.orderByDesc(UserPlant::getAddTime);
        List<UserPlant> result = userPlantMapper.selectList(wrapper);
        
        // 缓存结果
        if (cacheService != null) {
            cacheService.setUserPlants(userId, result);
        }
        
        return result;
    }
    
    /**
     * 用户添加植物
     * 从植物信息库中选择植物添加到自己的植物列表
     */
    @Transactional(rollbackFor = Exception.class)
    public UserPlant addUserPlant(Long userId, Long plantInfoId, String nickname, String placement) {
        // 验证植物信息是否存在且已审核通过
        PlantInfo plantInfo = plantInfoMapper.selectById(plantInfoId);
        if (plantInfo == null) {
            throw new BusinessException("植物信息不存在");
        }
        if (plantInfo.getStatus() == null || plantInfo.getStatus() != 1) {
            throw new BusinessException("该植物信息尚未审核通过，无法添加");
        }
        
        // 创建用户植物
        UserPlant userPlant = createUserPlant(userId, plantInfoId, nickname, plantInfo.getName(), placement);
        userPlantMapper.insert(userPlant);
        
        // 自动生成养护计划
        carePlanService.generateInitialPlan(userPlant.getId(), plantInfoId);
        
        // 清除用户植物缓存
        clearUserPlantCache(userId);
        
        log.info("用户{}添加植物：{}（{}），植物信息ID：{}", userId, userPlant.getNickname(), plantInfo.getName(), plantInfoId);
        return userPlant;
    }
    
    /**
     * 用户添加自定义植物（同时提交植物信息到数据库待审核）
     */
    @Transactional(rollbackFor = Exception.class)
    public UserPlant addCustomPlant(Long userId, PlantInfo plantInfo, String nickname, String placement) {
        // 提交植物信息到数据库（待审核）
        plantInfoService.submitPlantInfo(plantInfo, userId);
        
        // 使用提交后的植物信息ID创建用户植物
        UserPlant userPlant = createUserPlant(userId, plantInfo.getId(), nickname, plantInfo.getName(), placement);
        userPlantMapper.insert(userPlant);
        
        // 自动生成初始养护计划
        carePlanService.generateInitialPlan(userPlant.getId(), plantInfo.getId());
        
        // 清除缓存
        clearUserPlantCache(userId);
        
        log.info("用户{}添加自定义植物：{}，植物信息ID：{}，待审核", userId, nickname, plantInfo.getId());
        return userPlant;
    }
    
    /**
     * 创建用户植物对象
     */
    private UserPlant createUserPlant(Long userId, Long plantInfoId, String nickname, String defaultNickname, String placement) {
        UserPlant userPlant = new UserPlant();
        userPlant.setUserId(userId);
        userPlant.setPlantInfoId(plantInfoId);
        userPlant.setNickname(nickname != null ? nickname : defaultNickname);
        userPlant.setPlacement(placement);
        userPlant.setStatus(0); // 默认存活
        LocalDateTime now = LocalDateTime.now();
        userPlant.setAddTime(now);
        userPlant.setUpdateTime(now);
        return userPlant;
    }
    
    /**
     * 清除用户植物相关缓存
     */
    private void clearUserPlantCache(Long userId) {
        cacheHelper.clearUserPlants(userId);
        cacheHelper.clearAllStatisticsCache();
    }
    
    /**
     * 更新用户植物信息
     * 用户只能更新自己添加的植物（昵称、摆放位置、状态）
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateUserPlant(Long userId, Long id, String nickname, String placement, Integer status) {
        // 验证权限并获取用户植物
        UserPlant userPlant = serviceHelper.validateAndGetUserPlant(id, userId);
        
        // 更新字段（只更新非空字段）
        boolean hasUpdate = false;
        if (nickname != null && !nickname.equals(userPlant.getNickname())) {
            userPlant.setNickname(nickname);
            hasUpdate = true;
        }
        if (placement != null && !placement.equals(userPlant.getPlacement())) {
            userPlant.setPlacement(placement);
            hasUpdate = true;
        }
        if (status != null && !status.equals(userPlant.getStatus())) {
            userPlant.setStatus(status);
            hasUpdate = true;
        }
        
        // 如果有更新，则保存
        if (hasUpdate) {
            userPlant.setUpdateTime(LocalDateTime.now());
            userPlantMapper.updateById(userPlant);
            clearUserPlantCache(userId);
            log.info("用户{}更新植物信息，植物ID：{}", userId, id);
        } else {
            log.debug("用户{}更新植物信息，但无字段变更，植物ID：{}", userId, id);
        }
    }
    
    /**
     * 删除用户植物
     * 用户只能删除自己添加的植物
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteUserPlant(Long userId, Long id) {
        // 验证权限并获取用户植物
        UserPlant userPlant = serviceHelper.validateAndGetUserPlant(id, userId);
        
        // 删除植物（级联删除相关的养护计划、记录、相册等）
        userPlantMapper.deleteById(id);
        clearUserPlantCache(userId);
        
        log.info("用户{}删除植物，植物ID：{}，植物昵称：{}", userId, id, userPlant.getNickname());
    }
    
    /**
     * 根据ID获取用户植物（不验证权限，用于内部调用）
     */
    public UserPlant getUserPlantById(Long id) {
        UserPlant userPlant = userPlantMapper.selectById(id);
        if (userPlant == null) {
            throw new BusinessException("植物不存在");
        }
        return userPlant;
    }
    
    /**
     * 根据ID和用户ID获取用户植物（验证权限）
     */
    public UserPlant getUserPlantById(Long id, Long userId) {
        return serviceHelper.validateAndGetUserPlant(id, userId, "无权查看此植物");
    }
}

