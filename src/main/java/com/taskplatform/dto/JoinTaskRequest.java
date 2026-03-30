package com.taskplatform.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 加入任务请求参数
 */
@Data
@ApiModel("加入任务请求参数")
public class JoinTaskRequest {
    
    /** 任务ID */
    @NotNull(message = "任务ID不能为空")
    @ApiModelProperty(value = "任务ID", required = true, example = "123")
    private Long taskId;
    
    /** 座位位置：north-北，south-南，west-西，east-东 */
    @NotNull(message = "座位位置不能为空")
    @ApiModelProperty(value = "座位位置：north-北，south-南，west-西，east-东", required = true, example = "east")
    private String seatPosition;
}