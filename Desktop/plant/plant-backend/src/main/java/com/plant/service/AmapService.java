package com.plant.service;

import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.plant.common.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 高德地图API服务
 * 用于POI搜索、城市搜索等功能
 */
@Slf4j
@Service
public class AmapService {
    
    @Value("${amap.api.key}")
    private String amapApiKey;
    
    private static final String BASE_URL = "https://restapi.amap.com/v3";
    
    /**
     * 关键字搜索POI（可用于城市搜索）
     * 
     * @param keywords 关键字
     * @param city 城市（可选，城市中文、citycode、adcode）
     * @param citylimit 是否仅返回指定城市数据
     * @return POI列表
     */
    public List<Map<String, Object>> searchPOI(String keywords, String city, Boolean citylimit) {
        try {
            StringBuilder url = new StringBuilder(BASE_URL + "/place/text?");
            url.append("key=").append(amapApiKey);
            url.append("&keywords=").append(java.net.URLEncoder.encode(keywords, "UTF-8"));
            
            if (city != null && !city.trim().isEmpty()) {
                url.append("&city=").append(java.net.URLEncoder.encode(city, "UTF-8"));
            }
            
            if (citylimit != null && citylimit) {
                url.append("&citylimit=true");
            }
            
            url.append("&offset=20");
            url.append("&page=1");
            url.append("&extensions=base");
            
            log.debug("高德地图POI搜索API URL: {}", url.toString());
            String result = HttpRequest.get(url.toString()).timeout(5000).execute().body();
            
            // 检查响应是否为空或无效
            if (result == null || result.trim().isEmpty()) {
                throw new BusinessException("搜索失败：API返回空响应");
            }
            
            // 检查响应是否是HTML（404错误页面）
            if (result.trim().startsWith("<")) {
                log.error("高德地图API返回HTML响应（可能是404错误），关键词：{}", keywords);
                throw new BusinessException("搜索失败：API返回404错误（请检查API密钥和URL配置）");
            }
            
            JSONObject json = JSON.parseObject(result);
            
            String status = json.getString("status");
            if (!"1".equals(status)) {
                String info = json.getString("info") != null ? json.getString("info") : "未知错误";
                log.error("高德地图API返回错误，关键词：{}，错误：{}", keywords, info);
                throw new BusinessException("搜索失败：" + info);
            }
            
            List<Map<String, Object>> poiList = new ArrayList<>();
            com.alibaba.fastjson2.JSONArray poisArray = json.getJSONArray("pois");
            
            if (poisArray != null && !poisArray.isEmpty()) {
                for (int i = 0; i < poisArray.size(); i++) {
                    JSONObject poi = poisArray.getJSONObject(i);
                    Map<String, Object> poiInfo = new HashMap<>();
                    
                    poiInfo.put("id", poi.getString("id"));
                    poiInfo.put("name", poi.getString("name"));
                    poiInfo.put("type", poi.getString("type"));
                    poiInfo.put("typecode", poi.getString("typecode"));
                    poiInfo.put("address", poi.getString("address"));
                    poiInfo.put("location", poi.getString("location"));
                    
                    // 解析经纬度
                    String location = poi.getString("location");
                    if (location != null && location.contains(",")) {
                        String[] coords = location.split(",");
                        if (coords.length == 2) {
                            poiInfo.put("lon", coords[0]);
                            poiInfo.put("lat", coords[1]);
                        }
                    }
                    
                    poiInfo.put("adname", poi.getString("adname")); // 区域名称
                    poiInfo.put("cityname", poi.getString("cityname")); // 城市名称
                    poiInfo.put("pname", poi.getString("pname")); // 省份名称
                    
                    // 构建完整名称
                    String fullName = buildFullName(poi);
                    poiInfo.put("fullName", fullName);
                    
                    poiList.add(poiInfo);
                }
            }
            
            return poiList;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("高德地图POI搜索异常，关键词：{}", keywords, e);
            throw new BusinessException("搜索失败：" + e.getMessage());
        }
    }
    
