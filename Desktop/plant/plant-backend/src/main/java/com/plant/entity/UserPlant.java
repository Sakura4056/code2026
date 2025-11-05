package com.plant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_user_plant")
public class UserPlant {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long plantInfoId;
    private String nickname;
    private String placement;
    private Integer status; // 0-存活/1-枯萎/2-移栽
    private LocalDateTime addTime;
    private LocalDateTime updateTime;
}

