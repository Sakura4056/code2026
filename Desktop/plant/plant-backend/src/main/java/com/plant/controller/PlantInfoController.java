package com.plant.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.plant.common.BusinessException;
import com.plant.common.Result;
import com.plant.dto.PlantAuditDTO;
import com.plant.dto.PlantInfoSubmitDTO;
import com.plant.dto.PlantInfoUpdateDTO;
import com.plant.entity.PlantInfo;
import com.plant.service.PlantInfoService;
import com.plant.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/plant/info")
public class PlantInfoController {
    
    @Autowired
    private PlantInfoService plantInfoService;
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/list")
    public Result<Page<PlantInfo>> getPlantInfoList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        Page<PlantInfo> result = plantInfoService.getPlantInfoList(page, pageSize, keyword);
        return Result.success(result);
    }
    
    @GetMapping("/detail/{id}")
    public Result<PlantInfo> getPlantInfoById(@PathVariable Long id) {
        PlantInfo plantInfo = plantInfoService.getPlantInfoById(id);
        return Result.success(plantInfo);
    }
    
    /**
     * 用户提交植物信息（待审核）
     */
    @PostMapping("/submit")
    public Result<?> submitPlantInfo(@Valid @RequestBody PlantInfoSubmitDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        
        // 将DTO转换为PlantInfo实体
        PlantInfo plantInfo = convertToPlantInfo(dto);
        plantInfoService.submitPlantInfo(plantInfo, userId);
        return Result.success("提交成功，等待管理员审核");
    }
    
    /**
     * 将DTO转换为PlantInfo实体
     */
    private PlantInfo convertToPlantInfo(PlantInfoSubmitDTO dto) {
        PlantInfo plantInfo = new PlantInfo();
        plantInfo.setName(dto.getName());
        plantInfo.setFamily(dto.getFamily());
        plantInfo.setLightDemand(dto.getLightDemand());
        plantInfo.setWaterDemand(dto.getWaterDemand());
        plantInfo.setTempRange(dto.getTempRange());
        plantInfo.setSoilReq(dto.getSoilReq());
        plantInfo.setDisease(dto.getDisease());
        plantInfo.setCareCycle(dto.getCareCycle());
        plantInfo.setIntro(dto.getIntro());
        return plantInfo;
    }
    
    /**
     * 管理员直接添加植物信息（无需审核）
     */
    @PostMapping("/add")
    public Result<?> addPlantInfo(@RequestBody PlantInfo plantInfo, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (!userService.isAdmin(userId)) {
            throw new BusinessException("无权限，仅管理员可添加植物信息");
        }
        plantInfoService.addPlantInfo(plantInfo);
        return Result.success("添加成功");
    }
    
    /**
     * 管理员更新植物信息库的植物信息
     */
    @PutMapping("/update")
    public Result<?> updatePlantInfo(@Valid @RequestBody PlantInfoUpdateDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (!userService.isAdmin(userId)) {
            throw new BusinessException("无权限，仅管理员可更新植物信息");
        }
        
        // 将DTO转换为PlantInfo实体
        PlantInfo plantInfo = convertUpdateDTOToPlantInfo(dto);
        plantInfoService.updatePlantInfo(plantInfo);
        return Result.success("更新成功");
    }
    
    /**
     * 将PlantInfoUpdateDTO转换为PlantInfo实体
     */
    private PlantInfo convertUpdateDTOToPlantInfo(PlantInfoUpdateDTO dto) {
        PlantInfo plantInfo = new PlantInfo();
        plantInfo.setId(dto.getId());
        plantInfo.setName(dto.getName());
        plantInfo.setFamily(dto.getFamily());
        plantInfo.setLightDemand(dto.getLightDemand());
        plantInfo.setWaterDemand(dto.getWaterDemand());
        plantInfo.setTempRange(dto.getTempRange());
        plantInfo.setSoilReq(dto.getSoilReq());
        plantInfo.setDisease(dto.getDisease());
        plantInfo.setCareCycle(dto.getCareCycle());
        plantInfo.setIntro(dto.getIntro());
        return plantInfo;
    }
    
    /**
     * 管理员删除植物信息
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> deletePlantInfo(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (!userService.isAdmin(userId)) {
            throw new BusinessException("无权限，仅管理员可删除植物信息");
        }
        plantInfoService.deletePlantInfo(id);
        return Result.success("删除成功");
    }
    
    /**
     * 获取待审核的植物信息列表（管理员）
     */
    @GetMapping("/pending")
    public Result<Page<PlantInfo>> getPendingAuditList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (!userService.isAdmin(userId)) {
            throw new BusinessException("无权限，仅管理员可查看待审核列表");
        }
        Page<PlantInfo> result = plantInfoService.getPendingAuditList(page, pageSize);
        return Result.success(result);
    }
    
    /**
     * 审核植物信息（管理员）
     */
    @PostMapping("/audit/{id}")
    public Result<?> auditPlantInfo(
            @PathVariable Long id,
            @Valid @RequestBody PlantAuditDTO dto,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (!userService.isAdmin(userId)) {
            throw new BusinessException("无权限，仅管理员可审核植物信息");
        }
        
        plantInfoService.auditPlantInfo(id, dto.getStatus(), userId, dto.getAuditReason());
        return Result.success(dto.getStatus() == 1 ? "审核通过" : "审核拒绝");
    }
}

