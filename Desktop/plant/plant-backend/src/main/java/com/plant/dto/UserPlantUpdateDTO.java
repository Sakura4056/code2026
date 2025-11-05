package com.plant.dto;

import lombok.Data;
import javax.validation.constraints.Size;

/**
 * 用户植物更新DTO
 * 用户只能编辑自己添加到本地的植物信息
 */
@Data
public class UserPlantUpdateDTO {
    
    @Size(max = 100, message = "植物昵称长度不能超过100个字符")
    private String nickname;
    
    @Size(max = 100, message = "摆放位置长度不能超过100个字符")
    private String placement;
    
    /**
     * 状态（0-存活/1-枯萎/2-移栽）
     */
    private Integer status;
}

