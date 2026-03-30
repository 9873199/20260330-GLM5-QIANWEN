package com.taskplatform.controller;

import java.util.List;
import java.util.Map;
import javax.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.taskplatform.common.api.ApiResult;
import com.taskplatform.dto.SysParamDTO;
import com.taskplatform.exception.BusinessException;
import com.taskplatform.service.SysParamService;
import com.taskplatform.util.JwtUtils;
import com.taskplatform.vo.SysParamVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;

@Api(tags = "参数管理")
@RestController
@RequestMapping("/param")
@RequiredArgsConstructor
public class SysParamController {

  private final SysParamService sysParamService;
  private final JwtUtils jwtUtils;

  @GetMapping("/list")
  @ApiOperation("分页查询参数列表")
  public ApiResult<Page<SysParamVO>> getParamList(@RequestParam(defaultValue = "1") Integer pageNum,
      @RequestParam(defaultValue = "10") Integer pageSize,
      @RequestParam(required = false) String paramKey,
      @RequestParam(required = false) Integer paramType) {
    Page<SysParamVO> page = sysParamService.getParamList(pageNum, pageSize, paramKey, paramType);
    return ApiResult.success(page);
  }

  @GetMapping("/{id}")
  @ApiOperation("查询参数详情")
  public ApiResult<SysParamVO> getParamDetail(@PathVariable Long id) {
    SysParamVO param = sysParamService.getParamDetail(id);
    return ApiResult.success(param);
  }

  @GetMapping("/value/{paramKey}")
  @ApiOperation("根据参数键获取参数值")
  public ApiResult<String> getParamValue(@PathVariable String paramKey) {
    String value = sysParamService.getParamValue(paramKey);
    return ApiResult.success(value);
  }

  @GetMapping("/all")
  @ApiOperation("获取所有参数")
  public ApiResult<Map<String, String>> getAllParams() {
    Map<String, String> params = sysParamService.getAllParams();
    return ApiResult.success(params);
  }

  @PostMapping("/create")
  @ApiOperation("新增参数")
  public ApiResult<SysParamVO> createParam(@RequestHeader("Authorization") String token,
      @Valid @RequestBody SysParamDTO paramDTO) {
    String operator = getOperator(token);
    SysParamVO param = sysParamService.createParam(paramDTO, operator);
    return ApiResult.success("创建成功", param);
  }

  @PutMapping("/update/{id}")
  @ApiOperation("更新参数")
  public ApiResult<SysParamVO> updateParam(@RequestHeader("Authorization") String token,
      @PathVariable Long id, @Valid @RequestBody SysParamDTO paramDTO) {
    String operator = getOperator(token);
    SysParamVO param = sysParamService.updateParam(id, paramDTO, operator);
    return ApiResult.success("更新成功", param);
  }

  @PatchMapping("/value/{paramKey}")
  @ApiOperation("更新参数值")
  public ApiResult<String> updateParamValue(@RequestHeader("Authorization") String token,
      @PathVariable String paramKey, @RequestParam String paramValue) {
    String operator = getOperator(token);
    sysParamService.updateParamValue(paramKey, paramValue, operator);
    return ApiResult.success("更新成功");
  }

  @DeleteMapping("/delete/{id}")
  @ApiOperation("删除参数")
  public ApiResult<String> deleteParam(@RequestHeader("Authorization") String token,
      @PathVariable Long id) {
    sysParamService.deleteParam(id);
    return ApiResult.success("删除成功");
  }

  @DeleteMapping("/batch-delete")
  @ApiOperation("批量删除参数")
  public ApiResult<String> batchDeleteParams(@RequestHeader("Authorization") String token,
      @RequestBody List<Long> ids) {
    sysParamService.batchDeleteParams(ids);
    return ApiResult.success("批量删除成功");
  }

  @PostMapping("/refresh-cache")
  @ApiOperation("刷新参数缓存")
  public ApiResult<String> refreshCache() {
    sysParamService.refreshCache();
    return ApiResult.success("缓存刷新成功");
  }

  // 在 SysParamController 中添加
  @PatchMapping("/jwt/expiration")
  @ApiOperation("修改Token有效期")
  @PreAuthorize("hasRole('ADMIN')")
  public ApiResult<String> updateJwtExpiration(@RequestParam Long expirationSeconds) {
    if (expirationSeconds < 60) {
      throw new BusinessException("Token有效期不能小于60秒");
    }
    sysParamService.updateParamValue("jwt.expiration", String.valueOf(expirationSeconds), "system");
    return ApiResult.success("Token有效期已更新为: " + expirationSeconds + " 秒");
  }

  /**
   * 从token获取操作人
   */
  private String getOperator(String token) {
    try {
      String realToken = jwtUtils.extractToken(token);
      Long userId = jwtUtils.getUserIdFromToken(realToken);
      return String.valueOf(userId);
    } catch (Exception e) {
      return "system";
    }
  }
}
