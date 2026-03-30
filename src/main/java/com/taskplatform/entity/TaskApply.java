package com.taskplatform.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("task_apply")
public class TaskApply {
	@TableId(type = IdType.AUTO)
	private Long id;
	private Long taskId;
	private Long userId;
	private Integer status;
	@TableField(fill = FieldFill.INSERT)
	private LocalDateTime createTime;
}
