package com.plant.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.plant.common.BusinessException;
import com.plant.entity.CarePlan;
import com.plant.entity.PlantInfo;
import com.plant.mapper.CarePlanMapper;
import com.plant.mapper.PlantInfoMapper;
import com.plant.mapper.UserPlantMapper;
import com.plant.entity.UserPlant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class CarePlanService {
    
    @Autowired
    private CarePlanMapper carePlanMapper;
    
    @Autowired
    private PlantInfoMapper plantInfoMapper;
    
    @Autowired
    private UserPlantMapper userPlantMapper;
    
    @Autowired
    private CareRecordService careRecordService;
    
    @Autowired
    private com.plant.utils.ServiceHelper serviceHelper;
    
    @Autowired
    private com.plant.utils.CacheHelper cacheHelper;
    
    @Transactional(rollbackFor = Exception.class)
    public void generateInitialPlan(Long userPlantId, Long plantInfoId) {
        PlantInfo plant = plantInfoMapper.selectById(plantInfoId);
        if (plant == null) {
            throw new BusinessException("植物信息不存在");
        }
        
        LocalDateTime now = LocalDateTime.now();
        
        // 检查是否已存在计划，避免重复生成
        LambdaQueryWrapper<CarePlan> existWrapper = new LambdaQueryWrapper<>();
        existWrapper.eq(CarePlan::getUserPlantId, userPlantId);
        long existCount = carePlanMapper.selectCount(existWrapper);
        if (existCount > 0) {
            log.warn("用户植物{}已有养护计划，跳过自动生成", userPlantId);
            return;
        }
        
        // 生成浇水计划
        int waterCycle = parseCycleFromDemand(plant.getWaterDemand());
        CarePlan waterPlan = createPlan(userPlantId, "浇水", waterCycle, now);
        carePlanMapper.insert(waterPlan);
        
        // 生成施肥计划（根据植物类型调整周期）
        int fertilizerCycle = parseFertilizerCycle(plant);
        CarePlan fertilizerPlan = createPlan(userPlantId, "施肥", fertilizerCycle, now);
        carePlanMapper.insert(fertilizerPlan);
        
        log.info("为用户植物{}生成初始养护计划：浇水{}天/次，施肥{}天/次", 
                userPlantId, waterCycle, fertilizerCycle);
    }
    
    /**
     * 创建养护计划对象
     */
    private CarePlan createPlan(Long userPlantId, String planType, int cycle, LocalDateTime baseTime) {
        CarePlan plan = new CarePlan();
        plan.setUserPlantId(userPlantId);
        plan.setPlanType(planType);
        plan.setCycle(cycle);
        plan.setNextExecTime(baseTime.plusDays(cycle));
        plan.setIsRemind(1);
        plan.setRemindWay("邮件");
        plan.setCreateTime(baseTime);
        plan.setUpdateTime(baseTime);
        return plan;
    }
    
    /**
     * 解析施肥周期（可以根据植物类型调整）
     */
    private int parseFertilizerCycle(PlantInfo plant) {
        // 根据植物类型调整施肥周期
        String name = plant.getName();
        if (name != null) {
            // 多肉植物施肥周期较长
            if (name.contains("多肉")) {
                return 30; // 30天
            }
            // 观叶植物需要定期施肥
            if (name.contains("绿萝") || name.contains("吊兰")) {
                return 15; // 15天
            }
        }
        return 15; // 默认15天
    }
    
    /**
     * 从水分需求字符串解析浇水周期
     */
    private int parseCycleFromDemand(String demand) {
        if (!StringUtils.hasText(demand)) {
            return 5; // 默认5天
        }
        String lowerDemand = demand.toLowerCase();
        
        // 解析各种周期表达
        if (lowerDemand.contains("每周2次") || lowerDemand.contains("每星期2次")) {
            return 4; // 7/2 ≈ 4天
        }
        if (lowerDemand.contains("每周1次") || lowerDemand.contains("每星期1次") || lowerDemand.contains("每周一次")) {
            return 7; // 7天
        }
        if (lowerDemand.contains("每3天") || lowerDemand.contains("每三天")) {
            return 3;
        }
        if (lowerDemand.contains("每2天") || lowerDemand.contains("每两天")) {
            return 2;
        }
        if (lowerDemand.contains("每天") || lowerDemand.contains("每日")) {
            return 1;
        }
        if (lowerDemand.contains("每4天") || lowerDemand.contains("每四天")) {
            return 4;
        }
        if (lowerDemand.contains("每5天") || lowerDemand.contains("每五天")) {
            return 5;
        }
        // 默认5天
        return 5;
    }
    
    public List<CarePlan> getCarePlansByUserPlant(Long userPlantId) {
        LambdaQueryWrapper<CarePlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CarePlan::getUserPlantId, userPlantId);
        wrapper.orderByAsc(CarePlan::getNextExecTime);
        return carePlanMapper.selectList(wrapper);
    }
    
    /**
     * 更新养护计划
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateCarePlan(Long id, Integer cycle, Integer isRemind, String remindWay) {
        CarePlan plan = carePlanMapper.selectById(id);
        if (plan == null) {
            throw new BusinessException("养护计划不存在");
        }
        
        boolean hasUpdate = false;
        if (cycle != null && !cycle.equals(plan.getCycle())) {
            plan.setCycle(cycle);
            plan.setNextExecTime(LocalDateTime.now().plusDays(cycle));
            hasUpdate = true;
        }
        if (isRemind != null && !isRemind.equals(plan.getIsRemind())) {
            plan.setIsRemind(isRemind);
            hasUpdate = true;
        }
        if (remindWay != null && !remindWay.equals(plan.getRemindWay())) {
            plan.setRemindWay(remindWay);
            hasUpdate = true;
        }
        
        if (hasUpdate) {
            plan.setUpdateTime(LocalDateTime.now());
            carePlanMapper.updateById(plan);
            
            // 清除相关缓存（养护计划变化可能影响统计）
            UserPlant userPlant = userPlantMapper.selectById(plan.getUserPlantId());
            if (userPlant != null) {
                cacheHelper.clearUserStatistics(userPlant.getUserId());
            }
            
            log.info("更新养护计划，ID：{}，周期：{}，提醒：{}", id, cycle, isRemind);
        }
    }
    
    /**
     * 删除养护计划
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteCarePlan(Long id) {
        CarePlan plan = carePlanMapper.selectById(id);
        if (plan == null) {
            throw new BusinessException("养护计划不存在");
        }
        
        Long userPlantId = plan.getUserPlantId();
        carePlanMapper.deleteById(id);
        
        // 清除相关缓存
        UserPlant userPlant = userPlantMapper.selectById(userPlantId);
        if (userPlant != null) {
            cacheHelper.clearUserStatistics(userPlant.getUserId());
        }
        
        log.info("删除养护计划，ID：{}，用户植物ID：{}", id, userPlantId);
    }
    
    /**
     * 完成养护计划
     * @param id 计划ID
     * @param userId 用户ID（用于验证权限）
     * @param autoCreateRecord 是否自动创建养护记录
     */
    @Transactional(rollbackFor = Exception.class)
    public void completeCarePlan(Long id, Long userId, boolean autoCreateRecord) {
        CarePlan plan = carePlanMapper.selectById(id);
        if (plan == null) {
            throw new BusinessException("养护计划不存在");
        }
        
        // 验证权限：确保该计划属于该用户
        serviceHelper.validateUserPlantOwnership(plan.getUserPlantId(), userId, "无权操作此计划");
        
        LocalDateTime now = LocalDateTime.now();
        
        // 如果启用自动创建记录，则创建一条养护记录
        if (autoCreateRecord) {
            try {
                careRecordService.addCareRecord(
                    userId,
                    plan.getUserPlantId(),
                    plan.getPlanType(),
                    now,
                    null, // 浇水用量（根据计划类型设置）
                    null, // 施肥信息
                    "根据养护计划自动记录",
                    null, // 照片ID
                    "完成养护计划：" + plan.getPlanType()
                );
            } catch (Exception e) {
                log.warn("自动创建养护记录失败，计划ID：{}", id, e);
                // 不抛出异常，继续执行计划更新
            }
        }
        
        // 完成计划后，更新下次执行时间
        plan.setNextExecTime(now.plusDays(plan.getCycle()));
        plan.setUpdateTime(now);
        // 清除调整原因
        plan.setAdjustReason(null);
        carePlanMapper.updateById(plan);
        
        // 清除相关缓存（完成计划可能影响统计）
        cacheHelper.clearUserStatistics(userId);
    }
    
    /**
     * 完成养护计划（简化方法，自动创建记录）
     */
    public void completeCarePlan(Long id, Long userId) {
        completeCarePlan(id, userId, true);
    }
    
    /**
     * 获取用户的养护提醒列表
     */
    public List<Map<String, Object>> getUserRemindPlans(Long userId) {
        return carePlanMapper.selectUserRemindPlans(userId);
    }
}

