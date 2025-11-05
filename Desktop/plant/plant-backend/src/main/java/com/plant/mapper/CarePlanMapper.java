package com.plant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.plant.entity.CarePlan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface CarePlanMapper extends BaseMapper<CarePlan> {
    
    @Select("SELECT cp.* FROM t_care_plan cp " +
            "INNER JOIN t_user_plant up ON cp.user_plant_id = up.id " +
            "WHERE up.user_id = #{userId} AND cp.plan_type = #{planType}")
    List<CarePlan> selectByUserIdAndType(Long userId, String planType);
    
    @Select("SELECT cp.* FROM t_care_plan cp " +
            "INNER JOIN t_user_plant up ON cp.user_plant_id = up.id " +
            "WHERE cp.next_exec_time BETWEEN #{startTime} AND #{endTime} AND cp.is_remind = 1")
    List<CarePlan> selectRemindPlans(LocalDateTime startTime, LocalDateTime endTime);
    
    @Select("SELECT cp.*, up.nickname as plant_nickname, up.placement " +
            "FROM t_care_plan cp " +
            "INNER JOIN t_user_plant up ON cp.user_plant_id = up.id " +
            "WHERE up.user_id = #{userId} AND cp.is_remind = 1 " +
            "AND cp.next_exec_time >= NOW() " +
            "ORDER BY cp.next_exec_time ASC")
    List<Map<String, Object>> selectUserRemindPlans(Long userId);
}

