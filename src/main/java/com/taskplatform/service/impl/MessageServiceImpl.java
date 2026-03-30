package com.taskplatform.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taskplatform.entity.SystemMessage;
import com.taskplatform.exception.BusinessException;
import com.taskplatform.mapper.SystemMessageMapper;
import com.taskplatform.service.MessageService;
import com.taskplatform.vo.SystemMessageVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

  private final SystemMessageMapper systemMessageMapper;

  @Override
  public void sendSystemMessage(Long userId, String title, String content, String bizType,
      Long bizId) {
    SystemMessage message = new SystemMessage();
    message.setUserId(userId);
    message.setMessageType(1);
    message.setTitle(title);
    message.setContent(content);
    message.setBizType(bizType);
    message.setBizId(bizId);
    message.setIsRead(0);
    message.setStatus(1);

    systemMessageMapper.insert(message);
    log.info("系统消息已发送 - userId: {}, title: {}", userId, title);
  }

  @Override
  public void batchSendSystemMessage(List<Long> userIds, String title, String content,
      String bizType, Long bizId) {
    for (Long userId : userIds) {
      sendSystemMessage(userId, title, content, bizType, bizId);
    }
    log.info("批量系统消息已发送 - 用户数: {}, title: {}", userIds.size(), title);
  }

  @Override
  public List<SystemMessageVO> getUnreadMessages(Long userId) {
    List<SystemMessage> messages = systemMessageMapper.selectUnreadMessages(userId);

    return messages.stream().map(msg -> {
      SystemMessageVO vo = new SystemMessageVO();
      BeanUtils.copyProperties(msg, vo);
      return vo;
    }).collect(Collectors.toList());
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void markAsRead(Long messageId, Long userId) {
    SystemMessage message = systemMessageMapper.selectById(messageId);
    if (message == null) {
      throw new BusinessException("消息不存在");
    }
    if (!message.getUserId().equals(userId)) {
      throw new BusinessException("无权操作");
    }

    message.setIsRead(1);
    message.setReadTime(LocalDateTime.now());
    systemMessageMapper.updateById(message);
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void markAllAsRead(Long userId) {
    systemMessageMapper.markAllAsRead(userId);
  }

  public int getUnreadCount(Long userId) {
    // selectCount 返回 Long 类型，需要转换为 int
    Long count = systemMessageMapper
        .selectCount(new LambdaQueryWrapper<SystemMessage>().eq(SystemMessage::getUserId, userId)
            .eq(SystemMessage::getIsRead, 0).eq(SystemMessage::getStatus, 1));

    // 将 Long 转换为 int（使用 longValue() 然后转为 int，或者使用 Math.toIntExact()）
    return count != null ? count.intValue() : 0;
  }
}
