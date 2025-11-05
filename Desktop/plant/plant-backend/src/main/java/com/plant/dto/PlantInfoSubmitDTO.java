package com.plant.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 植物信息提交DTO
 */
@Data
public class PlantInfoSubmitDTO {
    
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
    
    @Size(max = 50, message = "养护周期长度不能超过50个字符")
    private String careCycle;
    
    private String intro;
}

