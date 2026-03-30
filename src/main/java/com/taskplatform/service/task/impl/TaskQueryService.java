package com.taskplatform.service.task.impl;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.taskplatform.entity.Task;
import com.taskplatform.entity.TaskParticipant;
import com.taskplatform.entity.User;
import com.taskplatform.exception.BusinessException;
import com.taskplatform.mapper.TaskMapper;
import com.taskplatform.mapper.TaskParticipantMapper;
import com.taskplatform.mapper.UserMapper;
import com.taskplatform.service.DictService;
import com.taskplatform.service.task.assembler.TaskAssembler;
import com.taskplatform.util.DistanceUtil;
import com.taskplatform.util.TaskStatusUtil;
import com.taskplatform.vo.TaskDetailVO;
import com.taskplatform.vo.TaskParticipantInfoVO;
import com.taskplatform.vo.TaskVO;

import lombok.RequiredArgsConstructor;

/**
 * 任务查询服务
 * 职责：处理所有查询相关的业务逻辑
 */
@Service
@RequiredArgsConstructor
public class TaskQueryService {
    
    private final TaskMapper taskMapper;
    private final TaskAssembler taskAssembler;
    private final TaskParticipantMapper taskParticipantMapper;
    private final UserMapper userMapper;
    private final DictService dictService;
    
    /**
     * 分页查询任务列表
     * 
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param longitude 经度（可选，与纬度一起提供时按距离排序）
     * @param latitude 纬度（可选，与经度一起提供时按距离排序）
     * @param province 省份（可选，与城市、区县一起提供时按区域筛选）
     * @param city 城市（可选，与省份、区县一起提供时按区域筛选）
     * @param district 区县（可选，与省份、城市一起提供时按区域筛选）
     * @param status 任务状态（可选）
     * @return 分页任务列表
     */
    public Page<TaskVO> getTaskList(Integer pageNum, Integer pageSize, 
                                     Double longitude, Double latitude,
                                     String province, String city, String district,
                                     Integer status) {
        
        validateQueryParams(longitude, latitude, province, city, district);
        
        Page<Task> page = new Page<>(pageNum, pageSize);
        Page<Task> taskPage = taskMapper.selectTaskList(
            page, longitude, latitude, province, city, district, status);
        
        return convertToVOPage(taskPage, task -> {
            TaskVO vo = taskAssembler.toVO(task);
            setDistance(vo, task, longitude, latitude);
            return vo;
        });
    }
    
    /**
     * 查询附近任务
     * 
     * @param longitude 经度
     * @param latitude 纬度
     * @param radius 半径（公里）
     * @param status 任务状态（可选）
     * @return 附近任务列表
     */
    public List<TaskVO> getNearbyTasks(Double longitude, Double latitude, 
                                        Double radius, Integer status) {
        if (longitude == null || latitude == null) {
            throw new BusinessException("经纬度不能为空");
        }
        if (radius == null || radius <= 0) {
            radius = 5.0; // 默认5公里
        }
        
        List<Task> tasks = taskMapper.selectNearbyTasks(
            longitude, latitude, radius, status, 100);
        
        return tasks.stream()
                .map(task -> {
                    TaskVO vo = taskAssembler.toVO(task);
                    vo.setDistance(calculateDistance(task, longitude, latitude));
                    return vo;
                })
                .collect(Collectors.toList());
    }
    
    /**
     * 分页查询用户参与的任务
     * 
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param userId 用户ID
     * @param participateType 参与类型：publish-我发布的，join-我加入的，null-全部
     * @return 分页任务列表
     */
    public Page<TaskVO> getUserParticipatedTasks(Integer pageNum, Integer pageSize,
                                                  Long userId, String participateType) {
        validateParticipateType(participateType);
        
        Page<Task> page = new Page<>(pageNum, pageSize);
        Page<Task> taskPage = taskMapper.selectUserParticipatedTasks(page, userId, participateType);
        
        return convertToVOPage(taskPage, task -> {
            TaskVO vo = taskAssembler.toVO(task);
            setParticipateType(vo, task, userId);
            return vo;
        });
    }
    
    /**
     * 获取任务详情（基本版）
     * 
     * @param taskId 任务ID
     * @return 任务详情
     */
    public TaskVO getTaskDetail(Long taskId) {
        Task task = getTaskOrThrow(taskId);
        
        // 增加浏览次数
        task.setViewCount(task.getViewCount() == null ? 1 : task.getViewCount() + 1);
        taskMapper.updateById(task);
        
        return taskAssembler.toVO(task);
    }
    
