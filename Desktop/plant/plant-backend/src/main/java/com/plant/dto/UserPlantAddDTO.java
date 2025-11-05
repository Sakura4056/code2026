package com.plant.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
public class UserPlantAddDTO {
    
    @NotNull(message = "植物信息ID不能为空")
    private Long plantInfoId;
    
    @Size(max = 100, message = "植物昵称长度不能超过100个字符")
    private String nickname;
    
    @Size(max = 100, message = "摆放位置长度不能超过100个字符")
    private String placement;
}

