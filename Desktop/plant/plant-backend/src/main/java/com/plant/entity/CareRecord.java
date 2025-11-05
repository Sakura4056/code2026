package com.plant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_care_record")
public class CareRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userPlantId;
    private String careType;
    private LocalDateTime careTime;
    private BigDecimal waterVolume;
    private String fertilizer;
    private String growthStatus;
    private Long photoId;
    private String remarks;
    private LocalDateTime createTime;
}

