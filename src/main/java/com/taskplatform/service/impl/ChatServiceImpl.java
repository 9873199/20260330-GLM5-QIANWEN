package com.taskplatform.service.impl;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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

  @Override
  @Transactional(rollbackFor = Exception.class)
  public ChatMessageVO sendMessage(Long userId, SendChatRequest request) {
    // 1. 验证用户是否存在
    User user = userMapper.selectById(userId);
    if (user == null) {
      throw new BusinessException("用户不存在");
    }

    // 2. 验证任务是否存在
    Task task = taskMapper.selectById(request.getTaskId());
    if (task == null) {
      throw new BusinessException("任务不存在");
    }

    // 3. 创建聊天消息
    TaskChat chat = new TaskChat();
    chat.setTaskId(request.getTaskId());
    chat.setUserId(userId);
    chat.setMessageType(request.getMessageType() != null ? request.getMessageType() : 1);
    chat.setContent(request.getContent());
    chat.setIsDeleted(0);
    chat.setCreateTime(LocalDateTime.now());

    // 4. 处理回复消息
    if (request.getReplyToId() != null) {
      TaskChat replyTo = taskChatMapper.selectById(request.getReplyToId());
      if (replyTo != null) {
        chat.setReplyToId(replyTo.getId());
        chat.setReplyToUserId(replyTo.getUserId());
        // 缓存被回复的消息内容，减少后续查询
        String replyContent = replyTo.getContent();
        if (replyContent.length() > 100) {
          replyContent = replyContent.substring(0, 100) + "...";
        }
        chat.setReplyToContent(replyContent);
      }
    }

    taskChatMapper.insert(chat);

    // 5. 优化策略2：更新Redis缓存
    updateChatCache(chat, task);

    log.info("用户 {} 在任务 {} 中发送消息: {}", userId, request.getTaskId(), request.getContent());

    // 6. 返回完整的消息VO
    return convertToVO(chat, user);
  }

  /**
   * 优化策略2：更新聊天相关的缓存
   */
  private void updateChatCache(TaskChat chat, Task task) {
    try {
      // 5.1 更新消息总数缓存
      String countKey = RedisConstants.CHAT_COUNT_KEY + chat.getTaskId();
      redisUtils.increment(countKey, 1);
      redisUtils.expire(countKey, RedisConstants.CHAT_COUNT_EXPIRE);

      // 5.2 更新最新消息ID缓存
      String latestIdKey = RedisConstants.CHAT_LATEST_ID_KEY + chat.getTaskId();
      redisUtils.set(latestIdKey, String.valueOf(chat.getId()), RedisConstants.CHAT_CACHE_EXPIRE);

      // 5.3 缓存消息详情（用于快速查询）
      String messageKey = RedisConstants.CHAT_MESSAGE_KEY + chat.getId();
      User sender = userMapper.selectById(chat.getUserId());
      ChatMessageVO vo = convertToVO(chat, sender);
      redisUtils.set(messageKey, JSON.toJSONString(vo), RedisConstants.CHAT_CACHE_EXPIRE);

      // 5.4 清除聊天列表缓存（因为列表变了）
      String listPattern = RedisConstants.CHAT_LIST_KEY + chat.getTaskId() + ":*";
      redisUtils.deleteByPattern(listPattern);

      log.debug("聊天缓存已更新 - taskId: {}, messageId: {}", chat.getTaskId(), chat.getId());
    } catch (Exception e) {
      log.error("更新聊天缓存失败", e);
    }
  }

  @Override
  public ChatListVO getChatMessages(Long taskId, Long lastId, Integer pageSize) {
    if (pageSize == null || pageSize <= 0) {
      pageSize = 20;
    }
    if (pageSize > 100) {
      pageSize = 100;
    }

    // 尝试从缓存获取聊天列表
    String listCacheKey = RedisConstants.CHAT_LIST_KEY + taskId + ":" + lastId + ":" + pageSize;
    String cachedList = redisUtils.get(listCacheKey);

    if (cachedList != null) {
      log.debug("从缓存获取聊天列表 - taskId: {}, lastId: {}", taskId, lastId);
      return JSON.parseObject(cachedList, ChatListVO.class);
    }

    // 缓存未命中，查询数据库
    log.debug("缓存未命中，从数据库查询聊天列表 - taskId: {}, lastId: {}", taskId, lastId);

    // 优化策略1：使用游标分页查询
    List<ChatMessageVO> messages =
        taskChatMapper.selectChatMessagesByCursor(taskId, lastId, pageSize);

    // 获取消息总数（优先从缓存获取）
    Long total = getChatCountFromCache(taskId);

    ChatListVO result = new ChatListVO();
    result.setMessages(messages);
    result.setTotal(total);

    if (!messages.isEmpty()) {
      result.setLastId(messages.get(messages.size() - 1).getId());
    }
    result.setHasMore(messages.size() >= pageSize);

    // 缓存查询结果（5分钟有效期）
    redisUtils.set(listCacheKey, JSON.toJSONString(result), 300);

    return result;
  }

  /**
   * 从缓存获取消息总数
   */
  private Long getChatCountFromCache(Long taskId) {
    String countKey = RedisConstants.CHAT_COUNT_KEY + taskId;
    String countStr = redisUtils.get(countKey);

    if (countStr != null) {
      return Long.parseLong(countStr);
    }

    // 缓存未命中，查询数据库
    Long count = taskChatMapper.countByTaskId(taskId);
    redisUtils.set(countKey, String.valueOf(count), RedisConstants.CHAT_COUNT_EXPIRE);

    return count;
  }

  @Override
  public List<ChatMessageVO> pollNewMessages(Long taskId, Long lastId) {
    if (lastId == null) {
      lastId = 0L;
    }

    // 获取最新的消息ID
    String latestIdKey = RedisConstants.CHAT_LATEST_ID_KEY + taskId;
    String latestIdStr = redisUtils.get(latestIdKey);

    if (latestIdStr != null && Long.parseLong(latestIdStr) <= lastId) {
      // 没有新消息
      return Collections.emptyList();
    }

    // 查询新消息
    List<ChatMessageVO> newMessages = taskChatMapper.selectNewMessages(taskId, lastId);

    // 更新缓存中的最新消息ID
    if (!newMessages.isEmpty()) {
      Long maxId = newMessages.stream().mapToLong(ChatMessageVO::getId).max().orElse(lastId);
      redisUtils.set(latestIdKey, String.valueOf(maxId), RedisConstants.CHAT_CACHE_EXPIRE);
    }

    return newMessages;
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void deleteMessage(Long messageId, Long userId) {
    TaskChat chat = taskChatMapper.selectById(messageId);
    if (chat == null) {
      throw new BusinessException("消息不存在");
    }

    // 只有发送者可以删除自己的消息
    if (!chat.getUserId().equals(userId)) {
      throw new BusinessException("无权删除此消息");
    }

    // 软删除
    chat.setIsDeleted(1);
    taskChatMapper.updateById(chat);

    // 删除消息详情缓存
    String messageKey = RedisConstants.CHAT_MESSAGE_KEY + messageId;
    redisUtils.delete(messageKey);

    // 更新消息总数缓存
    String countKey = RedisConstants.CHAT_COUNT_KEY + chat.getTaskId();
    Long newCount = redisUtils.decrement(countKey, 1);
    if (newCount != null && newCount < 0) {
      redisUtils.delete(countKey);
    }

    // 清除聊天列表缓存
    String listPattern = RedisConstants.CHAT_LIST_KEY + chat.getTaskId() + ":*";
    redisUtils.deleteByPattern(listPattern);

    log.info("用户 {} 删除了消息 {}", userId, messageId);
  }

  @Override
  public ChatMessageVO getMessageDetail(Long messageId) {
    // 先从缓存获取
    String messageKey = RedisConstants.CHAT_MESSAGE_KEY + messageId;
    String cachedMessage = redisUtils.get(messageKey);

    if (cachedMessage != null) {
      return JSON.parseObject(cachedMessage, ChatMessageVO.class);
    }

    // 缓存未命中，查询数据库
    TaskChat chat = taskChatMapper.selectById(messageId);
    if (chat == null) {
      throw new BusinessException("消息不存在");
    }

    User user = userMapper.selectById(chat.getUserId());
    ChatMessageVO vo = convertToVO(chat, user);

    // 存入缓存
    redisUtils.set(messageKey, JSON.toJSONString(vo), RedisConstants.CHAT_CACHE_EXPIRE);

    return vo;
  }

  @Override
  public Long getTotalChatCount(Long taskId) {
    return getChatCountFromCache(taskId);
  }

  @Override
  public List<ChatMessageVO> searchMessages(Long taskId, String keyword) {
    if (keyword == null || keyword.trim().isEmpty()) {
      return Collections.emptyList();
    }

    // 使用MyBatis-Plus的条件构造器进行模糊查询
    LambdaQueryWrapper<TaskChat> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(TaskChat::getTaskId, taskId).eq(TaskChat::getIsDeleted, 0)
        .like(TaskChat::getContent, keyword).orderByDesc(TaskChat::getCreateTime).last("LIMIT 50"); // 限制最多返回50条

    List<TaskChat> chats = taskChatMapper.selectList(wrapper);

    return chats.stream().map(chat -> {
      User user = userMapper.selectById(chat.getUserId());
      return convertToVO(chat, user);
    }).collect(Collectors.toList());
  }

  @Override
  public void clearChatCache(Long taskId) {
    // 清除消息总数缓存
    String countKey = RedisConstants.CHAT_COUNT_KEY + taskId;
    redisUtils.delete(countKey);

    // 清除最新消息ID缓存
    String latestIdKey = RedisConstants.CHAT_LATEST_ID_KEY + taskId;
    redisUtils.delete(latestIdKey);

    // 清除所有聊天列表缓存
    String listPattern = RedisConstants.CHAT_LIST_KEY + taskId + ":*";
    redisUtils.deleteByPattern(listPattern);

    log.info("已清除任务 {} 的聊天缓存", taskId);
  }

  /**
   * 转换为VO对象
   */
  private ChatMessageVO convertToVO(TaskChat chat, User user) {
    ChatMessageVO vo = new ChatMessageVO();
    vo.setId(chat.getId());
    vo.setTaskId(chat.getTaskId());
    vo.setUserId(chat.getUserId());
    vo.setUserNickname(user != null ? user.getNickname() : "未知用户");
    vo.setUserAvatar(user != null ? user.getAvatar() : null);
    vo.setUserAvatarThumb(user != null ? user.getAvatarThumb() : null);
    vo.setMessageType(chat.getMessageType());
    vo.setContent(chat.getContent());
    vo.setReplyToId(chat.getReplyToId());
    vo.setReplyToUserId(chat.getReplyToUserId());
    vo.setReplyToContent(chat.getReplyToContent());
    vo.setCreateTime(chat.getCreateTime());

    // 格式化时间字符串
    if (chat.getCreateTime() != null) {
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
      vo.setCreateTimeStr(chat.getCreateTime().format(formatter));
    }

    // 如果需要被回复用户的信息
    if (chat.getReplyToUserId() != null) {
      User replyToUser = userMapper.selectById(chat.getReplyToUserId());
      if (replyToUser != null) {
        vo.setReplyToUserNickname(replyToUser.getNickname());
      }
    }

    return vo;
  }
}
