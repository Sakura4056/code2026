package com.plant.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 植物信息更新DTO（管理员专用）
 * 管理员可以编辑植物信息库的植物信息
 */
@Data
public class PlantInfoUpdateDTO {
    
    @NotNull(message = "植物ID不能为空")
    private Long id;
    
    @NotBlank(message = "植物名称不能为空")
    @Size(max = 100, message = "植物名称长度不能超过100个字符")
    private String name;
    
    @Size(max = 100, message = "科属长度不能超过100个字符")
    private String family;
    
    @Size(max = 50, message = "光照需求长度不能超过50个字符")
    private String lightDemand;
    
    @Size(max = 50, message = "水分需求长度不能超过50个字符")
    private String waterDemand;
    
    @Size(max = 50, message = "适宜温度长度不能超过50个字符")
    private String tempRange;
    
    @Size(max = 100, message = "土壤要求长度不能超过100个字符")
    private String soilReq;
    
    @Size(max = 255, message = "常见病虫害长度不能超过255个字符")
    private String disease;
    
    @Size(max = 50, message = "基础养护周期长度不能超过50个字符")
    private String careCycle;
    
    private String intro; // 植物简介（TEXT类型，不限制长度）
}

