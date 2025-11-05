package com.plant.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.plant.common.BusinessException;
import com.plant.entity.CareRecord;
import com.plant.mapper.CareRecordMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class CareRecordService {
    
    @Autowired
    private CareRecordMapper careRecordMapper;
    
    @Autowired
    private com.plant.utils.ServiceHelper serviceHelper;
    
    @Autowired
    private com.plant.utils.CacheHelper cacheHelper;
    
    @Transactional(rollbackFor = Exception.class)
    public CareRecord addCareRecord(Long userId, Long userPlantId, String careType, 
                                     LocalDateTime careTime, BigDecimal waterVolume,
                                     String fertilizer, String growthStatus, Long photoId, String remarks) {
        // 验证用户植物是否存在且属于该用户
        serviceHelper.validateUserPlantOwnership(userPlantId, userId);
        
        CareRecord record = new CareRecord();
        record.setUserPlantId(userPlantId);
        record.setCareType(careType);
        record.setCareTime(careTime != null ? careTime : LocalDateTime.now());
        record.setWaterVolume(waterVolume);
        record.setFertilizer(fertilizer);
        record.setGrowthStatus(growthStatus);
        record.setPhotoId(photoId);
        record.setRemarks(remarks);
        record.setCreateTime(LocalDateTime.now());
        
        careRecordMapper.insert(record);
        
        // 清除相关缓存
        cacheHelper.clearUserStatistics(userId);
        
        // 如果养护类型是"浇水"，自动更新对应的养护计划
        if ("浇水".equals(careType)) {
            try {
                updateCarePlanAfterRecord(userPlantId, careType);
            } catch (Exception e) {
                log.warn("更新养护计划失败，用户植物ID：{}，养护类型：{}", userPlantId, careType, e);
                // 不抛出异常，记录已创建成功
            }
        }
        
        return record;
    }
    
    /**
     * 添加养护记录后，更新对应的养护计划
     */
    private void updateCarePlanAfterRecord(Long userPlantId, String careType) {
        // 这里可以调用CarePlanService来更新计划
        // 为了避免循环依赖，暂时不实现，可以在Controller层处理
    }
    
    public List<CareRecord> getCareRecords(Long userId, Long userPlantId, String careType) {
        LambdaQueryWrapper<CareRecord> wrapper = new LambdaQueryWrapper<>();
        
        if (userPlantId != null) {
            // 验证用户植物是否属于该用户
            serviceHelper.validateUserPlantOwnership(userPlantId, userId, "无权查看此植物的养护记录");
            wrapper.eq(CareRecord::getUserPlantId, userPlantId);
        } else {
            // 如果没有指定userPlantId，查询该用户所有植物的记录
            List<Long> plantIds = serviceHelper.getUserPlantIds(userId);
            if (plantIds.isEmpty()) {
                return List.of();
            }
            wrapper.in(CareRecord::getUserPlantId, plantIds);
        }
        
        if (careType != null) {
            wrapper.eq(CareRecord::getCareType, careType);
        }
        
        wrapper.orderByDesc(CareRecord::getCareTime);
        return careRecordMapper.selectList(wrapper);
    }
    
    public void deleteCareRecord(Long userId, Long id) {
        CareRecord record = careRecordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException("养护记录不存在");
        }
        
        // 验证权限
        serviceHelper.validateUserPlantOwnership(record.getUserPlantId(), userId, "无权删除此记录");
        
        careRecordMapper.deleteById(id);
        
        // 清除相关缓存
        cacheHelper.clearUserStatistics(userId);
    }
}
