package com.plant;

import com.plant.config.AliyunOssProperties;
import com.plant.config.JwtProperties;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.plant.mapper")
@EnableScheduling
@EnableConfigurationProperties({JwtProperties.class, AliyunOssProperties.class})
public class PlantManagementApplication {
    public static void main(String[] args) {
        SpringApplication.run(PlantManagementApplication.class, args);
    }
}