    /**
     * 获取任务详情（增强版，包含参与者信息）
     * 
     * @param taskId 任务ID
     * @return 任务详情（含参与者信息）
     */
    public TaskDetailVO getTaskDetailEnhanced(Long taskId) {
        Task task = getTaskOrThrow(taskId);
        
        // 增加浏览次数
        task.setViewCount(task.getViewCount() == null ? 1 : task.getViewCount() + 1);
        taskMapper.updateById(task);
        
        // 转换为详情VO
        TaskDetailVO detailVO = new TaskDetailVO();
        BeanUtils.copyProperties(task, detailVO);
        
        // 设置任务类型名称
        if (task.getTaskType() != null) {
            String typeName = dictService.getDictLabel("task_type", task.getTaskType());
            detailVO.setTaskTypeName(typeName != null ? typeName : task.getTaskType());
        }
        
        // 使用工具类获取任务状态描述
        String statusDesc = TaskStatusUtil.getFullStatusDesc(
            task.getStatus(), 
            task.getCurrentParticipants(), 
            task.getMaxParticipants()
        );
        detailVO.setStatusDesc(statusDesc);
        detailVO.setNeedParticipants(task.getNeedParticipants());
        
        // 设置发布者信息
        setPublisherInfo(detailVO, task);
        
        // 设置接受者信息
        setReceiverInfo(detailVO, task);
        
        // 设置图片列表
        if (StringUtils.hasText(task.getPhotos())) {
            detailVO.setPhotoList(Arrays.asList(task.getPhotos().split(",")));
        }
        
        // 获取所有参与者信息
        detailVO.setParticipants(getTaskParticipants(taskId));
        
        return detailVO;
    }
    
    /**
     * 查询用户指定时间段的任务
     * 
     * @param userId 用户ID
     * @param startTime 开始时间
     * @return 任务列表
     */
    public List<TaskVO> getUserTasksByTime(Long userId, LocalDateTime startTime) {
        if (userId == null || startTime == null) {
            throw new BusinessException("用户ID和开始时间不能为空");
        }
        
        List<Task> tasks = taskMapper.selectTimeConflictTasks(userId, startTime, null);
        return tasks.stream()
                .map(taskAssembler::toVO)
                .collect(Collectors.toList());
    }
    
    /**
     * 计算与任务的距离
     * 
     * @param taskId 任务ID
     * @param userLng 用户经度
     * @param userLat 用户纬度
     * @return 距离（公里）
     */
    public Double calculateDistanceToTask(Long taskId, Double userLng, Double userLat) {
        Task task = getTaskOrThrow(taskId);
        
        if (task.getLongitude() == null || task.getLatitude() == null) {
            return null; // 任务没有位置信息
        }
        
        return DistanceUtil.distance(
            userLat, userLng,
            task.getLatitude(), task.getLongitude(),
            "K" // 返回公里
        );
    }
    
    /**
     * 获取任务参与者列表（包含座位信息）
     * 
     * @param taskId 任务ID
     * @return 参与者信息列表
     */
    private List<TaskParticipantInfoVO> getTaskParticipants(Long taskId) {
        // 获取任务信息
        Task task = taskMapper.selectById(taskId);
        
        // 获取所有参与者（包含座位信息）
        List<TaskParticipant> participants = taskParticipantMapper.getParticipantsWithUserInfo(taskId);
        
        List<TaskParticipantInfoVO> result = new java.util.ArrayList<>();
        
        // 添加发布者（如果还没在参与者列表中）
        boolean publisherIncluded = false;
        for (TaskParticipant p : participants) {
            if (p.getUserId().equals(task.getPublisherId())) {
                publisherIncluded = true;
                break;
            }
        }
        
        // 如果发布者不在参与者列表中，手动添加（发布者默认北位）
        if (!publisherIncluded && task.getPublisherId() != null) {
            User publisher = userMapper.selectById(task.getPublisherId());
            if (publisher != null) {
                TaskParticipantInfoVO vo = createParticipantInfoVO(publisher, task);
                vo.setSeatPosition("north");
                vo.setSeatPositionDesc("北");
                vo.setSeatIndex(0);
                vo.setIsPublisher(true);
                vo.setJoinTime(task.getCreateTime() != null ? 
                    task.getCreateTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : null);
                result.add(vo);
            }
        }
        
        // 转换参与者信息
        for (TaskParticipant p : participants) {
            User user = userMapper.selectById(p.getUserId());
            if (user != null) {
                TaskParticipantInfoVO vo = createParticipantInfoVO(user, task);
                vo.setSeatPosition(p.getSeatPosition());
                vo.setSeatPositionDesc(getSeatChineseName(p.getSeatPosition()));
                vo.setSeatIndex(p.getSeatIndex());
                vo.setIsPublisher(user.getId().equals(task.getPublisherId()));
                vo.setJoinTime(p.getJoinTime() != null ? 
                    p.getJoinTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : null);
                result.add(vo);
            }
        }
        
        // 按座位索引排序
        result.sort((a, b) -> {
            if (a.getSeatIndex() == null) return 1;
            if (b.getSeatIndex() == null) return -1;
            return a.getSeatIndex().compareTo(b.getSeatIndex());
        });
        
        return result;
    }

