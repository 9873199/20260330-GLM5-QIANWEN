package com.taskplatform.controller;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.taskplatform.common.api.ApiResult;
import com.taskplatform.service.MessageService;
import com.taskplatform.util.JwtUtils;
import com.taskplatform.vo.SystemMessageVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;

@Api(tags = "消息管理")
@RestController
@RequestMapping("/message")
@RequiredArgsConstructor
public class MessageController {
    
    private final MessageService messageService;
    private final JwtUtils jwtUtils;
    
    @GetMapping("/unread")
    @ApiOperation("获取未读消息")
    public ApiResult<List<SystemMessageVO>> getUnreadMessages(
            @RequestHeader("Authorization") String token) {
        Long userId = jwtUtils.getUserIdFromToken(jwtUtils.extractToken(token));
        List<SystemMessageVO> messages = messageService.getUnreadMessages(userId);
        return ApiResult.success(messages);
    }
    
    @GetMapping("/unread/count")
    @ApiOperation("获取未读消息数量")
    public ApiResult<Integer> getUnreadCount(
            @RequestHeader("Authorization") String token) {
        Long userId = jwtUtils.getUserIdFromToken(jwtUtils.extractToken(token));
        int count = messageService.getUnreadCount(userId);
        return ApiResult.success(count);
    }
    
    @PutMapping("/read/{messageId}")
    @ApiOperation("标记消息为已读")
    public ApiResult<String> markAsRead(
            @RequestHeader("Authorization") String token,
            @PathVariable Long messageId) {
        Long userId = jwtUtils.getUserIdFromToken(jwtUtils.extractToken(token));
        messageService.markAsRead(messageId, userId);
        return ApiResult.success("已标记为已读");
    }
    
    @PutMapping("/read/all")
    @ApiOperation("标记所有消息为已读")
    public ApiResult<String> markAllAsRead(
            @RequestHeader("Authorization") String token) {
        Long userId = jwtUtils.getUserIdFromToken(jwtUtils.extractToken(token));
        messageService.markAllAsRead(userId);
        return ApiResult.success("全部已读");
    }
}