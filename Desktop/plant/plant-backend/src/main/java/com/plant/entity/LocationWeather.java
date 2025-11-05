package com.plant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_location_weather")
public class LocationWeather {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private String city;
    private String weather;
    private BigDecimal temperature;
    private Integer humidity;
    private BigDecimal precipitation;
    private String windPower;
    private LocalDateTime updateTime;
}

