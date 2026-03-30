package com.taskplatform.service;

import com.taskplatform.dto.SendChatRequest;
import com.taskplatform.vo.ChatListVO;
import com.taskplatform.vo.ChatMessageVO;

import java.util.List;

public interface ChatService {

  /**
   * 发送聊天消息
   */
  ChatMessageVO sendMessage(Long userId, SendChatRequest request);

  /**
   * 获取聊天记录（游标分页，高性能）
   */
  ChatListVO getChatMessages(Long taskId, Long lastId, Integer pageSize);

  /**
   * 轮询新消息
   */
  List<ChatMessageVO> pollNewMessages(Long taskId, Long lastId);

  /**
   * 删除消息（软删除）
   */
  void deleteMessage(Long messageId, Long userId);

  /**
   * 获取消息详情
   */
  ChatMessageVO getMessageDetail(Long messageId);

  /**
   * 获取任务聊天消息总数
   * 
   * @param taskId 任务ID
   * @return 消息总数
   */
  Long getTotalChatCount(Long taskId);

  /**
   * 搜索消息
   * 
   * @param taskId 任务ID
   * @param keyword 搜索关键词
   * @return 匹配的消息列表
   */
  List<ChatMessageVO> searchMessages(Long taskId, String keyword);

  /**
   * 清除指定任务的聊天缓存
   * 
   * @param taskId 任务ID
   */
  void clearChatCache(Long taskId);
}
