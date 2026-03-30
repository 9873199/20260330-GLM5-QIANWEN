package com.taskplatform.mapper;

import java.time.LocalDateTime;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.taskplatform.entity.Task;

@Mapper
public interface TaskMapper extends BaseMapper<Task> {
    
    /**
     * 分页查询任务列表 - 支持多种查询条件
     */
    @Select({
        "<script>",
        "SELECT *, ",
        "<if test='lng != null and lat != null'>",
        "ROUND(6371 * ACOS(COS(RADIANS(#{lat})) * COS(RADIANS(latitude)) * ",
        "COS(RADIANS(longitude) - RADIANS(#{lng})) + ",
        "SIN(RADIANS(#{lat})) * SIN(RADIANS(latitude))), 2) AS distance, ",
        "</if>",
        "<if test='lng == null or lat == null'>",
        "NULL AS distance, ",
        "</if>",
        "CASE ",
        "   WHEN current_participants >= max_participants THEN 4 ",
        "   ELSE status ",
        "END AS actual_status, ",
        "(max_participants - current_participants) AS need_participants ",
        "FROM task ",
        "WHERE deleted = 0 ",
        "AND (start_time IS NULL OR start_time > NOW()) ", // 只显示未过期的任务
        "<if test='status != null'>AND status = #{status}</if>",
        "<if test='province != null and city != null and district != null'>",
        "AND province = #{province} AND city = #{city} AND district = #{district} ",
        "</if>",
        "ORDER BY ",
        "<choose>",
        "   <when test='lng != null and lat != null'>",
        "       distance ASC ",
        "   </when>",
        "   <when test='province != null and city != null and district != null'>",
        "       end_time DESC ",
        "   </when>",
        "   <otherwise>",
        "       create_time DESC ",
        "   </otherwise>",
        "</choose>",
        "</script>"
    })
    Page<Task> selectTaskList(Page<Task> page,
                              @Param("lng") Double longitude,
                              @Param("lat") Double latitude,
                              @Param("province") String province,
                              @Param("city") String city,
                              @Param("district") String district,
                              @Param("status") Integer status);
    
    /**
     * 查询附近任务
     */
    @Select("SELECT *, " +
            "ROUND(6371 * ACOS(COS(RADIANS(#{lat})) * COS(RADIANS(latitude)) * " +
            "COS(RADIANS(longitude) - RADIANS(#{lng})) + " +
            "SIN(RADIANS(#{lat})) * SIN(RADIANS(latitude))), 2) AS distance, " +
            "CASE " +
            "   WHEN current_participants >= max_participants THEN 4 " +
            "   ELSE status " +
            "END AS actual_status, " +
            "(max_participants - current_participants) AS need_participants " +
            "FROM task " +
            "WHERE deleted = 0 " +
            "<if test='status != null'>AND status = #{status}</if> " +
            "HAVING distance &lt; #{radius} " +  // &lt; 是 < 的转义
            "ORDER BY distance ASC " +
            "LIMIT #{limit}")
    List<Task> selectNearbyTasks(@Param("lng") Double longitude,
                                  @Param("lat") Double latitude,
                                  @Param("radius") Double radius,
                                  @Param("status") Integer status,
                                  @Param("limit") Integer limit);
    
    /**
     * 分页查询用户参与的任务（包括发布的和加入的）
     * 按开始时间倒序排序（MySQL 兼容版本）
     */
    @Select({
        "<script>",
        "SELECT t.*, ",
        "CASE ",
        "   WHEN t.publisher_id = #{userId} THEN 'publish' ",
        "   ELSE 'join' ",
        "END AS participate_type ",
        "FROM task t ",
        "LEFT JOIN task_participant tp ON t.id = tp.task_id AND tp.user_id = #{userId} AND tp.status = 1 ",
        "WHERE t.deleted = 0 ",
        "AND (t.publisher_id = #{userId} OR tp.id IS NOT NULL) ",
        "<if test='participateType == \"publish\"'>",
        "AND t.publisher_id = #{userId} ",
        "</if>",
        "<if test='participateType == \"join\"'>",
        "AND tp.id IS NOT NULL ",
        "</if>",
        "ORDER BY ",
        "   CASE ",
        "       WHEN t.start_time IS NULL THEN 1 ",
        "       ELSE 0 ",
        "   END, ",  
        "   t.start_time DESC, ",
        "   t.create_time DESC",
        "</script>"
    })
    Page<Task> selectUserParticipatedTasks(Page<Task> page,
                                            @Param("userId") Long userId,
                                            @Param("participateType") String participateType);
    
    /**
     * 查询用户在指定时间段内是否有时间冲突的任务
     * 
     * @param userId 用户ID
     * @param startTime 开始时间
     * @param endTime 结束时间（等于开始时间）
     * @param excludeTaskId 排除的任务ID（更新时使用）
     * @return 冲突的任务列表
     */
    @Select({
        "<script>",
        "SELECT t.* FROM task t ",
        "LEFT JOIN task_participant tp ON t.id = tp.task_id AND tp.user_id = #{userId} AND tp.status = 1 ",
        "WHERE t.deleted = 0 ",
        "AND (t.publisher_id = #{userId} OR tp.id IS NOT NULL) ",
        "AND t.status IN (0, 1, 4) ", // 召集中、进行中、已满员的任务算时间冲突
        "AND t.start_time IS NOT NULL ",
        "AND t.start_time = #{startTime} ", // 开始时间相等即冲突（因为截止时间等于开始时间）
        "<if test='excludeTaskId != null'>",
        "AND t.id != #{excludeTaskId} ",
        "</if>",
        "</script>"
    })
    List<Task> selectTimeConflictTasks(@Param("userId") Long userId,
                                        @Param("startTime") LocalDateTime startTime,
                                        @Param("excludeTaskId") Long excludeTaskId);
    
    /**
     * 查询用户在指定时间段内参与的任务数量
     */
    @Select({
        "<script>",
        "SELECT COUNT(DISTINCT t.id) FROM task t ",
        "LEFT JOIN task_participant tp ON t.id = tp.task_id AND tp.user_id = #{userId} AND tp.status = 1 ",
        "WHERE t.deleted = 0 ",
        "AND (t.publisher_id = #{userId} OR tp.id IS NOT NULL) ",
        "AND t.status IN (0, 1, 4) ",
        "AND t.start_time IS NOT NULL ",
        "AND t.start_time = #{startTime} ",
        "<if test='excludeTaskId != null'>",
        "AND t.id != #{excludeTaskId} ",
        "</if>",
        "</script>"
    })
    int countTimeConflictTasks(@Param("userId") Long userId,
                               @Param("startTime") LocalDateTime startTime,
                               @Param("excludeTaskId") Long excludeTaskId);
}