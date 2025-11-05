package com.plant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_growth_album")
public class GrowthAlbum {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userPlantId;
    private String photoUrl;
    private LocalDateTime uploadTime;
    private String remarks;
    private LocalDateTime createTime;
}

