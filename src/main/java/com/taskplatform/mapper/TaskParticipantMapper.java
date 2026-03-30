package com.taskplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.taskplatform.entity.TaskParticipant;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 任务参与者Mapper
 */
@Mapper
public interface TaskParticipantMapper extends BaseMapper<TaskParticipant> {
    
    /**
     * 获取任务参与者用户ID列表
     */
    @Select("SELECT user_id FROM task_participant WHERE task_id = #{taskId} AND status = 1")
    List<Long> getParticipantUserIds(@Param("taskId") Long taskId);
    
    /**
     * 获取任务参与者完整信息（包含座位）
     */
    @Select("SELECT tp.*, u.nickname, u.avatar, u.gender, u.phone " +
            "FROM task_participant tp " +
            "LEFT JOIN user u ON tp.user_id = u.id " +
            "WHERE tp.task_id = #{taskId} AND tp.status = 1 " +
            "ORDER BY tp.seat_index")
    List<TaskParticipant> getParticipantsWithUserInfo(@Param("taskId") Long taskId);
    
    /**
     * 检查座位是否已被占用
     */
    @Select("SELECT COUNT(*) FROM task_participant WHERE task_id = #{taskId} AND seat_position = #{seatPosition} AND status = 1")
    int countBySeatPosition(@Param("taskId") Long taskId, @Param("seatPosition") String seatPosition);
    
    /**
     * 检查座位索引是否已被占用
     */
    @Select("SELECT COUNT(*) FROM task_participant WHERE task_id = #{taskId} AND seat_index = #{seatIndex} AND status = 1")
    int countBySeatIndex(@Param("taskId") Long taskId, @Param("seatIndex") Integer seatIndex);
    
    /**
     * 获取任务中已占用的座位列表
     */
    @Select("SELECT seat_position FROM task_participant WHERE task_id = #{taskId} AND status = 1")
    List<String> getOccupiedSeats(@Param("taskId") Long taskId);
}