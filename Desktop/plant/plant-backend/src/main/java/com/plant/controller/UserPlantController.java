package com.plant.controller;

import com.plant.common.Result;
import com.plant.dto.CustomPlantAddDTO;
import com.plant.dto.PlantInfoSubmitDTO;
import com.plant.dto.UserPlantAddDTO;
import com.plant.dto.UserPlantUpdateDTO;
import com.plant.entity.PlantInfo;
import com.plant.entity.UserPlant;
import com.plant.service.UserPlantService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/plant/user")
@Validated
public class UserPlantController {
    
    @Autowired
    private UserPlantService userPlantService;
    
    @GetMapping("/list")
    public Result<List<UserPlant>> getUserPlants(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<UserPlant> plants = userPlantService.getUserPlants(userId);
        return Result.success(plants);
    }
    
    @PostMapping("/add")
    public Result<UserPlant> addUserPlant(@Valid @RequestBody UserPlantAddDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        UserPlant userPlant = userPlantService.addUserPlant(
            userId, 
            dto.getPlantInfoId(), 
            dto.getNickname(), 
            dto.getPlacement()
        );
        return Result.success("添加成功", userPlant);
    }
    
    /**
     * 用户添加自定义植物（同时提交植物信息到数据库待审核）
     */
    @PostMapping("/add-custom")
    public Result<UserPlant> addCustomPlant(@Valid @RequestBody CustomPlantAddDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        
        // 将DTO转换为PlantInfo实体
        PlantInfo plantInfo = convertToPlantInfo(dto.getPlantInfo());
        
        UserPlant userPlant = userPlantService.addCustomPlant(userId, plantInfo, dto.getNickname(), dto.getPlacement());
        return Result.success("添加成功，植物信息已提交审核", userPlant);
    }
    
    /**
     * 将PlantInfoSubmitDTO转换为PlantInfo实体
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
     * 用户编辑本地植物信息
     * 用户可以编辑自己添加的植物（昵称、摆放位置、状态）
     */
    @PutMapping("/update/{id}")
    public Result<?> updateUserPlant(@PathVariable Long id, 
                                     @Valid @RequestBody UserPlantUpdateDTO dto,
                                     HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        userPlantService.updateUserPlant(userId, id, dto.getNickname(), dto.getPlacement(), dto.getStatus());
        return Result.success("更新成功");
    }
    
    @DeleteMapping("/delete/{id}")
    public Result<?> deleteUserPlant(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        userPlantService.deleteUserPlant(userId, id);
        return Result.success("删除成功");
    }
    
    /**
     * 获取用户植物详情（验证权限）
     */
    @GetMapping("/detail/{id}")
    public Result<UserPlant> getUserPlantById(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        UserPlant userPlant = userPlantService.getUserPlantById(id, userId);
        return Result.success(userPlant);
    }
}