    /**
     * 搜索城市（使用高德地图API）
     * 专门用于城市搜索，优化返回结果
     */
    public List<Map<String, Object>> searchCity(String keyword) {
        try {
            // 使用高德地图关键字搜索
            // 不限定types，让API自动匹配城市、区县等行政区域
            StringBuilder url = new StringBuilder(BASE_URL + "/place/text?");
            url.append("key=").append(amapApiKey);
            url.append("&keywords=").append(java.net.URLEncoder.encode(keyword, "UTF-8"));
            url.append("&offset=20");
            url.append("&page=1");
            url.append("&extensions=base");
            
            log.debug("高德地图城市搜索API URL: {}", url.toString());
            String result = HttpRequest.get(url.toString()).timeout(5000).execute().body();
            
            // 检查响应是否为空或无效
            if (result == null || result.trim().isEmpty()) {
                throw new BusinessException("搜索城市失败：API返回空响应");
            }
            
            // 检查响应是否是HTML（404错误页面）
            if (result.trim().startsWith("<")) {
                log.error("高德地图API返回HTML响应（可能是404错误），关键词：{}", keyword);
                throw new BusinessException("搜索城市失败：API返回404错误（请检查API密钥和URL配置）");
            }
            
            JSONObject json = JSON.parseObject(result);
            
            String status = json.getString("status");
            if (!"1".equals(status)) {
                String info = json.getString("info") != null ? json.getString("info") : "未知错误";
                log.warn("高德地图API返回错误，关键词：{}，错误：{}", keyword, info);
                throw new BusinessException("搜索城市失败：" + info);
            }
            
            List<Map<String, Object>> cityList = new ArrayList<>();
            com.alibaba.fastjson2.JSONArray poisArray = json.getJSONArray("pois");
            
            if (poisArray != null && !poisArray.isEmpty()) {
                for (int i = 0; i < poisArray.size(); i++) {
                    JSONObject poi = poisArray.getJSONObject(i);
                    Map<String, Object> cityInfo = new HashMap<>();
                    
                    cityInfo.put("id", poi.getString("id"));
                    cityInfo.put("name", poi.getString("name"));
                    cityInfo.put("type", poi.getString("type"));
                    cityInfo.put("typecode", poi.getString("typecode"));
                    cityInfo.put("location", poi.getString("location"));
                    
                    // 解析经纬度
                    String location = poi.getString("location");
                    if (location != null && location.contains(",")) {
                        String[] coords = location.split(",");
                        if (coords.length == 2) {
                            cityInfo.put("lon", coords[0]);
                            cityInfo.put("lat", coords[1]);
                        }
                    }
                    
                    cityInfo.put("address", poi.getString("address"));
                    cityInfo.put("adname", poi.getString("adname")); // 区域名称（区县级别）
                    cityInfo.put("cityname", poi.getString("cityname")); // 城市名称
                    cityInfo.put("pname", poi.getString("pname")); // 省份名称
                    
                    // 构建完整城市名称
                    String fullName = buildFullName(poi);
                    cityInfo.put("fullName", fullName);
                    
                    cityList.add(cityInfo);
                }
            }
            
            return cityList;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("高德地图城市搜索异常，关键词：{}", keyword, e);
            throw new BusinessException("搜索城市失败：" + e.getMessage());
        }
    }
    