    /**
     * 创建参与者信息VO
     */
    private TaskParticipantInfoVO createParticipantInfoVO(User user, Task task) {
        TaskParticipantInfoVO vo = new TaskParticipantInfoVO();
        vo.setUserId(user.getId());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setGender(user.getGender());
        
        // 设置性别描述
        if (user.getGender() != null) {
            switch (user.getGender()) {
                case 1: vo.setGenderDesc("男"); break;
                case 2: vo.setGenderDesc("女"); break;
                default: vo.setGenderDesc("未知");
            }
        }
        
        // 手机号脱敏
        if (user.getPhone() != null && user.getPhone().length() == 11) {
            String phone = user.getPhone();
            vo.setPhone(phone.substring(0, 3) + "****" + phone.substring(7));
        }
        
        return vo;
    }

    /**
     * 获取座位中文名称
     */
    private String getSeatChineseName(String seatPosition) {
        if (seatPosition == null) return null;
        switch (seatPosition) {
            case "north": return "北";
            case "south": return "南";
            case "west": return "西";
            case "east": return "东";
            default: return seatPosition;
        }
    }
    
    /**
     * 设置性别描述
     */
    private void setGenderDesc(TaskParticipantInfoVO vo, User user) {
        if (user.getGender() != null) {
            switch (user.getGender()) {
                case 1: vo.setGenderDesc("男"); break;
                case 2: vo.setGenderDesc("女"); break;
                default: vo.setGenderDesc("未知");
            }
        }
    }
    
    /**
     * 手机号脱敏
     */
    private void setPhoneMask(TaskParticipantInfoVO vo, User user) {
        if (user.getPhone() != null && user.getPhone().length() == 11) {
            String phone = user.getPhone();
            vo.setPhone(phone.substring(0, 3) + "****" + phone.substring(7));
        }
    }
    
