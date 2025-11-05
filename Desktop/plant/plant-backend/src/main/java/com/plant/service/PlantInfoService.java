package com.plant.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.plant.common.BusinessException;
import com.plant.entity.PlantInfo;
import com.plant.mapper.PlantInfoMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Slf4j
@Service
public class PlantInfoService {
    
    @Autowired
    private PlantInfoMapper plantInfoMapper;
    
    @Autowired(required = false)
    private CacheService cacheService;
    
    @Autowired
    private com.plant.utils.CacheHelper cacheHelper;
    
    public Page<PlantInfo> getPlantInfoList(Integer page, Integer pageSize, String keyword) {
        // 构建缓存key
        String cacheKey = String.format("%d:%d:%s", page, pageSize, keyword != null ? keyword : "");
        
        // 尝试从缓存获取（仅首页数据且无关键词时使用缓存）
        if (cacheService != null && page == 1 && !StringUtils.hasText(keyword) && pageSize <= 10) {
            Object cached = cacheService.getPlantInfoList(cacheKey);
            if (cached != null) {
                log.debug("从缓存获取植物信息列表，key: {}", cacheKey);
                @SuppressWarnings("unchecked")
                Page<PlantInfo> cachedPage = (Page<PlantInfo>) cached;
                return cachedPage;
            }
        }
        
        Page<PlantInfo> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<PlantInfo> wrapper = new LambdaQueryWrapper<>();
        
        // 只显示已审核通过的植物信息
        wrapper.eq(PlantInfo::getStatus, 1);
        
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(PlantInfo::getName, keyword)
                    .or().like(PlantInfo::getFamily, keyword)
                    .or().like(PlantInfo::getIntro, keyword));
        }
        
        wrapper.orderByDesc(PlantInfo::getCreateTime);
        Page<PlantInfo> result = plantInfoMapper.selectPage(pageParam, wrapper);
        
        // 缓存结果（仅首页数据且无关键词时）
        if (cacheService != null && page == 1 && !StringUtils.hasText(keyword) && pageSize <= 10) {
            cacheService.setPlantInfoList(cacheKey, result);
        }
        
        return result;
    }
    
    /**
     * 获取待审核的植物信息列表（管理员）
     */
    public Page<PlantInfo> getPendingAuditList(Integer page, Integer pageSize) {
        Page<PlantInfo> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<PlantInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PlantInfo::getStatus, 0); // 待审核
        wrapper.orderByDesc(PlantInfo::getCreateTime);
        return plantInfoMapper.selectPage(pageParam, wrapper);
    }
    
    /**
     * 用户提交植物信息（待审核）
     */
    @Transactional(rollbackFor = Exception.class)
    public void submitPlantInfo(PlantInfo plantInfo, Long userId) {
        validatePlantInfo(plantInfo);
        plantInfo.setStatus(0); // 待审核
        plantInfo.setSubmitUserId(userId);
        setCreateAndUpdateTime(plantInfo);
        plantInfoMapper.insert(plantInfo);
        
        log.info("用户{}提交植物信息：{}，待审核，ID：{}", userId, plantInfo.getName(), plantInfo.getId());
    }
    
    /**
     * 验证植物信息
     */
    private void validatePlantInfo(PlantInfo plantInfo) {
        if (!StringUtils.hasText(plantInfo.getName())) {
            throw new BusinessException("植物名称不能为空");
        }
    }
    
    /**
     * 设置创建和更新时间
     */
    private void setCreateAndUpdateTime(PlantInfo plantInfo) {
        LocalDateTime now = LocalDateTime.now();
        if (plantInfo.getCreateTime() == null) {
            plantInfo.setCreateTime(now);
        }
        plantInfo.setUpdateTime(now);
    }
    
    /**
     * 清除植物信息相关缓存
     */
    private void clearPlantInfoCache() {
        cacheHelper.clearPlantInfoCache();
    }
    
    /**
     * 审核植物信息（管理员）
     */
    @Transactional(rollbackFor = Exception.class)
    public void auditPlantInfo(Long id, Integer status, Long auditUserId, String auditReason) {
        PlantInfo plantInfo = getPlantInfoById(id);
        
        if (plantInfo.getStatus() != 0) {
            throw new BusinessException("该植物信息已审核，无需重复审核");
        }
        
        if (status == null || (status != 1 && status != 2)) {
            throw new BusinessException("审核状态无效，应为1（通过）或2（拒绝）");
        }
        
        plantInfo.setStatus(status); // 1-通过，2-拒绝
        plantInfo.setAuditUserId(auditUserId);
        plantInfo.setAuditTime(LocalDateTime.now());
        plantInfo.setAuditReason(auditReason);
        plantInfo.setUpdateTime(LocalDateTime.now());
        plantInfoMapper.updateById(plantInfo);
        clearPlantInfoCache();
        
        log.info("管理员{}审核植物信息：{}，状态：{}，原因：{}", 
                auditUserId, plantInfo.getName(), status == 1 ? "通过" : "拒绝", auditReason);
    }
    
    public PlantInfo getPlantInfoById(Long id) {
        PlantInfo plantInfo = plantInfoMapper.selectById(id);
        if (plantInfo == null) {
            throw new BusinessException("植物信息不存在");
        }
        return plantInfo;
    }
    
    /**
     * 管理员直接添加植物信息（无需审核）
     */
    @Transactional(rollbackFor = Exception.class)
    public void addPlantInfo(PlantInfo plantInfo) {
        validatePlantInfo(plantInfo);
        // 管理员添加的植物信息直接审核通过
        if (plantInfo.getStatus() == null) {
            plantInfo.setStatus(1); // 已审核通过
        }
        setCreateAndUpdateTime(plantInfo);
        plantInfoMapper.insert(plantInfo);
        clearPlantInfoCache();
        
        log.info("管理员添加植物信息：{}，ID：{}", plantInfo.getName(), plantInfo.getId());
    }
    
    /**
     * 管理员更新植物信息
     * 更新植物信息库中的植物信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void updatePlantInfo(PlantInfo plantInfo) {
        if (plantInfo.getId() == null) {
            throw new BusinessException("植物ID不能为空");
        }
        
        // 验证植物信息是否存在
        PlantInfo existingPlant = getPlantInfoById(plantInfo.getId());
        
        // 验证植物名称（如果提供了）
        if (plantInfo.getName() != null && !plantInfo.getName().trim().isEmpty()) {
            validatePlantInfo(plantInfo);
        }
        
        // 更新字段（保留审核相关字段，防止被覆盖）
        plantInfo.setStatus(existingPlant.getStatus()); // 保留原状态
        plantInfo.setSubmitUserId(existingPlant.getSubmitUserId()); // 保留提交人
        plantInfo.setAuditUserId(existingPlant.getAuditUserId()); // 保留审核人
        plantInfo.setAuditTime(existingPlant.getAuditTime()); // 保留审核时间
        plantInfo.setAuditReason(existingPlant.getAuditReason()); // 保留审核原因
        plantInfo.setCreateTime(existingPlant.getCreateTime()); // 保留创建时间
        plantInfo.setUpdateTime(LocalDateTime.now());
        
        plantInfoMapper.updateById(plantInfo);
        clearPlantInfoCache();
        
        log.info("管理员更新植物信息：{}，ID：{}", plantInfo.getName(), plantInfo.getId());
    }
    
    /**
     * 管理员删除植物信息
     * 删除植物信息库中的植物信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void deletePlantInfo(Long id) {
        PlantInfo plantInfo = getPlantInfoById(id); // 验证存在性
        String plantName = plantInfo.getName();
        
        plantInfoMapper.deleteById(id);
        clearPlantInfoCache();
        
        log.info("管理员删除植物信息：{}，ID：{}", plantName, id);
    }
}

