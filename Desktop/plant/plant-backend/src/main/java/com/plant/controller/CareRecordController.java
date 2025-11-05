package com.plant.controller;

import com.plant.common.Result;
import com.plant.dto.CareRecordAddDTO;
import com.plant.entity.CareRecord;
import com.plant.service.CareRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/care/record")
@Validated
public class CareRecordController {
    
    @Autowired
    private CareRecordService careRecordService;
    
    @PostMapping("/add")
    public Result<CareRecord> addCareRecord(@Valid @RequestBody CareRecordAddDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        CareRecord record = careRecordService.addCareRecord(
            userId, 
            dto.getUserPlantId(), 
            dto.getCareType(), 
            dto.getCareTime(),
            dto.getWaterVolume(), 
            dto.getFertilizer(), 
            dto.getGrowthStatus(), 
            dto.getPhotoId(), 
            dto.getRemarks()
        );
        return Result.success("添加成功", record);
    }
    
    @GetMapping("/list")
    public Result<List<CareRecord>> getCareRecords(
            @RequestParam(required = false) Long userPlantId,
            @RequestParam(required = false) String careType,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<CareRecord> records = careRecordService.getCareRecords(userId, userPlantId, careType);
        return Result.success(records);
    }
    
    @DeleteMapping("/delete/{id}")
    public Result<?> deleteCareRecord(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        careRecordService.deleteCareRecord(userId, id);
        return Result.success("删除成功");
    }
}

