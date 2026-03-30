package com.taskplatform.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.taskplatform.dto.DictDataDTO;
import com.taskplatform.dto.DictTypeDTO;
import com.taskplatform.vo.DictDataVO;
import com.taskplatform.vo.DictOptionVO;
import com.taskplatform.vo.DictTypeVO;

import java.util.List;
import java.util.Map;

public interface DictService {

  // ========== 字典类型管理 ==========

  /**
   * 分页查询字典类型列表
   */
  Page<DictTypeVO> getDictTypeList(Integer pageNum, Integer pageSize, String dictType,
      String dictName);

  /**
   * 查询字典类型详情
   */
  DictTypeVO getDictTypeDetail(Long id);

  /**
   * 根据类型编码查询字典类型
   */
  DictTypeVO getDictTypeByCode(String dictType);

  /**
   * 新增字典类型
   */
  DictTypeVO createDictType(DictTypeDTO dictTypeDTO, String operator);

  /**
   * 更新字典类型
   */
  DictTypeVO updateDictType(Long id, DictTypeDTO dictTypeDTO, String operator);

  /**
   * 删除字典类型
   */
  void deleteDictType(Long id);

  // ========== 字典数据管理 ==========

  /**
   * 分页查询字典数据列表
   */
  Page<DictDataVO> getDictDataList(Integer pageNum, Integer pageSize, String dictType,
      String dictLabel);

  /**
   * 查询字典数据详情
   */
  DictDataVO getDictDataDetail(Long id);

  /**
   * 根据字典类型查询字典数据列表
   */
  List<DictDataVO> getDictDataByType(String dictType);

  /**
   * 根据字典类型查询下拉选项
   */
  List<DictOptionVO> getDictOptions(String dictType);

  /**
   * 获取所有字典数据（按类型分组）
   */
  Map<String, List<DictDataVO>> getAllDictData();

  /**
   * 根据字典类型和值获取标签
   */
  String getDictLabel(String dictType, String dictValue);

  /**
   * 根据字典类型和标签获取值
   */
  String getDictValue(String dictType, String dictLabel);

  /**
   * 新增字典数据
   */
  DictDataVO createDictData(DictDataDTO dictDataDTO, String operator);

  /**
   * 更新字典数据
   */
  DictDataVO updateDictData(Long id, DictDataDTO dictDataDTO, String operator);

  /**
   * 删除字典数据
   */
  void deleteDictData(Long id);

  /**
   * 批量删除字典数据
   */
  void batchDeleteDictData(List<Long> ids);

  // ========== 缓存管理 ==========

  /**
   * 刷新字典缓存
   */
  void refreshCache();

  /**
   * 初始化加载字典到缓存
   */
  void initCache();
}
