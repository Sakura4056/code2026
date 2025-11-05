package com.plant.controller;

import com.plant.common.Result;
import com.plant.service.StatisticsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/statistics")
public class StatisticsController {
    
    @Autowired
    private StatisticsService statisticsService;
    
    /**
     * 获取用户植物统计信息
     */
    @GetMapping("/user-plants")
    public Result<Map<String, Object>> getUserPlantStatistics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> stats = statisticsService.getUserPlantStatistics(userId, startDate, endDate);
        return Result.success(stats);
    }
    
    /**
     * 获取单个植物的统计信息
     */
    @GetMapping("/plant/{userPlantId}")
    public Result<Map<String, Object>> getPlantStatistics(
            @PathVariable Long userPlantId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> stats = statisticsService.getPlantStatistics(userPlantId, userId);
        return Result.success(stats);
    }
}

