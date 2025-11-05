package com.plant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_plant_info")
public class PlantInfo {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String family;
    private String lightDemand;
    private String waterDemand;
    private String tempRange;
    private String soilReq;
    private String disease;
    private String careCycle;
    private String intro;
    private Integer status; // 状态（0-待审核/1-已审核通过/2-已拒绝）
    private Long submitUserId; // 提交用户ID
    private Long auditUserId; // 审核用户ID
    private LocalDateTime auditTime; // 审核时间
    private String auditReason; // 审核原因/备注
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

