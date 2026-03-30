package com.taskplatform.controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.taskplatform.common.api.ApiResult;
import com.taskplatform.dto.CreateTaskRequest;
import com.taskplatform.dto.JoinTaskRequest;
import com.taskplatform.exception.BusinessException;
import com.taskplatform.service.task.TaskService; // 注意包路径已变
import com.taskplatform.util.JwtUtils;
import com.taskplatform.vo.TaskDetailVO;
import com.taskplatform.vo.TaskVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 任务控制器
 */
@Slf4j @Api(tags = "任务管理") @RestController @RequestMapping("/task") @RequiredArgsConstructor
public class TaskController
{

    private final TaskService taskService; // 使用重构后的 TaskService
    private final JwtUtils jwtUtils;

    /**
     * 发布任务
     */
    @PostMapping("/create") @ApiOperation("发布任务")
    public ApiResult<TaskVO> createTask(@RequestHeader("Authorization") String token,
            @Valid @RequestBody CreateTaskRequest request)
    {
        Long userId = jwtUtils.getUserIdFromToken(jwtUtils.extractToken(token));
        log.info("用户 {} 发布任务", userId);
        TaskVO taskVO = taskService.createTask(userId, request);
        return ApiResult.success("发布成功", taskVO);
    }

    /**
     * 分页查询任务列表
     */
    @GetMapping("/list") @ApiOperation("分页查询任务列表")
    public ApiResult<Page<TaskVO>> getTaskList(@RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize, @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) Double latitude, @RequestParam(required = false) String province,
            @RequestParam(required = false) String city, @RequestParam(required = false) String district,
            @RequestParam(required = false) Integer status)
    {

        Page<TaskVO> page = taskService.getTaskList(pageNum, pageSize, longitude, latitude, province, city, district,
                status);

        return ApiResult.success(page);
    }

    /**
     * 获取附近任务
     */
    @GetMapping("/nearby") @ApiOperation("获取附近任务")
    public ApiResult<List<TaskVO>> getNearbyTasks(@RequestParam Double longitude, @RequestParam Double latitude,
            @RequestParam(defaultValue = "5") Double radius, @RequestParam(required = false) Integer status)
    {

        List<TaskVO> tasks = taskService.getNearbyTasks(longitude, latitude, radius, status);
        return ApiResult.success(tasks);
    }

    /**
     * 分页查询我参与的所有任务
     */
    @GetMapping("/my-participated") @ApiOperation("分页查询我参与的所有任务")
    public ApiResult<Page<TaskVO>> getMyParticipatedTasks(@RequestHeader("Authorization") String token,
            @RequestParam(defaultValue = "1") Integer pageNum, @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String participateType)
    {

        Long userId = jwtUtils.getUserIdFromToken(jwtUtils.extractToken(token));
        Page<TaskVO> page = taskService.getUserParticipatedTasks(pageNum, pageSize, userId, participateType);
        return ApiResult.success(page);
    }

    /**
     * 获取任务详情（包含参与者信息）
     * 
     * @param id 任务ID
     * @return 任务详情（含参与者信息）
     */
    @GetMapping("/{id}") @ApiOperation("获取任务详情（包含参与者信息）")
    public ApiResult<TaskDetailVO> getTaskDetail(@PathVariable Long id)
    {
        TaskDetailVO taskDetail = taskService.getTaskDetailEnhanced(id);
        return ApiResult.success(taskDetail);
    }

    /**
     * 申请加入任务（带座位选择）
     * 
     * @param token 用户token
     * @param request 加入任务请求
     * @return 操作结果
     */
    @PostMapping("/applyTask") @ApiOperation("申请加入任务（带座位选择）")
    public ApiResult<String> applyTaskWithSeat(@RequestHeader("Authorization") String token,
            @Valid @RequestBody JoinTaskRequest request)
    {
        Long userId = jwtUtils.getUserIdFromToken(jwtUtils.extractToken(token));
        taskService.applyTaskWithSeat(userId, request);
        return ApiResult.success("申请成功");
    }

    /**
     * 接受申请
     */
    @PostMapping("/accept/{taskId}/{applicantId}") @ApiOperation("接受申请")
    public ApiResult<String> acceptApplication(@RequestHeader("Authorization") String token, @PathVariable Long taskId,
            @PathVariable Long applicantId)
    {
        Long publisherId = jwtUtils.getUserIdFromToken(jwtUtils.extractToken(token));
        taskService.acceptApplication(taskId, applicantId, publisherId);
        return ApiResult.success("已接受申请");
    }

    /**
     * 完成任务
     */
    @PostMapping("/complete/{taskId}") @ApiOperation("完成任务")
    public ApiResult<String> completeTask(@RequestHeader("Authorization") String token, @PathVariable Long taskId)
    {
        Long userId = jwtUtils.getUserIdFromToken(jwtUtils.extractToken(token));
        taskService.completeTask(taskId, userId);
        return ApiResult.success("任务已完成");
    }

    /**
     * 取消任务
     */
    @PostMapping("/cancel/{taskId}") @ApiOperation("取消任务")
    public ApiResult<String> cancelTask(@RequestHeader("Authorization") String token, @PathVariable Long taskId)
    {
        Long userId = jwtUtils.getUserIdFromToken(jwtUtils.extractToken(token));
        taskService.cancelTask(taskId, userId);
        return ApiResult.success("任务已取消");
    }

    /**
     * 计算与任务的距离
     */
    @GetMapping("/distance/{taskId}") @ApiOperation("计算与任务的距离")
    public ApiResult<Double> calculateDistance(@PathVariable Long taskId, @RequestParam Double longitude,
            @RequestParam Double latitude)
    {

        Double distance = taskService.calculateDistanceToTask(taskId, longitude, latitude);
        return ApiResult.success(distance);
    }

    /**
     * 校验指定时间是否有任务冲突
     */
    @GetMapping("/check-time-conflict") @ApiOperation("校验指定时间是否有任务冲突")
    public ApiResult<Boolean> checkTimeConflict(@RequestHeader("Authorization") String token,
            @RequestParam String startTime)
    {

        jwtUtils.getUserIdFromToken(jwtUtils.extractToken(token));

        // 这里需要调用 TaskQueryService 或添加相应方法
        // 暂时返回 true，需要时再实现
        return ApiResult.success(true);
    }

    /**
     * 查询用户指定时间段的任务
     */
    @GetMapping("/user-tasks-by-time") @ApiOperation("查询用户指定时间段的任务")
    public ApiResult<List<TaskVO>> getUserTasksByTime(@RequestHeader("Authorization") String token,
            @RequestParam String startTime)
    {

        Long userId = jwtUtils.getUserIdFromToken(jwtUtils.extractToken(token));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        LocalDateTime time;
        try
        {
            time = LocalDateTime.parse(startTime, formatter);
        } catch (DateTimeParseException e)
        {
            throw new BusinessException("时间格式不正确，请使用 yyyy-MM-dd HH:mm 格式");
        }

        // 这里需要实现 getUserTasksByTime 方法
        // 可以调用 TaskQueryService 中的方法
        List<TaskVO> tasks = taskService.getUserTasksByTime(userId, time);
        return ApiResult.success(tasks);
    }

    /**
     * 参与者退出任务
     * 
     * @param token 用户token
     * @param taskId 任务ID
     * @return 操作结果
     */
    @PostMapping("/quit/{taskId}") @ApiOperation("参与者退出任务（仅在任务未组队完成前可退出）")
    public ApiResult<String> quitTask(@RequestHeader("Authorization") String token, @PathVariable Long taskId)
    {
        Long userId = jwtUtils.getUserIdFromToken(jwtUtils.extractToken(token));
        taskService.quitTask(userId, taskId);
        return ApiResult.success("退出成功");
    }
}