    /**
     * 逆地理编码：根据经纬度获取地址信息（包括城市）
     * 
     * @param longitude 经度
     * @param latitude 纬度
     * @return 地址信息，包含城市名称、经纬度等
     */
    public Map<String, Object> reverseGeocode(Double longitude, Double latitude) {
        try {
            StringBuilder url = new StringBuilder("https://restapi.amap.com/v3/geocode/regeo?");
            url.append("key=").append(amapApiKey);
            url.append("&location=").append(longitude).append(",").append(latitude);
            url.append("&radius=1000");
            url.append("&extensions=base");
            
            log.debug("高德地图逆地理编码API URL: {}", url.toString());
            String result = HttpRequest.get(url.toString()).timeout(5000).execute().body();
            
            // 检查响应是否为空或无效
            if (result == null || result.trim().isEmpty()) {
                throw new BusinessException("逆地理编码失败：API返回空响应");
            }
            
            // 检查响应是否是HTML（404错误页面）
            if (result.trim().startsWith("<")) {
                log.error("高德地图API返回HTML响应（可能是404错误），经纬度：{},{}", longitude, latitude);
                throw new BusinessException("逆地理编码失败：API返回404错误（请检查API密钥和URL配置）");
            }
            
            JSONObject json = JSON.parseObject(result);
            
            String status = json.getString("status");
            if (!"1".equals(status)) {
                String info = json.getString("info") != null ? json.getString("info") : "未知错误";
                log.error("高德地图逆地理编码API返回错误，经纬度：{},{}，错误：{}", longitude, latitude, info);
                throw new BusinessException("逆地理编码失败：" + info);
            }
            
            JSONObject regeocode = json.getJSONObject("regeocode");
            if (regeocode == null) {
                throw new BusinessException("逆地理编码失败：未找到地址信息");
            }
            
            JSONObject addressComponent = regeocode.getJSONObject("addressComponent");
            if (addressComponent == null) {
                throw new BusinessException("逆地理编码失败：未找到地址组件信息");
            }
            
            Map<String, Object> locationInfo = new HashMap<>();
            
            // 获取地址信息
            locationInfo.put("formatted_address", regeocode.getString("formatted_address")); // 完整地址
            locationInfo.put("city", addressComponent.getString("city")); // 城市名称
            locationInfo.put("district", addressComponent.getString("district")); // 区县名称
            locationInfo.put("province", addressComponent.getString("province")); // 省份名称
            locationInfo.put("adcode", addressComponent.getString("adcode")); // 区域编码
            locationInfo.put("citycode", addressComponent.getString("citycode")); // 城市编码
            
            // 构建完整城市名称
            String cityName = addressComponent.getString("city");
            String district = addressComponent.getString("district");
            String province = addressComponent.getString("province");
            
            // 如果城市为空，尝试使用区县
            if (cityName == null || cityName.isEmpty()) {
                cityName = district;
            }
            
            // 如果城市还是为空，尝试使用省份
            if (cityName == null || cityName.isEmpty()) {
                cityName = province;
            }
            
            locationInfo.put("cityName", cityName);
            
            // 构建完整地址名称
            StringBuilder fullName = new StringBuilder();
            if (province != null && !province.isEmpty()) {
                fullName.append(province);
            }
            if (cityName != null && !cityName.isEmpty() && !cityName.equals(province)) {
                if (fullName.length() > 0) {
                    fullName.append("-");
                }
                fullName.append(cityName);
            }
            if (district != null && !district.isEmpty() && !district.equals(cityName)) {
                if (fullName.length() > 0) {
                    fullName.append("-");
                }
                fullName.append(district);
            }
            
            locationInfo.put("fullName", fullName.length() > 0 ? fullName.toString() : cityName);
            locationInfo.put("longitude", longitude);
            locationInfo.put("latitude", latitude);
            
            return locationInfo;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("高德地图逆地理编码异常，经纬度：{},{}", longitude, latitude, e);
            throw new BusinessException("逆地理编码失败：" + e.getMessage());
        }
    }
    
    /**
     * 构建完整的名称（省-市-区）
     */
    private String buildFullName(JSONObject poi) {
        String pname = poi.getString("pname");
        String cityname = poi.getString("cityname");
        String adname = poi.getString("adname");
        String name = poi.getString("name");
        
        StringBuilder fullName = new StringBuilder();
        
        if (pname != null && !pname.isEmpty()) {
            fullName.append(pname);
        }
        
        if (cityname != null && !cityname.isEmpty() && !cityname.equals(pname)) {
            if (fullName.length() > 0) {
                fullName.append("-");
            }
            fullName.append(cityname);
        }
        
        if (adname != null && !adname.isEmpty() && !adname.equals(cityname)) {
            if (fullName.length() > 0) {
                fullName.append("-");
            }
            fullName.append(adname);
        }
        
        if (name != null && !name.isEmpty() && !name.equals(adname)) {
            if (fullName.length() > 0) {
                fullName.append("-");
            }
            fullName.append(name);
        }
        
        return fullName.length() > 0 ? fullName.toString() : name;
    }
}

