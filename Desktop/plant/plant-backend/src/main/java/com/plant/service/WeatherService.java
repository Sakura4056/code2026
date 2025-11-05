package com.plant.service;

import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.plant.common.BusinessException;
import com.plant.entity.LocationWeather;
import com.plant.mapper.LocationWeatherMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
public class WeatherService {
    
    @Value("${weather.api.key}")
    private String weatherApiKey;
    
    @Value("${weather.api.baseUrl}")
    private String baseUrl;
    
    /**
     * 获取baseUrl（供其他服务使用）
     */
    public String getBaseUrl() {
        return baseUrl;
    }
    
    @Autowired
    private LocationWeatherMapper locationWeatherMapper;
    
    @Autowired(required = false)
    private com.plant.service.CacheService cacheService;
    
    /**
     * 创建和风天气API请求（使用Header认证）
     */
    private HttpRequest createWeatherRequest(String url) {
        return HttpRequest.get(url)
                .header("X-QW-Api-Key", weatherApiKey)
                .header("Accept-Encoding", "gzip")
                .timeout(5000);
    }
    
    /**
     * 根据经纬度获取天气数据
     * 注意：城市信息现在由高德地图逆地理编码API提供，这里只负责获取天气数据
     */
    public WeatherDTO getWeatherByLocation(Double longitude, Double latitude) {
        try {
            // 直接使用经纬度作为locationId获取天气（和风天气API支持经纬度格式）
            String locationId = String.format("%.2f,%.2f", longitude, latitude);
            return getWeatherByLocationId(locationId, "未知");
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("获取天气数据异常，经度：{}，纬度：{}", longitude, latitude, e);
            throw new BusinessException("获取天气数据失败：" + e.getMessage());
        }
    }
    
    /**
     * 通过locationId获取天气（内部方法）
     */
    private WeatherDTO getWeatherByLocationId(String locationId, String cityName) {
        try {
            // 获取实时天气（使用v7 API）
            String weatherUrl = String.format(
                "%s/weather/now?location=%s",
                baseUrl, locationId
            );
            
            log.debug("天气查询API URL: {}", weatherUrl);
            String result = createWeatherRequest(weatherUrl).execute().body();
            
            // 检查响应是否为空或无效
            if (result == null || result.trim().isEmpty()) {
                throw new BusinessException("获取天气数据失败：API返回空响应");
            }
            
            // 检查响应是否是HTML（404错误页面）
            if (result.trim().startsWith("<")) {
                throw new BusinessException("获取天气数据失败：API返回404错误（请检查API密钥和URL配置）");
            }
            
            JSONObject json = JSON.parseObject(result);
            
            if (!"200".equals(json.getString("code"))) {
                String msg = json.getString("msg") != null ? json.getString("msg") : "未知错误";
                log.error("获取天气API返回错误，locationId：{}，错误：{}", locationId, msg);
                throw new BusinessException("获取天气数据失败：" + msg);
            }
            
            WeatherDTO dto = new WeatherDTO();
            JSONObject now = json.getJSONObject("now");
            
            if (now != null) {
                dto.setText(now.getString("text") != null ? now.getString("text") : "未知");
                dto.setTemp(now.getString("temp") != null ? now.getString("temp") : "0");
                dto.setHumidity(now.getString("humidity") != null ? now.getString("humidity") : "0");
                dto.setPrecip(now.getString("precip") != null ? now.getString("precip") : "0");
                dto.setWindDir(now.getString("windDir") != null ? now.getString("windDir") : "");
                dto.setWindScale(now.getString("windScale") != null ? now.getString("windScale") : "0");
            } else {
                // 设置默认值
                dto.setText("未知");
                dto.setTemp("0");
                dto.setHumidity("0");
                dto.setPrecip("0");
                dto.setWindDir("");
                dto.setWindScale("0");
            }
            
            dto.setCity(cityName);
            return dto;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("通过locationId获取天气数据异常，locationId：{}，城市：{}", locationId, cityName, e);
            throw new BusinessException("获取天气数据失败：" + e.getMessage());
        }
    }
    
    public void saveOrUpdateWeather(Long userId, WeatherDTO weatherDTO, Double longitude, Double latitude) {
        LocationWeather entity = locationWeatherMapper.selectByUserId(userId);
        
        if (entity == null) {
            entity = new LocationWeather();
            entity.setUserId(userId);
        }
        
        entity.setLongitude(BigDecimal.valueOf(longitude));
        entity.setLatitude(BigDecimal.valueOf(latitude));
        entity.setCity(weatherDTO.getCity());
        entity.setWeather(weatherDTO.getText());
        
        try {
            entity.setTemperature(new BigDecimal(weatherDTO.getTemp()));
        } catch (Exception e) {
            entity.setTemperature(BigDecimal.ZERO);
        }
        
        try {
            entity.setHumidity(Integer.parseInt(weatherDTO.getHumidity()));
        } catch (Exception e) {
            entity.setHumidity(0);
        }
        
        try {
            entity.setPrecipitation(new BigDecimal(weatherDTO.getPrecip()));
        } catch (Exception e) {
            entity.setPrecipitation(BigDecimal.ZERO);
        }
        
        entity.setWindPower(weatherDTO.getWindDir() + weatherDTO.getWindScale() + "级");
        entity.setUpdateTime(LocalDateTime.now());
        
        if (entity.getId() == null) {
            locationWeatherMapper.insert(entity);
        } else {
            locationWeatherMapper.updateById(entity);
        }
        
        // 清除用户天气缓存
        if (cacheService != null) {
            cacheService.deleteUserWeather(userId);
        }
    }
    
