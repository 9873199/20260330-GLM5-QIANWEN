package com.taskplatform.controller;

import java.util.List;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.taskplatform.common.api.ApiResult;
import com.taskplatform.dto.SendChatRequest;
import com.taskplatform.exception.BusinessException;
import com.taskplatform.service.ChatService;
import com.taskplatform.service.SysParamService;
import com.taskplatform.util.JwtUtils;
import com.taskplatform.vo.ChatListVO;
import com.taskplatform.vo.ChatMessageVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;

/**
 * 聊天控制器
 * 提供任务相关的聊天功能
 */
@Api(tags = "任务聊天")
@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;
    private final JwtUtils jwtUtils;
    private final SysParamService sysParamService;

    /**
     * 检查聊天功能是否开启
     */
    private void checkChatEnabled() {
        Boolean enabled = sysParamService.getBooleanParam("chat.enabled", true);
        if (!enabled) {
            throw new BusinessException("聊天功能已关闭");
        }
    }

    @PostMapping("/send")
    @ApiOperation("发送聊天消息")
    public ApiResult<ChatMessageVO> sendMessage(
            @RequestHeader("Authorization") String token,
            @Valid @RequestBody SendChatRequest request) {
        checkChatEnabled();
        Long userId = jwtUtils.getUserIdFromToken(jwtUtils.extractToken(token));
        ChatMessageVO message = chatService.sendMessage(userId, request);
        return ApiResult.success("发送成功", message);
    }

    @GetMapping("/list/{taskId}")
    @ApiOperation("获取聊天记录（游标分页）")
    public ApiResult<ChatListVO> getChatMessages(
            @PathVariable Long taskId,
            @RequestParam(required = false) Long lastId,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        checkChatEnabled();
        ChatListVO chatList = chatService.getChatMessages(taskId, lastId, pageSize);
        return ApiResult.success(chatList);
    }

    @GetMapping("/poll/{taskId}")
    @ApiOperation("轮询新消息")
    public ApiResult<List<ChatMessageVO>> pollNewMessages(
            @PathVariable Long taskId,
            @RequestParam Long lastId) {
        checkChatEnabled();
        List<ChatMessageVO> newMessages = chatService.pollNewMessages(taskId, lastId);
        return ApiResult.success(newMessages);
    }

    @DeleteMapping("/delete/{messageId}")
    @ApiOperation("删除消息")
    public ApiResult<String> deleteMessage(
            @RequestHeader("Authorization") String token,
            @PathVariable Long messageId) {
        checkChatEnabled();
        Long userId = jwtUtils.getUserIdFromToken(jwtUtils.extractToken(token));
        chatService.deleteMessage(messageId, userId);
        return ApiResult.success("删除成功");
    }

    @GetMapping("/detail/{messageId}")
    @ApiOperation("获取消息详情")
    public ApiResult<ChatMessageVO> getMessageDetail(@PathVariable Long messageId) {
        checkChatEnabled();
        ChatMessageVO message = chatService.getMessageDetail(messageId);
        return ApiResult.success(message);
    }
}