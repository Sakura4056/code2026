package com.plant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_care_plan")
public class CarePlan {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userPlantId;
    private String planType; // 浇水/施肥/修剪/除虫
    private Integer cycle; // 周期（天）
    private LocalDateTime nextExecTime;
    private Integer isRemind; // 0-否/1-是
    private String remindWay; // 邮件（仅支持邮件通知）
    private String adjustReason;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