    /**
     * 通过城市名称获取天气
     */
    public WeatherDTO getWeatherByCityName(String cityName) {
        try {
            // 先通过城市名称获取locationId（使用geo/v2 API）
            String baseGeoUrl = baseUrl.replace("/v7", "/geo/v2");
            String cityLookupUrl = String.format(
                "%s/city/lookup?location=%s",
                baseGeoUrl, cityName
            );
            
            log.debug("城市查询API URL: {}", cityLookupUrl);
            String locationResult = createWeatherRequest(cityLookupUrl).execute().body();
            
            // 检查响应是否为空或无效
            if (locationResult == null || locationResult.trim().isEmpty()) {
                throw new BusinessException("未找到该城市：" + cityName + "（API返回空响应）");
            }
            
            // 检查响应是否是HTML（404错误页面）
            if (locationResult.trim().startsWith("<")) {
                log.error("城市查询API返回HTML响应（可能是404错误），城市：{}", cityName);
                throw new BusinessException("未找到该城市：" + cityName + "（请检查API密钥和配置）");
            }
            
            JSONObject locationJson = JSON.parseObject(locationResult);
            String locationId = null;
            String finalCityName = cityName;
            
            // 检查响应是否成功
            if (!"200".equals(locationJson.getString("code"))) {
                String msg = locationJson.getString("msg") != null ? locationJson.getString("msg") : "未知错误";
                log.error("获取城市信息失败，城市：{}，错误：{}", cityName, msg);
                throw new BusinessException("未找到该城市：" + cityName + "，错误：" + msg);
            }
            
            com.alibaba.fastjson2.JSONArray locationArray = locationJson.getJSONArray("location");
            if (locationArray != null && !locationArray.isEmpty()) {
                JSONObject loc = locationArray.getJSONObject(0);
                locationId = loc.getString("id");
                finalCityName = loc.getString("name");
            }
            
            if (locationId == null) {
                throw new BusinessException("未找到该城市：" + cityName);
            }
            
            // 使用统一的天气获取方法
            return getWeatherByLocationId(locationId, finalCityName);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("通过城市名称获取天气数据异常，城市：{}", cityName, e);
            throw new BusinessException("获取天气数据失败：" + e.getMessage());
        }
    }
    
    /**
     * 通过城市名称保存天气信息
     * 优先使用高德地图搜索城市获取经纬度，如果失败则使用和风天气API
     */
    public void saveOrUpdateWeatherByCity(Long userId, String cityName) {
        try {
            WeatherDTO weatherDTO = getWeatherByCityName(cityName);
            
            Double longitude = 116.397128; // 默认北京经度
            Double latitude = 39.916527; // 默认北京纬度
            
            // 尝试从天气DTO中获取经纬度（如果和风天气API返回了）
            // 否则使用和风天气API获取城市经纬度作为备用
            try {
                String baseGeoUrl = baseUrl.replace("/v7", "/geo/v2");
                String cityLookupUrl = String.format(
                    "%s/city/lookup?location=%s",
                    baseGeoUrl, cityName
                );
                
                String locationResult = createWeatherRequest(cityLookupUrl).execute().body();
                if (locationResult != null && !locationResult.trim().isEmpty() && !locationResult.trim().startsWith("<")) {
                    JSONObject locationJson = JSON.parseObject(locationResult);
                    if ("200".equals(locationJson.getString("code"))) {
                        com.alibaba.fastjson2.JSONArray locationArray = locationJson.getJSONArray("location");
                        if (locationArray != null && !locationArray.isEmpty()) {
                            JSONObject loc = locationArray.getJSONObject(0);
                            String lon = loc.getString("lon");
                            String lat = loc.getString("lat");
                            if (lon != null && lat != null) {
                                longitude = Double.parseDouble(lon);
                                latitude = Double.parseDouble(lat);
                            }
                        }
                    }
                }
            } catch (Exception e) {
                log.warn("通过和风天气API获取城市经纬度失败，城市：{}", cityName, e);
            }
            
            saveOrUpdateWeather(userId, weatherDTO, longitude, latitude);
        } catch (Exception e) {
            log.error("保存城市天气信息失败，用户ID：{}，城市：{}", userId, cityName, e);
            throw e;
        }
    }
    
