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
import com.taskplatform.service.ChatService;
import com.taskplatform.util.JwtUtils;
import com.taskplatform.vo.ChatListVO;
import com.taskplatform.vo.ChatMessageVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;

@Api(tags = "任务聊天")
@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {
    
    private final ChatService chatService;
    private final JwtUtils jwtUtils;
    
    @PostMapping("/send")
    @ApiOperation("发送聊天消息")
    public ApiResult<ChatMessageVO> sendMessage(
            @RequestHeader("Authorization") String token,
            @Valid @RequestBody SendChatRequest request) {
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
        ChatListVO chatList = chatService.getChatMessages(taskId, lastId, pageSize);
        return ApiResult.success(chatList);
    }
    
    @GetMapping("/poll/{taskId}")
    @ApiOperation("轮询新消息")
    public ApiResult<List<ChatMessageVO>> pollNewMessages(
            @PathVariable Long taskId,
            @RequestParam Long lastId) {
        List<ChatMessageVO> newMessages = chatService.pollNewMessages(taskId, lastId);
        return ApiResult.success(newMessages);
    }
    
    @DeleteMapping("/delete/{messageId}")
    @ApiOperation("删除消息")
    public ApiResult<String> deleteMessage(
            @RequestHeader("Authorization") String token,
            @PathVariable Long messageId) {
        Long userId = jwtUtils.getUserIdFromToken(jwtUtils.extractToken(token));
        chatService.deleteMessage(messageId, userId);
        return ApiResult.success("删除成功");
    }
    
    @GetMapping("/detail/{messageId}")
    @ApiOperation("获取消息详情")
    public ApiResult<ChatMessageVO> getMessageDetail(@PathVariable Long messageId) {
        ChatMessageVO message = chatService.getMessageDetail(messageId);
        return ApiResult.success(message);
    }
}