package com.taskplatform.controller;

import java.util.List;
import java.util.Map;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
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
import com.taskplatform.dto.DictDataDTO;
import com.taskplatform.dto.DictTypeDTO;
import com.taskplatform.service.DictService;
import com.taskplatform.util.JwtUtils;
import com.taskplatform.vo.DictDataVO;
import com.taskplatform.vo.DictOptionVO;
import com.taskplatform.vo.DictTypeVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;

@Api(tags = "字典管理")
@RestController
@RequestMapping("/dict")
@RequiredArgsConstructor
public class DictController {

  private final DictService dictService;
  private final JwtUtils jwtUtils;

  // ========== 字典类型管理接口 ==========

  @GetMapping("/type/list")
  @ApiOperation("分页查询字典类型列表")
  public ApiResult<Page<DictTypeVO>> getDictTypeList(
      @RequestParam(defaultValue = "1") Integer pageNum,
      @RequestParam(defaultValue = "10") Integer pageSize,
      @RequestParam(required = false) String dictType,
      @RequestParam(required = false) String dictName) {
    Page<DictTypeVO> page = dictService.getDictTypeList(pageNum, pageSize, dictType, dictName);
    return ApiResult.success(page);
  }

  @GetMapping("/type/{id}")
  @ApiOperation("查询字典类型详情")
  public ApiResult<DictTypeVO> getDictTypeDetail(@PathVariable Long id) {
    DictTypeVO dictType = dictService.getDictTypeDetail(id);
    return ApiResult.success(dictType);
  }

  @GetMapping("/type/code/{dictType}")
  @ApiOperation("根据类型编码查询字典类型")
  public ApiResult<DictTypeVO> getDictTypeByCode(@PathVariable String dictType) {
    DictTypeVO dictTypeVO = dictService.getDictTypeByCode(dictType);
    return ApiResult.success(dictTypeVO);
  }

  // ========== 字典数据查询接口（重点！） ==========

  @GetMapping("/data/all")
  @ApiOperation("获取所有字典数据（按类型分组）")
  public ApiResult<Map<String, List<DictDataVO>>> getAllDictData() {
    Map<String, List<DictDataVO>> dictData = dictService.getAllDictData();
    return ApiResult.success(dictData);
  }

  @GetMapping("/data/type/{dictType}")
  @ApiOperation("根据字典类型查询字典数据列表")
  public ApiResult<List<DictDataVO>> getDictDataByType(@PathVariable String dictType) {
    List<DictDataVO> list = dictService.getDictDataByType(dictType);
    return ApiResult.success(list);
  }

  @GetMapping("/data/options/{dictType}")
  @ApiOperation("根据字典类型查询下拉选项")
  public ApiResult<List<DictOptionVO>> getDictOptions(@PathVariable String dictType) {
    List<DictOptionVO> options = dictService.getDictOptions(dictType);
    return ApiResult.success(options);
  }

  @GetMapping("/data/label")
  @ApiOperation("根据字典类型和值获取标签")
  public ApiResult<String> getDictLabel(@RequestParam String dictType,
      @RequestParam String dictValue) {
    String label = dictService.getDictLabel(dictType, dictValue);
    return ApiResult.success(label);
  }

  @GetMapping("/data/value")
  @ApiOperation("根据字典类型和标签获取值")
  public ApiResult<String> getDictValue(@RequestParam String dictType,
      @RequestParam String dictLabel) {
    String value = dictService.getDictValue(dictType, dictLabel);
    return ApiResult.success(value);
  }

  @GetMapping("/data/list")
  @ApiOperation("分页查询字典数据列表")
  public ApiResult<Page<DictDataVO>> getDictDataList(
      @RequestParam(defaultValue = "1") Integer pageNum,
      @RequestParam(defaultValue = "10") Integer pageSize,
      @RequestParam(required = false) String dictType,
      @RequestParam(required = false) String dictLabel) {
    Page<DictDataVO> page = dictService.getDictDataList(pageNum, pageSize, dictType, dictLabel);
    return ApiResult.success(page);
  }

  @GetMapping("/data/{id}")
  @ApiOperation("查询字典数据详情")
  public ApiResult<DictDataVO> getDictDataDetail(@PathVariable Long id) {
    DictDataVO dictData = dictService.getDictDataDetail(id);
    return ApiResult.success(dictData);
  }

  // ========== 字典数据管理接口 ==========

  @PostMapping("/data/create")
  @ApiOperation("新增字典数据")
  public ApiResult<DictDataVO> createDictData(@RequestHeader("Authorization") String token,
      @Valid @RequestBody DictDataDTO dictDataDTO) {
    String operator = getOperator(token);
    DictDataVO dictData = dictService.createDictData(dictDataDTO, operator);
    return ApiResult.success("创建成功", dictData);
  }

  @PutMapping("/data/update/{id}")
  @ApiOperation("更新字典数据")
  public ApiResult<DictDataVO> updateDictData(@RequestHeader("Authorization") String token,
      @PathVariable Long id, @Valid @RequestBody DictDataDTO dictDataDTO) {
    String operator = getOperator(token);
    DictDataVO dictData = dictService.updateDictData(id, dictDataDTO, operator);
    return ApiResult.success("更新成功", dictData);
  }

  @DeleteMapping("/data/delete/{id}")
  @ApiOperation("删除字典数据")
  public ApiResult<String> deleteDictData(@RequestHeader("Authorization") String token,
      @PathVariable Long id) {
    dictService.deleteDictData(id);
    return ApiResult.success("删除成功");
  }

  @DeleteMapping("/data/batch-delete")
  @ApiOperation("批量删除字典数据")
  public ApiResult<String> batchDeleteDictData(@RequestHeader("Authorization") String token,
      @RequestBody List<Long> ids) {
    dictService.batchDeleteDictData(ids);
    return ApiResult.success("批量删除成功");
  }

  // ========== 字典类型管理接口（增删改）==========

  @PostMapping("/type/create")
  @ApiOperation("新增字典类型")
  public ApiResult<DictTypeVO> createDictType(@RequestHeader("Authorization") String token,
      @Valid @RequestBody DictTypeDTO dictTypeDTO) {
    String operator = getOperator(token);
    DictTypeVO dictType = dictService.createDictType(dictTypeDTO, operator);
    return ApiResult.success("创建成功", dictType);
  }

  @PutMapping("/type/update/{id}")
  @ApiOperation("更新字典类型")
  public ApiResult<DictTypeVO> updateDictType(@RequestHeader("Authorization") String token,
      @PathVariable Long id, @Valid @RequestBody DictTypeDTO dictTypeDTO) {
    String operator = getOperator(token);
    DictTypeVO dictType = dictService.updateDictType(id, dictTypeDTO, operator);
    return ApiResult.success("更新成功", dictType);
  }

  @DeleteMapping("/type/delete/{id}")
  @ApiOperation("删除字典类型")
  public ApiResult<String> deleteDictType(@RequestHeader("Authorization") String token,
      @PathVariable Long id) {
    dictService.deleteDictType(id);
    return ApiResult.success("删除成功");
  }

  // ========== 缓存管理接口 ==========

  @PostMapping("/cache/refresh")
  @ApiOperation("刷新字典缓存")
  public ApiResult<String> refreshCache() {
    dictService.refreshCache();
    return ApiResult.success("缓存刷新成功");
  }

  // ========== 公共方法 ==========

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
