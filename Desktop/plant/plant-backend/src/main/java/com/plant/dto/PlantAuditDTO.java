package com.plant.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Min;
import javax.validation.constraints.Max;
import javax.validation.constraints.Size;

/**
 * 植物信息审核DTO
 */
@Data
public class PlantAuditDTO {
    
    @NotNull(message = "审核状态不能为空")
    @Min(value = 1, message = "审核状态必须为1（通过）或2（拒绝）")
    @Max(value = 2, message = "审核状态必须为1（通过）或2（拒绝）")
    private Integer status; // 1-通过，2-拒绝
    
    @Size(max = 255, message = "审核原因长度不能超过255个字符")
    private String auditReason;
}

