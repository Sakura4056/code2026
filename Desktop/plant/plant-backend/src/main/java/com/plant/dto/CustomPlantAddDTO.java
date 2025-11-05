package com.plant.dto;

import lombok.Data;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 自定义植物添加DTO（同时提交植物信息到数据库）
 */
@Data
public class CustomPlantAddDTO {
    
    @NotNull(message = "植物信息不能为空")
    @Valid
    private PlantInfoSubmitDTO plantInfo;
    
    @Size(max = 100, message = "植物昵称长度不能超过100个字符")
    private String nickname;
    
    @Size(max = 100, message = "摆放位置长度不能超过100个字符")
    private String placement;
}