    /**
     * 设置加入时间
     */
    private void setJoinTime(TaskParticipantInfoVO vo, Task task, Long taskId, Long userId) {
        if (!userId.equals(task.getPublisherId())) {
            // 参与者查询加入时间
            TaskParticipant participant = taskParticipantMapper.selectOne(
                new LambdaQueryWrapper<TaskParticipant>()
                    .eq(TaskParticipant::getTaskId, taskId)
                    .eq(TaskParticipant::getUserId, userId));
            if (participant != null && participant.getCreateTime() != null) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                vo.setJoinTime(participant.getCreateTime().format(formatter));
            }
        } else {
            // 发布者加入时间就是任务创建时间
            if (task.getCreateTime() != null) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                vo.setJoinTime(task.getCreateTime().format(formatter));
            }
        }
    }
    
    /**
     * 设置发布者信息
     */
    private void setPublisherInfo(TaskDetailVO vo, Task task) {
        if (task.getPublisherId() != null) {
            User publisher = userMapper.selectById(task.getPublisherId());
            if (publisher != null) {
                vo.setPublisherName(publisher.getNickname());
                vo.setPublisherAvatar(publisher.getAvatar());
                vo.setPublisherGender(publisher.getGender());
                
                // 发布者性别描述
                if (publisher.getGender() != null) {
                    switch (publisher.getGender()) {
                        case 1: vo.setPublisherGenderDesc("男"); break;
                        case 2: vo.setPublisherGenderDesc("女"); break;
                        default: vo.setPublisherGenderDesc("未知");
                    }
                }
                
                // 发布者手机号脱敏
                if (publisher.getPhone() != null && publisher.getPhone().length() == 11) {
                    String phone = publisher.getPhone();
                    vo.setPublisherPhone(phone.substring(0, 3) + "****" + phone.substring(7));
                }
            }
        }
    }
    
    /**
     * 设置接受者信息
     */
    private void setReceiverInfo(TaskDetailVO vo, Task task) {
        if (task.getReceiverId() != null) {
            User receiver = userMapper.selectById(task.getReceiverId());
            if (receiver != null) {
                vo.setReceiverName(receiver.getNickname());
                vo.setReceiverAvatar(receiver.getAvatar());
                vo.setReceiverGender(receiver.getGender());
                
                // 接受者性别描述
                if (receiver.getGender() != null) {
                    switch (receiver.getGender()) {
                        case 1: vo.setReceiverGenderDesc("男"); break;
                        case 2: vo.setReceiverGenderDesc("女"); break;
                        default: vo.setReceiverGenderDesc("未知");
                    }
                }
                
                // 接受者手机号脱敏
                if (receiver.getPhone() != null && receiver.getPhone().length() == 11) {
                    String phone = receiver.getPhone();
                    vo.setReceiverPhone(phone.substring(0, 3) + "****" + phone.substring(7));
                }
            }
        }
    }
    
    /**
     * 校验查询参数
     */
    private void validateQueryParams(Double longitude, Double latitude,
                                      String province, String city, String district) {
        if ((longitude == null && latitude != null) || (longitude != null && latitude == null)) {
            throw new BusinessException("经度和纬度必须同时提供或同时不提供");
        }
        
        int regionCount = 0;
        if (province != null) regionCount++;
        if (city != null) regionCount++;
        if (district != null) regionCount++;
        
        if (regionCount > 0 && regionCount < 3) {
            throw new BusinessException("省、市、县必须同时提供或同时不提供");
        }
    }
    
    /**
     * 校验参与类型
     */
    private void validateParticipateType(String participateType) {
        if (participateType != null && 
            !"publish".equals(participateType) && 
            !"join".equals(participateType)) {
            throw new BusinessException("参与类型不正确，应为：publish(我发布的) 或 join(我加入的)");
        }
    }
    
    /**
     * 获取任务或抛出异常
     */
    private Task getTaskOrThrow(Long taskId) {
        Task task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        return task;
    }
    
    /**
     * 设置距离
     */
    private void setDistance(TaskVO vo, Task task, Double longitude, Double latitude) {
        if (task.getDistance() != null) {
            vo.setDistance(task.getDistance());
        } else if (longitude != null && latitude != null && 
                   task.getLongitude() != null && task.getLatitude() != null) {
            double distance = DistanceUtil.distance(
                latitude, longitude,
                task.getLatitude(), task.getLongitude(),
                "K"
            );
            vo.setDistance(distance);
        }
    }
    
    /**
     * 计算距离
     */
    private Double calculateDistance(Task task, Double longitude, Double latitude) {
        if (task.getLongitude() == null || task.getLatitude() == null) {
            return null;
        }
        return DistanceUtil.distance(
            latitude, longitude,
            task.getLatitude(), task.getLongitude(),
            "K"
        );
    }
    
    /**
     * 设置参与类型
     */
    private void setParticipateType(TaskVO vo, Task task, Long userId) {
        if (task.getPublisherId().equals(userId)) {
            vo.setParticipateType("publish");
            vo.setParticipateTypeDesc("我发布的");
        } else {
            vo.setParticipateType("join");
            vo.setParticipateTypeDesc("我加入的");
        }
    }
    
    /**
     * 转换为分页VO
     */
    private <T> Page<TaskVO> convertToVOPage(Page<Task> taskPage, 
                                              Function<Task, TaskVO> converter) {
        Page<TaskVO> voPage = new Page<>();
        BeanUtils.copyProperties(taskPage, voPage, "records");
        
        List<TaskVO> voList = taskPage.getRecords().stream()
                .map(converter)
                .collect(Collectors.toList());
        voPage.setRecords(voList);
        
        return voPage;
    }
}