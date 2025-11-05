package com.plant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.plant.entity.LocationWeather;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface LocationWeatherMapper extends BaseMapper<LocationWeather> {
    
    @Select("SELECT * FROM t_location_weather WHERE user_id = #{userId}")
    LocationWeather selectByUserId(Long userId);
    
    @Select("SELECT * FROM t_location_weather")
    List<LocationWeather> selectAll();
}

