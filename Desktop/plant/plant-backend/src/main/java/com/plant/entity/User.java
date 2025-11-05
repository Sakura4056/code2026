package com.plant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private String password;
    private String phone;
    private String email; // 邮箱地址
    private String nickname;
    private String avatar;
    private String role; // 用户角色（ADMIN-管理员/USER-普通用户）
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

