package com.taskplatform.service.task.assembler;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.taskplatform.entity.Task;
import com.taskplatform.entity.User;
import com.taskplatform.mapper.UserMapper;
import com.taskplatform.service.DictService;
import com.taskplatform.util.TaskStatusUtil;
import com.taskplatform.vo.TaskDetailVO;
import com.taskplatform.vo.TaskParticipantInfoVO;
import com.taskplatform.vo.TaskVO;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 任务对象转换器
 * 职责：处理Task实体与VO之间的转换逻辑
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TaskAssembler {
    
    private final UserMapper userMapper;
    private final DictService dictService;
    
    /**
     * 将Task实体转换为TaskVO
     */
    public TaskVO toVO(Task task) {
        if (task == null) {
            return null;
        }
        
        TaskVO vo = new TaskVO();
        BeanUtils.copyProperties(task, vo);
        
        // 设置任务类型名称
        setTaskTypeName(vo, task);
        
        // 设置发布者信息
        setPublisherInfo(vo, task);
        
        // 设置接受者信息
        setReceiverInfo(vo, task);
        
        // 使用工具类设置任务状态相关
        setTaskStatusInfo(vo, task);
        
        // 处理图片列表
        setPhotoList(vo, task);
        
        return vo;
    }
    
    /**
     * 将Task实体转换为TaskDetailVO
     */
    public TaskDetailVO toDetailVO(Task task, List<TaskParticipantInfoVO> participants) {
        if (task == null) {
            return null;
        }
        
        TaskDetailVO vo = new TaskDetailVO();
        BeanUtils.copyProperties(task, vo);
        
        // 设置任务类型名称
        setTaskTypeName(vo, task);
        
        // 设置发布者信息
        setPublisherInfo(vo, task);
        
        // 设置接受者信息
        setReceiverInfo(vo, task);
        
        // 使用工具类设置任务状态相关
        setTaskStatusInfo(vo, task);
        
        // 处理图片列表
        setPhotoList(vo, task);
        
        // 设置参与者列表
        vo.setParticipants(participants);
        
        return vo;
    }
    
    /**
     * 设置任务类型名称
     */
    private void setTaskTypeName(Object vo, Task task) {
        if (task.getTaskType() == null) {
            return;
        }
        
        try {
            String typeName = dictService.getDictLabel("task_type", task.getTaskType());
            if (vo instanceof TaskVO) {
                ((TaskVO) vo).setTaskTypeName(typeName != null ? typeName : task.getTaskType());
            } else if (vo instanceof TaskDetailVO) {
                ((TaskDetailVO) vo).setTaskTypeName(typeName != null ? typeName : task.getTaskType());
            }
        } catch (Exception e) {
            log.error("获取任务类型名称失败", e);
        }
    }
    
    /**
     * 设置任务状态相关（使用工具类）
     */
    private void setTaskStatusInfo(Object vo, Task task) {
        // 基础状态码
        if (vo instanceof TaskVO) {
            ((TaskVO) vo).setStatus(task.getStatus());
        } else if (vo instanceof TaskDetailVO) {
            ((TaskDetailVO) vo).setStatus(task.getStatus());
        }
        
        // 基础状态描述
        String statusDesc = TaskStatusUtil.getStatusDesc(task.getStatus());
        if (vo instanceof TaskVO) {
            ((TaskVO) vo).setStatusDesc(statusDesc);
        } else if (vo instanceof TaskDetailVO) {
            ((TaskDetailVO) vo).setStatusDesc(statusDesc);
        }
        
        // 时间状态码
        String timeStatusCode = TaskStatusUtil.getTimeStatusCode(task.getStartTime(), task.getEndTime());
        if (vo instanceof TaskVO) {
            ((TaskVO) vo).setTimeStatus(timeStatusCode);
        } else if (vo instanceof TaskDetailVO) {
            ((TaskDetailVO) vo).setTimeStatus(timeStatusCode);
        }
        
        // 时间状态描述
        String timeStatusDesc = TaskStatusUtil.getTimeStatusDesc(task.getStartTime(), task.getEndTime());
        if (vo instanceof TaskVO) {
            ((TaskVO) vo).setTimeStatusDesc(timeStatusDesc);
        } else if (vo instanceof TaskDetailVO) {
            ((TaskDetailVO) vo).setTimeStatusDesc(timeStatusDesc);
        }
        
        // 综合显示状态
        String displayStatus = TaskStatusUtil.getDisplayStatus(
            task.getStatus(), 
            task.getStartTime(), 
            task.getEndTime(), 
            task.getCurrentParticipants(), 
            task.getMaxParticipants(),
            task.getIsLocked()
        );
        if (vo instanceof TaskVO) {
            ((TaskVO) vo).setDisplayStatus(displayStatus);
        } else if (vo instanceof TaskDetailVO) {
            ((TaskDetailVO) vo).setDisplayStatus(displayStatus);
        }
        
        // 还差几人
        Integer needParticipants = task.getNeedParticipants();
        if (vo instanceof TaskVO) {
            ((TaskVO) vo).setNeedParticipants(needParticipants);
        } else if (vo instanceof TaskDetailVO) {
            ((TaskDetailVO) vo).setNeedParticipants(needParticipants);
        }
        
        // 是否锁定
        if (vo instanceof TaskDetailVO) {
            ((TaskDetailVO) vo).setIsLocked(task.getIsLocked());
        }
    }
    
    /**
     * 设置发布者信息
     */
    private void setPublisherInfo(Object vo, Task task) {
        if (task.getPublisherId() != null) {
            User publisher = userMapper.selectById(task.getPublisherId());
            if (publisher != null) {
                if (vo instanceof TaskVO) {
                    ((TaskVO) vo).setPublisherName(publisher.getNickname());
                    ((TaskVO) vo).setPublisherAvatar(publisher.getAvatar());
                } else if (vo instanceof TaskDetailVO) {
                    ((TaskDetailVO) vo).setPublisherName(publisher.getNickname());
                    ((TaskDetailVO) vo).setPublisherAvatar(publisher.getAvatar());
                    ((TaskDetailVO) vo).setPublisherGender(publisher.getGender());
                    
                    // 发布者性别描述
                    if (publisher.getGender() != null) {
                        switch (publisher.getGender()) {
                            case 1: ((TaskDetailVO) vo).setPublisherGenderDesc("男"); break;
                            case 2: ((TaskDetailVO) vo).setPublisherGenderDesc("女"); break;
                            default: ((TaskDetailVO) vo).setPublisherGenderDesc("未知");
                        }
                    }
                    
                    // 发布者手机号脱敏
                    if (publisher.getPhone() != null && publisher.getPhone().length() == 11) {
                        String phone = publisher.getPhone();
                        ((TaskDetailVO) vo).setPublisherPhone(phone.substring(0, 3) + "****" + phone.substring(7));
                    }
                }
            }
        }
    }
    
    /**
     * 设置接受者信息
     */
    private void setReceiverInfo(Object vo, Task task) {
        if (task.getReceiverId() != null) {
            User receiver = userMapper.selectById(task.getReceiverId());
            if (receiver != null) {
                if (vo instanceof TaskVO) {
                    ((TaskVO) vo).setReceiverName(receiver.getNickname());
                    ((TaskVO) vo).setReceiverAvatar(receiver.getAvatar());
                } else if (vo instanceof TaskDetailVO) {
                    ((TaskDetailVO) vo).setReceiverName(receiver.getNickname());
                    ((TaskDetailVO) vo).setReceiverAvatar(receiver.getAvatar());
                    ((TaskDetailVO) vo).setReceiverGender(receiver.getGender());
                    
                    // 接受者性别描述
                    if (receiver.getGender() != null) {
                        switch (receiver.getGender()) {
                            case 1: ((TaskDetailVO) vo).setReceiverGenderDesc("男"); break;
                            case 2: ((TaskDetailVO) vo).setReceiverGenderDesc("女"); break;
                            default: ((TaskDetailVO) vo).setReceiverGenderDesc("未知");
                        }
                    }
                    
                    // 接受者手机号脱敏
                    if (receiver.getPhone() != null && receiver.getPhone().length() == 11) {
                        String phone = receiver.getPhone();
                        ((TaskDetailVO) vo).setReceiverPhone(phone.substring(0, 3) + "****" + phone.substring(7));
                    }
                }
            }
        }
    }
    
    /**
     * 处理图片列表
     */
    private void setPhotoList(Object vo, Task task) {
        if (StringUtils.hasText(task.getPhotos())) {
            String[] photoArray = task.getPhotos().split(",");
            if (vo instanceof TaskVO) {
                ((TaskVO) vo).setPhotos(Arrays.toString(photoArray));
            } else if (vo instanceof TaskDetailVO) {
                ((TaskDetailVO) vo).setPhotoList(Arrays.asList(photoArray));
            }
        }
    }
}