    /**
     * 搜索城市（使用和风天气API）
     */
    public java.util.List<java.util.Map<String, Object>> searchCity(String keyword) {
        try {
            // 使用和风天气v2版本的城市搜索API
            String baseGeoUrl = baseUrl.replace("/v7", "/geo/v2");
            String searchUrl = String.format(
                "%s/city/lookup?location=%s&number=20",
                baseGeoUrl, keyword
            );
            
            log.debug("搜索城市API URL: {}", searchUrl);
            String result = createWeatherRequest(searchUrl).execute().body();
            
            // 检查响应是否为空或无效
            if (result == null || result.trim().isEmpty()) {
                throw new BusinessException("搜索城市失败：API返回空响应");
            }
            
            // 检查响应是否是HTML（404错误页面）
            if (result.trim().startsWith("<")) {
                log.error("搜索城市API返回HTML响应（可能是404错误），关键词：{}", keyword);
                throw new BusinessException("搜索城市失败：API返回404错误（请检查API密钥和URL配置）");
            }
            
            JSONObject json = JSON.parseObject(result);
            
            if (!"200".equals(json.getString("code"))) {
                String msg = json.getString("msg") != null ? json.getString("msg") : "未知错误";
                log.warn("搜索城市API返回错误，关键词：{}，错误：{}", keyword, msg);
                throw new BusinessException("搜索城市失败：" + msg);
            }
            
            java.util.List<java.util.Map<String, Object>> cityList = new java.util.ArrayList<>();
            com.alibaba.fastjson2.JSONArray locationArray = json.getJSONArray("location");
            
            if (locationArray != null && !locationArray.isEmpty()) {
                for (int i = 0; i < locationArray.size(); i++) {
                    JSONObject loc = locationArray.getJSONObject(i);
                    java.util.Map<String, Object> city = new java.util.HashMap<>();
                    city.put("name", loc.getString("name"));
                    city.put("id", loc.getString("id"));
                    city.put("lat", loc.getString("lat"));
                    city.put("lon", loc.getString("lon"));
                    city.put("adm1", loc.getString("adm1")); // 一级行政区
                    city.put("adm2", loc.getString("adm2")); // 二级行政区
                    city.put("country", loc.getString("country"));
                    city.put("type", loc.getString("type"));
                    city.put("rank", loc.getString("rank"));
                    
                    // 构建完整城市名称（国家/省/市）
                    String fullName = buildCityFullName(loc);
                    city.put("fullName", fullName);
                    
                    cityList.add(city);
                }
            }
            
            return cityList;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("搜索城市异常，关键词：{}", keyword, e);
            throw new BusinessException("搜索城市失败：" + e.getMessage());
        }
    }
    
    /**
     * 构建完整的城市名称
     */
    private String buildCityFullName(JSONObject loc) {
        String country = loc.getString("country");
        String adm1 = loc.getString("adm1");
        String name = loc.getString("name");
        
        StringBuilder fullName = new StringBuilder();
        
        // 中国城市：省-市-区/县
        if ("中国".equals(country)) {
            if (adm1 != null && !adm1.isEmpty()) {
                fullName.append(adm1);
            }
            if (name != null && !name.isEmpty()) {
                if (fullName.length() > 0) {
                    fullName.append("-");
                }
                fullName.append(name);
            }
        } else {
            // 其他国家：国家-城市
            if (country != null && !country.isEmpty()) {
                fullName.append(country);
            }
            if (name != null && !name.isEmpty()) {
                if (fullName.length() > 0) {
                    fullName.append("-");
                }
                fullName.append(name);
            }
        }
        
        return fullName.length() > 0 ? fullName.toString() : name;
    }
    
    public LocationWeather getUserWeather(Long userId) {
        // 尝试从缓存获取
        if (cacheService != null) {
            Object cached = cacheService.getUserWeather(userId);
            if (cached != null) {
                log.debug("从缓存获取用户天气，userId: {}", userId);
                return (LocationWeather) cached;
            }
        }
        
        LocationWeather weather = locationWeatherMapper.selectByUserId(userId);
        
        // 缓存结果（如果有数据）
        if (cacheService != null && weather != null) {
            cacheService.setUserWeather(userId, weather);
        }
        
        return weather;
    }
    
    // 内部DTO类
    public static class WeatherDTO {
        private String text;
        private String temp;
        private String humidity;
        private String precip;
        private String windDir;
        private String windScale;
        private String city;
        
        // Getters and Setters
        public String getText() { return text; }
        public void setText(String text) { this.text = text; }
        public String getTemp() { return temp; }
        public void setTemp(String temp) { this.temp = temp; }
        public String getHumidity() { return humidity; }
        public void setHumidity(String humidity) { this.humidity = humidity; }
        public String getPrecip() { return precip; }
        public void setPrecip(String precip) { this.precip = precip; }
        public String getWindDir() { return windDir; }
        public void setWindDir(String windDir) { this.windDir = windDir; }
        public String getWindScale() { return windScale; }
        public void setWindScale(String windScale) { this.windScale = windScale; }
        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }
    }
}

