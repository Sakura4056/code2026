package com.plant.controller;

import com.plant.common.Result;
import com.plant.entity.CarePlan;
import com.plant.service.CarePlanService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/care/plan")
public class CarePlanController {
    
    @Autowired
    private CarePlanService carePlanService;
    
    @GetMapping("/list/{userPlantId}")
    public Result<List<CarePlan>> getCarePlans(@PathVariable Long userPlantId) {
        List<CarePlan> plans = carePlanService.getCarePlansByUserPlant(userPlantId);
        return Result.success(plans);
    }
    
    @PutMapping("/update/{id}")
    public Result<?> updateCarePlan(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Integer cycle = params.get("cycle") != null ? Integer.valueOf(params.get("cycle").toString()) : null;
        Integer isRemind = params.get("isRemind") != null ? Integer.valueOf(params.get("isRemind").toString()) : null;
        String remindWay = (String) params.get("remindWay");
        
        carePlanService.updateCarePlan(id, cycle, isRemind, remindWay);
        return Result.success("更新成功");
    }
    
    @DeleteMapping("/delete/{id}")
    public Result<?> deleteCarePlan(@PathVariable Long id) {
        carePlanService.deleteCarePlan(id);
        return Result.success("删除成功");
    }
    
    @PostMapping("/complete/{id}")
    public Result<?> completeCarePlan(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        carePlanService.completeCarePlan(id, userId);
        return Result.success("完成成功，已自动创建养护记录");
    }
    
    @GetMapping("/reminds")
    public Result<List<Map<String, Object>>> getUserRemindPlans(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Map<String, Object>> reminds = carePlanService.getUserRemindPlans(userId);
        return Result.success(reminds);
    }
}

