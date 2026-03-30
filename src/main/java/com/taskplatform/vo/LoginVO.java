package com.taskplatform.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@ApiModel("登录返回信息")
public class LoginVO {

  @ApiModelProperty("用户ID")
  private Long userId;

  @ApiModelProperty("手机号")
  private String phone;

  @ApiModelProperty("昵称")
  private String nickname;

  @ApiModelProperty("头像")
  private String avatar;

  @ApiModelProperty("Token")
  private String token;

  @ApiModelProperty("Token过期时间(毫秒)")
  private Long expireTime;
}
