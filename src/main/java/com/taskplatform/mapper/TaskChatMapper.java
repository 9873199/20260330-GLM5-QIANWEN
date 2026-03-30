package com.taskplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.taskplatform.entity.TaskChat;
import com.taskplatform.vo.ChatMessageVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TaskChatMapper extends BaseMapper<TaskChat> {
    
    /**
     * 优化策略1：游标分页（Cursor Pagination）
     * 基于ID的游标分页，性能恒定，不受OFFSET影响
     * 时间复杂度 O(log n)
     */
    @Select("SELECT c.id, c.task_id, c.user_id, c.message_type, c.content, " +
            "c.reply_to_id, c.reply_to_user_id, c.reply_to_content, c.create_time, " +
            "u.nickname as user_nickname, u.avatar as user_avatar, u.avatar_thumb as user_avatar_thumb, " +
            "ru.nickname as reply_to_user_nickname " +
            "FROM task_chat c " +
            "LEFT JOIN user u ON c.user_id = u.id " +
            "LEFT JOIN user ru ON c.reply_to_user_id = ru.id " +
            "WHERE c.task_id = #{taskId} AND c.is_deleted = 0 " +
            "AND (#{lastId} IS NULL OR c.id < #{lastId}) " +  // 游标条件
            "ORDER BY c.id DESC " +  // 按ID倒序，最新消息在前
            "LIMIT #{pageSize}")
    List<ChatMessageVO> selectChatMessagesByCursor(@Param("taskId") Long taskId,
                                                   @Param("lastId") Long lastId,
                                                   @Param("pageSize") Integer pageSize);
    
    /**
     * 传统分页（供对比，实际不用）
     * 性能会随着OFFSET增大而下降
     */
    @Select("SELECT c.id, c.task_id, c.user_id, c.message_type, c.content, " +
            "c.reply_to_id, c.reply_to_user_id, c.reply_to_content, c.create_time, " +
            "u.nickname as user_nickname, u.avatar as user_avatar, u.avatar_thumb as user_avatar_thumb, " +
            "ru.nickname as reply_to_user_nickname " +
            "FROM task_chat c " +
            "LEFT JOIN user u ON c.user_id = u.id " +
            "LEFT JOIN user ru ON c.reply_to_user_id = ru.id " +
            "WHERE c.task_id = #{taskId} AND c.is_deleted = 0 " +
            "ORDER BY c.id DESC " +
            "LIMIT #{offset}, #{pageSize}")
    List<ChatMessageVO> selectChatMessagesByOffset(@Param("taskId") Long taskId,
                                                   @Param("offset") Integer offset,
                                                   @Param("pageSize") Integer pageSize);
    
    /**
     * 获取最新的消息（用于轮询）
     */
    @Select("SELECT c.id, c.task_id, c.user_id, c.message_type, c.content, " +
            "c.reply_to_id, c.reply_to_user_id, c.reply_to_content, c.create_time, " +
            "u.nickname as user_nickname, u.avatar as user_avatar, u.avatar_thumb as user_avatar_thumb, " +
            "ru.nickname as reply_to_user_nickname " +
            "FROM task_chat c " +
            "LEFT JOIN user u ON c.user_id = u.id " +
            "LEFT JOIN user ru ON c.reply_to_user_id = ru.id " +
            "WHERE c.task_id = #{taskId} AND c.is_deleted = 0 AND c.id > #{lastId} " +
            "ORDER BY c.id ASC")
    List<ChatMessageVO> selectNewMessages(@Param("taskId") Long taskId,
                                          @Param("lastId") Long lastId);
    
    /**
     * 获取消息总数（用于Redis缓存）
     */
    @Select("SELECT COUNT(*) FROM task_chat WHERE task_id = #{taskId} AND is_deleted = 0")
    Long countByTaskId(@Param("taskId") Long taskId);
    
    /**
     * 获取最新的消息ID（用于Redis缓存）
     */
    @Select("SELECT MAX(id) FROM task_chat WHERE task_id = #{taskId} AND is_deleted = 0")
    Long getMaxIdByTaskId(@Param("taskId") Long taskId);
}