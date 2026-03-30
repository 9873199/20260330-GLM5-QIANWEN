package com.taskplatform.service.impl;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taskplatform.common.constant.RedisConstants;
import com.taskplatform.dto.SendChatRequest;
import com.taskplatform.entity.Task;
import com.taskplatform.entity.TaskChat;
import com.taskplatform.entity.User;
import com.taskplatform.exception.BusinessException;
import com.taskplatform.mapper.TaskChatMapper;
import com.taskplatform.mapper.TaskMapper;
import com.taskplatform.mapper.UserMapper;
import com.taskplatform.service.ChatService;
import com.taskplatform.service.SysParamService;
import com.taskplatform.util.ChatCacheUtil;
import com.taskplatform.util.ChatValidationUtil;
import com.taskplatform.util.RedisUtils;
import com.taskplatform.vo.ChatListVO;
import com.taskplatform.vo.ChatMessageVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

  private final TaskChatMapper taskChatMapper;
  private final UserMapper userMapper;
  private final TaskMapper taskMapper;
  private final RedisUtils redisUtils;
  private final SysParamService sysParamService;

  @Override
  @Transactional(rollbackFor = Exception.class)
  public ChatMessageVO sendMessage(Long userId, SendChatRequest request) {
    // Validate chat functionality is enabled
    ChatValidationUtil.validateChatEnabled(sysParamService);

    // Validate user and task exist
    User user = ChatValidationUtil.validateUserExists(userMapper, userId);
    Task task = ChatValidationUtil.validateTaskExists(taskMapper, request.getTaskId());

    // Create chat message
    TaskChat chat = new TaskChat();
    chat.setTaskId(request.getTaskId());
    chat.setUserId(userId);
    chat.setMessageType(request.getMessageType() != null ? request.getMessageType() : 1);
    chat.setContent(request.getContent());
    chat.setIsDeleted(0);
    chat.setCreateTime(LocalDateTime.now());

    // Handle reply message
    TaskChat replyTo = null;
    if (request.getReplyToId() != null) {
      replyTo = taskChatMapper.selectById(request.getReplyToId());
      if (replyTo != null) {
        chat.setReplyToId(replyTo.getId());
        chat.setReplyToUserId(replyTo.getUserId());
        // Cache reply content to reduce future queries
        String replyContent = replyTo.getContent();
        if (replyContent.length() > 100) {
          replyContent = replyContent.substring(0, 100) + "...";
        }
        chat.setReplyToContent(replyContent);
      }
    }

    taskChatMapper.insert(chat);

    // Update Redis cache
    ChatCacheUtil.updateChatCache(redisUtils, userMapper, chat, replyTo);

    log.info("User {} sent message in task {}: {}", userId, request.getTaskId(), request.getContent());

    // Return complete message VO
    return ChatCacheUtil.convertToVO(chat, user, userMapper, replyTo);
  }

  @Override
  public ChatListVO getChatMessages(Long taskId, Long lastId, Integer pageSize) {
    // Check if chat functionality is enabled
    ChatValidationUtil.validateChatEnabled(sysParamService);

    if (pageSize == null || pageSize <= 0) {
      pageSize = 20;
    }
    if (pageSize > 100) {
      pageSize = 100;
    }

    return ChatCacheUtil.getChatMessagesWithCaching(redisUtils, taskChatMapper, taskId, lastId, pageSize);
  }

  @Override
  public List<ChatMessageVO> pollNewMessages(Long taskId, Long lastId) {
    // Check if chat functionality is enabled
    ChatValidationUtil.validateChatEnabled(sysParamService);

    if (lastId == null) {
      lastId = 0L;
    }

    // Get latest message ID
    String latestIdKey = RedisConstants.CHAT_LATEST_ID_KEY + taskId;
    String latestIdStr = redisUtils.get(latestIdKey);

    if (latestIdStr != null && Long.parseLong(latestIdStr) <= lastId) {
      // No new messages
      return Collections.emptyList();
    }

    // Query new messages
    List<ChatMessageVO> newMessages = taskChatMapper.selectNewMessages(taskId, lastId);

    // Update latest message ID in cache
    if (!newMessages.isEmpty()) {
      Long maxId = newMessages.stream().mapToLong(ChatMessageVO::getId).max().orElse(lastId);
      redisUtils.set(latestIdKey, String.valueOf(maxId), RedisConstants.CHAT_CACHE_EXPIRE);
    }

    return newMessages;
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void deleteMessage(Long messageId, Long userId) {
    // Check if chat functionality is enabled
    ChatValidationUtil.validateChatEnabled(sysParamService);

    TaskChat chat = taskChatMapper.selectById(messageId);
    if (chat == null) {
      throw new BusinessException("Message does not exist");
    }

    // Only sender can delete their own message
    if (!chat.getUserId().equals(userId)) {
      throw new BusinessException("No permission to delete this message");
    }

    // Soft delete
    chat.setIsDeleted(1);
    taskChatMapper.updateById(chat);

    // Delete message detail cache
    String messageKey = RedisConstants.CHAT_MESSAGE_KEY + messageId;
    redisUtils.delete(messageKey);

    // Update message count cache
    String countKey = RedisConstants.CHAT_COUNT_KEY + chat.getTaskId();
    Long newCount = redisUtils.decrement(countKey, 1);
    if (newCount != null && newCount < 0) {
      redisUtils.delete(countKey);
    }

    // Clear chat list cache
    String listPattern = RedisConstants.CHAT_LIST_KEY + chat.getTaskId() + ":*";
    redisUtils.deleteByPattern(listPattern);

    log.info("User {} deleted message {}", userId, messageId);
  }

  @Override
  public ChatMessageVO getMessageDetail(Long messageId) {
    // Check if chat functionality is enabled
    ChatValidationUtil.validateChatEnabled(sysParamService);

    // Get from cache first
    String messageKey = RedisConstants.CHAT_MESSAGE_KEY + messageId;
    String cachedMessage = redisUtils.get(messageKey);

    if (cachedMessage != null) {
      return JSON.parseObject(cachedMessage, ChatMessageVO.class);
    }

    // Cache miss, query database
    TaskChat chat = taskChatMapper.selectById(messageId);
    if (chat == null) {
      throw new BusinessException("Message does not exist");
    }

    User user = userMapper.selectById(chat.getUserId());
    ChatMessageVO vo = ChatCacheUtil.convertToVO(chat, user, userMapper, null);

    // Store in cache
    redisUtils.set(messageKey, JSON.toJSONString(vo), RedisConstants.CHAT_CACHE_EXPIRE);

    return vo;
  }

  @Override
  public Long getTotalChatCount(Long taskId) {
    return ChatCacheUtil.getChatCountFromCache(redisUtils, taskChatMapper, taskId);
  }

  @Override
  public List<ChatMessageVO> searchMessages(Long taskId, String keyword) {
    // Check if chat functionality is enabled
    ChatValidationUtil.validateChatEnabled(sysParamService);

    return ChatCacheUtil.performSearch(taskChatMapper, userMapper, taskId, keyword);
  }

  @Override
  public void clearChatCache(Long taskId) {
    // Clear message count cache
    String countKey = RedisConstants.CHAT_COUNT_KEY + taskId;
    redisUtils.delete(countKey);

    // Clear latest message ID cache
    String latestIdKey = RedisConstants.CHAT_LATEST_ID_KEY + taskId;
    redisUtils.delete(latestIdKey);

    // Clear all chat list caches
    String listPattern = RedisConstants.CHAT_LIST_KEY + taskId + ":*";
    redisUtils.deleteByPattern(listPattern);

    log.info("Cleared chat cache for task {}", taskId);
  }
}
