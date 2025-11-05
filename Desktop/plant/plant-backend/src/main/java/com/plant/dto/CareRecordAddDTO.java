package com.plant.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CareRecordAddDTO {
    
    @NotNull(message = "用户植物ID不能为空")
    private Long userPlantId;
    
    @NotBlank(message = "养护类型不能为空")
    @Size(max = 50, message = "养护类型长度不能超过50个字符")
    private String careType;
    
    private LocalDateTime careTime;
    
    private BigDecimal waterVolume;
    
    @Size(max = 100, message = "施肥信息长度不能超过100个字符")
    private String fertilizer;
    
    private String growthStatus;
    
    private Long photoId;
    
    @Size(max = 255, message = "备注长度不能超过255个字符")
    private String remarks;
}

