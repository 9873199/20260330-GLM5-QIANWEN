package com.taskplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.taskplatform.entity.TaskFreezeRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 任务冻结记录Mapper
 */
@Mapper
public interface TaskFreezeRecordMapper extends BaseMapper<TaskFreezeRecord> {
    
    /**
     * 查询任务的所有冻结记录
     */
    @Select("SELECT * FROM task_freeze_record WHERE task_id = #{taskId} AND status = 0")
    List<TaskFreezeRecord> selectByTaskId(@Param("taskId") Long taskId);
    
    /**
     * 查询需要发送提醒的冻结记录
     */
    @Select("SELECT r.* FROM task_freeze_record r " +
            "LEFT JOIN task t ON r.task_id = t.id " +
            "WHERE r.status = 0 AND r.remind_sent = 0 " +
            "AND t.end_time IS NOT NULL " +
            "AND t.end_time <= #{remindTime}")
    List<TaskFreezeRecord> selectNeedRemind(@Param("remindTime") LocalDateTime remindTime);
    
    /**
     * 查询需要自动解冻的记录
     */
    @Select("SELECT r.* FROM task_freeze_record r " +
            "LEFT JOIN task t ON r.task_id = t.id " +
            "WHERE r.status = 0 " +
            "AND t.end_time IS NOT NULL " +
            "AND t.end_time <= #{unfreezeTime}")
    List<TaskFreezeRecord> selectNeedUnfreeze(@Param("unfreezeTime") LocalDateTime unfreezeTime);
    
    /**
     * 更新提醒状态
     */
    @Update("UPDATE task_freeze_record SET remind_sent = 1, remind_time = NOW() " +
            "WHERE id = #{id} AND remind_sent = 0")
    int updateRemindSent(@Param("id") Long id);
    
    /**
     * 查询即将解冻的记录
     */
    @Select("SELECT r.* FROM task_freeze_record r " +
            "LEFT JOIN task t ON r.task_id = t.id " +
            "WHERE r.status = 0 " +
            "AND t.end_time IS NOT NULL " +
            "AND t.end_time > #{currentTime}")
    List<TaskFreezeRecord> selectWillUnfreeze(@Param("currentTime") LocalDateTime currentTime);
    
    /**
     * 根据交易ID查询
     */
    @Select("SELECT * FROM task_freeze_record WHERE transaction_id = #{transactionId}")
    TaskFreezeRecord selectByTransactionId(@Param("transactionId") Long transactionId);
}