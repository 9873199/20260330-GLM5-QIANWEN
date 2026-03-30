package com.taskplatform.util;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taskplatform.common.constant.RedisConstants;
import com.taskplatform.entity.TaskChat;
import com.taskplatform.entity.User;
import com.taskplatform.mapper.TaskChatMapper;
import com.taskplatform.mapper.UserMapper;
import com.taskplatform.util.RedisUtils;
import com.taskplatform.vo.ChatListVO;
import com.taskplatform.vo.ChatMessageVO;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Utility class for chat cache operations
 */
@Slf4j
public class ChatCacheUtil {
    
    /**
     * Update chat cache after sending a message
     */
    public static void updateChatCache(RedisUtils redisUtils, UserMapper userMapper, TaskChat chat, TaskChat replyTo) {
        try {
            // Update message count cache
            String countKey = RedisConstants.CHAT_COUNT_KEY + chat.getTaskId();
            redisUtils.increment(countKey, 1);
            redisUtils.expire(countKey, RedisConstants.CHAT_COUNT_EXPIRE);

            // Update latest message ID cache
            String latestIdKey = RedisConstants.CHAT_LATEST_ID_KEY + chat.getTaskId();
            redisUtils.set(latestIdKey, String.valueOf(chat.getId()), RedisConstants.CHAT_CACHE_EXPIRE);

            // Cache message detail (for quick queries)
            String messageKey = RedisConstants.CHAT_MESSAGE_KEY + chat.getId();
            User sender = userMapper.selectById(chat.getUserId());
            ChatMessageVO vo = convertToVO(chat, sender, userMapper, replyTo);
            redisUtils.set(messageKey, JSON.toJSONString(vo), RedisConstants.CHAT_CACHE_EXPIRE);

            // Clear chat list cache (because the list changed)
            String listPattern = RedisConstants.CHAT_LIST_KEY + chat.getTaskId() + ":*";
            redisUtils.deleteByPattern(listPattern);

            log.debug("Chat cache updated - taskId: {}, messageId: {}", chat.getTaskId(), chat.getId());
        } catch (Exception e) {
            log.error("Failed to update chat cache", e);
        }
    }

    /**
     * Convert to VO object
     */
    public static ChatMessageVO convertToVO(TaskChat chat, User user, UserMapper userMapper, TaskChat replyTo) {
        ChatMessageVO vo = new ChatMessageVO();
        vo.setId(chat.getId());
        vo.setTaskId(chat.getTaskId());
        vo.setUserId(chat.getUserId());
        vo.setUserNickname(user != null ? user.getNickname() : "Unknown User");
        vo.setUserAvatar(user != null ? user.getAvatar() : null);
        vo.setUserAvatarThumb(user != null ? user.getAvatarThumb() : null);
        vo.setMessageType(chat.getMessageType());
        vo.setContent(chat.getContent());
        vo.setReplyToId(chat.getReplyToId());
        vo.setReplyToUserId(chat.getReplyToUserId());
        vo.setReplyToContent(chat.getReplyToContent());
        vo.setCreateTime(chat.getCreateTime());

        // Format time string
        if (chat.getCreateTime() != null) {
            java.time.format.DateTimeFormatter formatter = 
                java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            vo.setCreateTimeStr(chat.getCreateTime().format(formatter));
        }

        // Get reply-to user info if needed
        if (chat.getReplyToUserId() != null) {
            User replyToUser = userMapper.selectById(chat.getReplyToUserId());
            if (replyToUser != null) {
                vo.setReplyToUserNickname(replyToUser.getNickname());
            }
        }

        return vo;
    }
    
    /**
     * Perform search operation on chat messages
     */
    public static List<ChatMessageVO> performSearch(TaskChatMapper taskChatMapper, UserMapper userMapper, Long taskId, String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return Collections.emptyList();
        }

        // Use MyBatis-Plus condition builder for fuzzy query
        LambdaQueryWrapper<TaskChat> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TaskChat::getTaskId, taskId).eq(TaskChat::getIsDeleted, 0)
               .like(TaskChat::getContent, keyword).orderByDesc(TaskChat::getCreateTime).last("LIMIT 50"); // Limit to 50 results

        List<TaskChat> chats = taskChatMapper.selectList(wrapper);

        return chats.stream().map(chat -> {
            User user = userMapper.selectById(chat.getUserId());
            return convertToVO(chat, user, userMapper, null);
        }).collect(Collectors.toList());
    }
    
    /**
     * Get chat messages with pagination and caching
     */
    public static ChatListVO getChatMessagesWithCaching(RedisUtils redisUtils, TaskChatMapper taskChatMapper, 
                                                        Long taskId, Long lastId, Integer pageSize) {
        // Try to get chat list from cache
        String listCacheKey = RedisConstants.CHAT_LIST_KEY + taskId + ":" + lastId + ":" + pageSize;
        String cachedList = redisUtils.get(listCacheKey);

        if (cachedList != null) {
            log.debug("Getting chat list from cache - taskId: {}, lastId: {}", taskId, lastId);
            return com.alibaba.fastjson.JSON.parseObject(cachedList, com.taskplatform.vo.ChatListVO.class);
        }

        // Cache miss, query database
        log.debug("Cache miss, querying database for chat list - taskId: {}, lastId: {}", taskId, lastId);

        // Use cursor pagination query
        List<com.taskplatform.vo.ChatMessageVO> messages = 
            taskChatMapper.selectChatMessagesByCursor(taskId, lastId, pageSize);

        // Get total count (preferably from cache)
        Long total = getChatCountFromCache(redisUtils, taskChatMapper, taskId);

        com.taskplatform.vo.ChatListVO result = new com.taskplatform.vo.ChatListVO();
        result.setMessages(messages);
        result.setTotal(total);

        if (!messages.isEmpty()) {
            result.setLastId(messages.get(messages.size() - 1).getId());
        }
        result.setHasMore(messages.size() >= pageSize);

        // Cache query result (5 minutes validity)
        redisUtils.set(listCacheKey, com.alibaba.fastjson.JSON.toJSONString(result), 300);

        return result;
    }
    
    /**
     * Get message count from cache
     */
    public static Long getChatCountFromCache(RedisUtils redisUtils, TaskChatMapper taskChatMapper, Long taskId) {
        String countKey = RedisConstants.CHAT_COUNT_KEY + taskId;
        String countStr = redisUtils.get(countKey);

        if (countStr != null) {
            return Long.parseLong(countStr);
        }

        // Cache miss, query database
        Long count = taskChatMapper.countByTaskId(taskId);
        redisUtils.set(countKey, String.valueOf(count), RedisConstants.CHAT_COUNT_EXPIRE);

        return count;
    }
}