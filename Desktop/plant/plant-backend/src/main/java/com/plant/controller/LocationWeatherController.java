package com.plant.controller;

import com.plant.common.Result;
import com.plant.entity.LocationWeather;
import com.plant.service.WeatherService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/location/weather")
public class LocationWeatherController {
    
    @Autowired
    private WeatherService weatherService;
    
    @Autowired(required = false)
    private com.plant.service.AmapService amapService;
    
    /**
     * 通过GPS定位上传位置并获取天气
     * 使用高德地图逆地理编码获取城市信息
     */
    @PostMapping("/upload")
    public Result<LocationWeather> uploadLocation(@RequestBody Map<String, Object> params,
                                                  HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Double longitude = Double.valueOf(params.get("longitude").toString());
        Double latitude = Double.valueOf(params.get("latitude").toString());
        
        String cityName = null;
        
        // 优先使用高德地图逆地理编码获取城市信息
        if (amapService != null) {
            try {
                java.util.Map<String, Object> locationInfo = amapService.reverseGeocode(longitude, latitude);
                cityName = (String) locationInfo.get("cityName");
                log.info("通过高德地图获取城市信息，经纬度：{},{}，城市：{}", longitude, latitude, cityName);
            } catch (Exception e) {
                log.warn("高德地图逆地理编码失败，将尝试使用和风天气API获取城市，经纬度：{},{}，错误：{}", longitude, latitude, e.getMessage());
            }
        }
        
        // 获取天气数据（使用和风天气API）
        WeatherService.WeatherDTO weatherDTO = weatherService.getWeatherByLocation(longitude, latitude);
        
        // 如果从高德地图获取到了城市名称，优先使用高德地图的城市名称
        if (cityName != null && !cityName.isEmpty() && !"未知".equals(cityName)) {
            weatherDTO.setCity(cityName);
        }
        
        // 保存天气数据
        weatherService.saveOrUpdateWeather(userId, weatherDTO, longitude, latitude);
        
        LocationWeather weather = weatherService.getUserWeather(userId);
        return Result.success("定位成功", weather);
    }
    
    @GetMapping("/info")
    public Result<LocationWeather> getUserWeather(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        LocationWeather weather = weatherService.getUserWeather(userId);
        if (weather == null) {
            return Result.error("未设置定位信息");
        }
        return Result.success(weather);
    }
    
    /**
     * 通过城市名称设置天气
     */
    @PostMapping("/set-city")
    public Result<LocationWeather> setCityWeather(@RequestBody Map<String, String> params,
                                                  HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String cityName = params.get("cityName");
        
        if (cityName == null || cityName.trim().isEmpty()) {
            return Result.error("城市名称不能为空");
        }
        
        // 通过城市名称获取并保存天气
        weatherService.saveOrUpdateWeatherByCity(userId, cityName.trim());
        
        LocationWeather weather = weatherService.getUserWeather(userId);
        return Result.success("设置成功", weather);
    }
    
    /**
     * 搜索城市（支持模糊搜索）
     * 优先使用高德地图API，如果不可用则使用和风天气API
     */
    @GetMapping("/search-city")
    public Result<?> searchCity(@RequestParam String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return Result.error("搜索关键词不能为空");
        }
        
        String trimmedKeyword = keyword.trim();
        
        // 优先使用高德地图API搜索城市
        if (amapService != null) {
            try {
                java.util.List<java.util.Map<String, Object>> result = amapService.searchCity(trimmedKeyword);
                if (result != null && !result.isEmpty()) {
                    return Result.success(result);
                }
            } catch (Exception e) {
                log.warn("高德地图API搜索失败，尝试使用和风天气API，关键词：{}，错误：{}", trimmedKeyword, e.getMessage());
            }
        }
        
        // 降级：使用和风天气API搜索城市
        try {
            java.util.List<java.util.Map<String, Object>> result = weatherService.searchCity(trimmedKeyword);
            return Result.success(result);
        } catch (Exception e) {
            log.error("和风天气API搜索也失败，关键词：{}，错误：{}", trimmedKeyword, e.getMessage());
            throw e;
        }
    }
}

