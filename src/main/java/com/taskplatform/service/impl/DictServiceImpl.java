package com.taskplatform.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.taskplatform.common.constant.RedisConstants;
import com.taskplatform.dto.DictDataDTO;
import com.taskplatform.dto.DictTypeDTO;
import com.taskplatform.entity.DictData;
import com.taskplatform.entity.DictType;
import com.taskplatform.exception.BusinessException;
import com.taskplatform.mapper.DictDataMapper;
import com.taskplatform.mapper.DictTypeMapper;
import com.taskplatform.service.DictService;
import com.taskplatform.util.RedisUtils;
import com.taskplatform.vo.DictDataVO;
import com.taskplatform.vo.DictOptionVO;
import com.taskplatform.vo.DictTypeVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DictServiceImpl implements DictService {
    
    private final DictTypeMapper dictTypeMapper;
    private final DictDataMapper dictDataMapper;
    private final RedisUtils redisUtils;
    
    // 本地内存缓存（作为备用）
    private final Map<String, List<DictData>> dictCache = new ConcurrentHashMap<>();
    private final Map<String, DictType> dictTypeCache = new ConcurrentHashMap<>();
    
    // 是否使用Redis的标志
    private boolean useRedis = false;
    
    @PostConstruct
    public void init() {
        // 检查Redis是否可用
        if (redisUtils != null) {
            try {
                redisUtils.set("test:dict", "test", 10);
                redisUtils.delete("test:dict");
                useRedis = true;
                log.info("✅ Redis连接成功，使用Redis作为字典缓存");
            } catch (Exception e) {
                log.warn("❌ Redis连接失败，使用本地内存作为字典缓存: {}", e.getMessage());
            }
        } else {
            log.info("❌ Redis未配置，使用本地内存作为字典缓存");
        }
        
        // 初始化缓存
        initCache();
    }
    
    @Override
    public void initCache() {
        log.info("开始初始化字典缓存...");
        try {
            // 查询所有启用的字典数据
            List<DictData> dictDataList = dictDataMapper.selectAllEnabled();
            
            // 按字典类型分组
            Map<String, List<DictData>> groupedDict = dictDataList.stream()
                    .collect(Collectors.groupingBy(DictData::getDictType));
            
            // 查询所有字典类型
            List<DictType> dictTypeList = dictTypeMapper.selectAllEnabled();
            Map<String, DictType> typeMap = dictTypeList.stream()
                    .collect(Collectors.toMap(DictType::getDictType, type -> type, (v1, v2) -> v2));
            
            if (useRedis) {
                // 使用Redis缓存
                String dictDataKey = RedisConstants.DICT_DATA_KEY;
                String dictTypeKey = RedisConstants.DICT_TYPE_KEY;
                
                redisUtils.set(dictDataKey, JSON.toJSONString(groupedDict));
                redisUtils.set(dictTypeKey, JSON.toJSONString(typeMap));
                
                log.info("✅ 字典数据已加载到Redis，共{}个类型，{}条数据", 
                        groupedDict.size(), dictDataList.size());
            } else {
                // 使用本地内存缓存
                dictCache.clear();
                dictCache.putAll(groupedDict);
                dictTypeCache.clear();
                dictTypeCache.putAll(typeMap);
                
                log.info("✅ 字典数据已加载到本地内存，共{}个类型，{}条数据", 
                        dictCache.size(), dictDataList.size());
            }
        } catch (Exception e) {
            log.error("❌ 初始化字典缓存失败", e);
        }
    }
    
    // ========== 字典类型管理实现 ==========
    
    @Override
    public Page<DictTypeVO> getDictTypeList(Integer pageNum, Integer pageSize, String dictType, String dictName) {
        Page<DictType> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<DictType> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(dictType)) {
            wrapper.like(DictType::getDictType, dictType);
        }
        if (StringUtils.hasText(dictName)) {
            wrapper.like(DictType::getDictName, dictName);
        }
        wrapper.orderByAsc(DictType::getSort);
        
        Page<DictType> typePage = dictTypeMapper.selectPage(page, wrapper);
        
        Page<DictTypeVO> voPage = new Page<>();
        BeanUtils.copyProperties(typePage, voPage, "records");
        
        List<DictTypeVO> voList = typePage.getRecords().stream()
                .map(this::convertToTypeVO)
                .collect(Collectors.toList());
        voPage.setRecords(voList);
        
        return voPage;
    }
    
    @Override
    public DictTypeVO getDictTypeDetail(Long id) {
        DictType dictType = dictTypeMapper.selectById(id);
        if (dictType == null) {
            throw new BusinessException("字典类型不存在");
        }
        return convertToTypeVO(dictType);
    }
    
    @Override
    public DictTypeVO getDictTypeByCode(String dictType) {
        DictType type = getDictTypeFromCache(dictType);
        
        if (type == null) {
            type = dictTypeMapper.selectByType(dictType);
        }
        
        if (type == null) {
            throw new BusinessException("字典类型不存在");
        }
        
        return convertToTypeVO(type);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public DictTypeVO createDictType(DictTypeDTO dictTypeDTO, String operator) {
        // 检查类型编码是否已存在
        DictType existType = dictTypeMapper.selectByType(dictTypeDTO.getDictType());
        if (existType != null) {
            throw new BusinessException("字典类型编码已存在");
        }
        
        DictType dictType = new DictType();
        BeanUtils.copyProperties(dictTypeDTO, dictType);
        dictType.setCreateBy(operator);
        dictType.setCreateTime(LocalDateTime.now());
        
        dictTypeMapper.insert(dictType);
        
        // 更新缓存
        updateTypeCache(dictType.getDictType(), dictType);
        
        return convertToTypeVO(dictType);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public DictTypeVO updateDictType(Long id, DictTypeDTO dictTypeDTO, String operator) {
        DictType dictType = dictTypeMapper.selectById(id);
        if (dictType == null) {
            throw new BusinessException("字典类型不存在");
        }
        
        // 如果修改了类型编码，检查是否冲突
        if (!dictType.getDictType().equals(dictTypeDTO.getDictType())) {
            DictType existType = dictTypeMapper.selectByType(dictTypeDTO.getDictType());
            if (existType != null && !existType.getId().equals(id)) {
                throw new BusinessException("字典类型编码已存在");
            }
        }
        
        // 保存旧值，用于缓存更新
        String oldType = dictType.getDictType();
        
        BeanUtils.copyProperties(dictTypeDTO, dictType);
        dictType.setUpdateBy(operator);
        dictType.setUpdateTime(LocalDateTime.now());
        
        dictTypeMapper.updateById(dictType);
        
        // 更新缓存
        if (!oldType.equals(dictType.getDictType())) {
            // 类型编码变了，需要处理关联的字典数据
            updateDictDataType(oldType, dictType.getDictType(), operator);
            removeTypeCache(oldType);
        }
        updateTypeCache(dictType.getDictType(), dictType);
        
        return convertToTypeVO(dictType);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDictType(Long id) {
        DictType dictType = dictTypeMapper.selectById(id);
        if (dictType == null) {
            throw new BusinessException("字典类型不存在");
        }
        
        // 系统内置类型不能删除
        if (dictType.getIsSystem() == 1) {
            throw new BusinessException("系统内置字典类型不能删除");
        }
        
        // 检查是否有字典数据
        Long dataCount = dictDataMapper.selectCount(new LambdaQueryWrapper<DictData>()
                .eq(DictData::getDictType, dictType.getDictType()));
        if (dataCount > 0) {
            throw new BusinessException("请先删除该类型下的字典数据");
        }
        
        dictTypeMapper.deleteById(id);
        
        // 删除缓存
        removeTypeCache(dictType.getDictType());
    }
    
    // ========== 字典数据管理实现 ==========
    
    @Override
    public Page<DictDataVO> getDictDataList(Integer pageNum, Integer pageSize, String dictType, String dictLabel) {
        Page<DictData> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<DictData> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(dictType)) {
            wrapper.eq(DictData::getDictType, dictType);
        }
        if (StringUtils.hasText(dictLabel)) {
            wrapper.like(DictData::getDictLabel, dictLabel);
        }
        wrapper.orderByAsc(DictData::getDictType).orderByAsc(DictData::getDictSort);
        
        Page<DictData> dataPage = dictDataMapper.selectPage(page, wrapper);
        
        Page<DictDataVO> voPage = new Page<>();
        BeanUtils.copyProperties(dataPage, voPage, "records");
        
        List<DictDataVO> voList = dataPage.getRecords().stream()
                .map(this::convertToDataVO)
                .collect(Collectors.toList());
        voPage.setRecords(voList);
        
        return voPage;
    }
    
    @Override
    public DictDataVO getDictDataDetail(Long id) {
        DictData dictData = dictDataMapper.selectById(id);
        if (dictData == null) {
            throw new BusinessException("字典数据不存在");
        }
        return convertToDataVO(dictData);
    }
    
    @Override
    public List<DictDataVO> getDictDataByType(String dictType) {
        List<DictData> dictDataList = getDictDataListFromCache(dictType);
        return dictDataList.stream()
                .map(this::convertToDataVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<DictOptionVO> getDictOptions(String dictType) {
        List<DictData> dictDataList = getDictDataListFromCache(dictType);
        return dictDataList.stream()
                .map(data -> new DictOptionVO(
                        data.getDictLabel(),
                        data.getDictValue(),
                        data.getCssClass(),
                        data.getIsDefault() == 1
                ))
                .collect(Collectors.toList());
    }
    
    @Override
    public Map<String, List<DictDataVO>> getAllDictData() {
        List<DictData> allData;
        
        if (useRedis) {
            String dictDataKey = RedisConstants.DICT_DATA_KEY;
            String jsonStr = redisUtils.get(dictDataKey);
            if (StringUtils.hasText(jsonStr)) {
                try {
                    Map<String, List<DictData>> groupedMap = JSON.parseObject(jsonStr, 
                        new TypeReference<Map<String, List<DictData>>>(){});
                    Map<String, List<DictDataVO>> result = new HashMap<>();
                    for (Map.Entry<String, List<DictData>> entry : groupedMap.entrySet()) {
                        List<DictDataVO> voList = entry.getValue().stream()
                                .map(this::convertToDataVO)
                                .collect(Collectors.toList());
                        result.put(entry.getKey(), voList);
                    }
                    return result;
                } catch (Exception e) {
                    log.error("解析Redis缓存失败", e);
                    allData = dictDataMapper.selectAllEnabled();
                }
            } else {
                allData = dictDataMapper.selectAllEnabled();
            }
        } else {
            allData = dictCache.values().stream()
                    .flatMap(List::stream)
                    .collect(Collectors.toList());
        }
        
        return allData.stream()
                .map(this::convertToDataVO)
                .collect(Collectors.groupingBy(DictDataVO::getDictType));
    }
    
    @Override
    public String getDictLabel(String dictType, String dictValue) {
        List<DictData> dictDataList = getDictDataListFromCache(dictType);
        return dictDataList.stream()
                .filter(data -> data.getDictValue().equals(dictValue))
                .map(DictData::getDictLabel)
                .findFirst()
                .orElse(null);
    }
    
    @Override
    public String getDictValue(String dictType, String dictLabel) {
        List<DictData> dictDataList = getDictDataListFromCache(dictType);
        return dictDataList.stream()
                .filter(data -> data.getDictLabel().equals(dictLabel))
                .map(DictData::getDictValue)
                .findFirst()
                .orElse(null);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public DictDataVO createDictData(DictDataDTO dictDataDTO, String operator) {
        // 检查字典类型是否存在
        DictType dictType = getDictTypeFromCache(dictDataDTO.getDictType());
        if (dictType == null) {
            throw new BusinessException("字典类型不存在");
        }
        
        // 检查同一类型下值是否重复
        DictData existData = checkDictValueExists(dictDataDTO.getDictType(), dictDataDTO.getDictValue(), null);
        if (existData != null) {
            throw new BusinessException("该字典值已存在");
        }
        
        DictData dictData = new DictData();
        BeanUtils.copyProperties(dictDataDTO, dictData);
        dictData.setCreateBy(operator);
        dictData.setCreateTime(LocalDateTime.now());
        
        // 如果是默认值，清除其他默认值
        if (dictData.getIsDefault() == 1) {
            clearDefaultValue(dictDataDTO.getDictType());
        }
        
        dictDataMapper.insert(dictData);
        
        // 更新缓存
        refreshDictTypeCache(dictDataDTO.getDictType());
        
        return convertToDataVO(dictData);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public DictDataVO updateDictData(Long id, DictDataDTO dictDataDTO, String operator) {
        DictData dictData = dictDataMapper.selectById(id);
        if (dictData == null) {
            throw new BusinessException("字典数据不存在");
        }
        
        // 检查同一类型下值是否重复（排除自身）
        if (!dictData.getDictValue().equals(dictDataDTO.getDictValue())) {
            DictData existData = checkDictValueExists(dictDataDTO.getDictType(), dictDataDTO.getDictValue(), id);
            if (existData != null) {
                throw new BusinessException("该字典值已存在");
            }
        }
        
        BeanUtils.copyProperties(dictDataDTO, dictData);
        dictData.setUpdateBy(operator);
        dictData.setUpdateTime(LocalDateTime.now());
        
        // 如果是默认值，清除其他默认值
        if (dictData.getIsDefault() == 1) {
            clearDefaultValue(dictDataDTO.getDictType(), id);
        }
        
        dictDataMapper.updateById(dictData);
        
        // 更新缓存
        refreshDictTypeCache(dictDataDTO.getDictType());
        
        return convertToDataVO(dictData);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDictData(Long id) {
        DictData dictData = dictDataMapper.selectById(id);
        if (dictData == null) {
            throw new BusinessException("字典数据不存在");
        }
        
        dictDataMapper.deleteById(id);
        
        // 更新缓存
        refreshDictTypeCache(dictData.getDictType());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDeleteDictData(List<Long> ids) {
        Set<String> dictTypes = new HashSet<>();
        
        for (Long id : ids) {
            DictData dictData = dictDataMapper.selectById(id);
            if (dictData != null) {
                dictTypes.add(dictData.getDictType());
                dictDataMapper.deleteById(id);
            }
        }
        
        // 刷新涉及的所有字典类型缓存
        for (String dictType : dictTypes) {
            refreshDictTypeCache(dictType);
        }
    }
    
    @Override
    public void refreshCache() {
        log.info("手动刷新字典缓存");
        initCache();
    }
    
    // ========== 私有辅助方法 ==========
    
    /**
     * 从缓存获取字典数据列表
     */
    private List<DictData> getDictDataListFromCache(String dictType) {
        if (useRedis) {
            String dictDataKey = RedisConstants.DICT_DATA_KEY;
            String jsonStr = redisUtils.get(dictDataKey);
            if (StringUtils.hasText(jsonStr)) {
                try {
                    Map<String, List<DictData>> groupedMap = JSON.parseObject(jsonStr, 
                        new TypeReference<Map<String, List<DictData>>>(){});
                    List<DictData> list = groupedMap.get(dictType);
                    return list != null ? list : Collections.emptyList();
                } catch (Exception e) {
                    log.error("解析Redis缓存失败", e);
                    return dictDataMapper.selectByDictType(dictType);
                }
            }
        } else {
            List<DictData> list = dictCache.get(dictType);
            return list != null ? list : Collections.emptyList();
        }
        
        // 缓存没有，从数据库查询
        List<DictData> list = dictDataMapper.selectByDictType(dictType);
        // 更新缓存
        updateDictTypeCache(dictType, list);
        return list;
    }
    
    /**
     * 从缓存获取字典类型
     */
    private DictType getDictTypeFromCache(String dictType) {
        if (useRedis) {
            String typeKey = RedisConstants.DICT_TYPE_KEY;
            String jsonStr = redisUtils.get(typeKey);
            if (StringUtils.hasText(jsonStr)) {
                try {
                    Map<String, DictType> typeMap = JSON.parseObject(jsonStr, 
                        new TypeReference<Map<String, DictType>>(){});
                    return typeMap.get(dictType);
                } catch (Exception e) {
                    log.error("解析Redis类型缓存失败", e);
                    return dictTypeMapper.selectByType(dictType);
                }
            }
        } else {
            return dictTypeCache.get(dictType);
        }
        
        return dictTypeMapper.selectByType(dictType);
    }
    
    /**
     * 刷新单个字典类型缓存
     */
    private void refreshDictTypeCache(String dictType) {
        List<DictData> list = dictDataMapper.selectByDictType(dictType);
        updateDictTypeCache(dictType, list);
    }
    
    /**
     * 更新字典类型数据缓存
     */
    private void updateDictTypeCache(String dictType, List<DictData> list) {
        if (useRedis) {
            String dictDataKey = RedisConstants.DICT_DATA_KEY;
            String jsonStr = redisUtils.get(dictDataKey);
            if (StringUtils.hasText(jsonStr)) {
                try {
                    Map<String, List<DictData>> groupedMap = JSON.parseObject(jsonStr, 
                        new TypeReference<Map<String, List<DictData>>>(){});
                    groupedMap.put(dictType, list);
                    redisUtils.set(dictDataKey, JSON.toJSONString(groupedMap));
                } catch (Exception e) {
                    log.error("更新Redis缓存失败", e);
                    initCache();
                }
            } else {
                // Redis中没有，重新加载全部
                initCache();
            }
        } else {
            dictCache.put(dictType, list);
        }
    }
    
    /**
     * 更新字典类型缓存
     */
    private void updateTypeCache(String dictType, DictType type) {
        if (useRedis) {
            String typeKey = RedisConstants.DICT_TYPE_KEY;
            String jsonStr = redisUtils.get(typeKey);
            if (StringUtils.hasText(jsonStr)) {
                try {
                    Map<String, DictType> typeMap = JSON.parseObject(jsonStr, 
                        new TypeReference<Map<String, DictType>>(){});
                    typeMap.put(dictType, type);
                    redisUtils.set(typeKey, JSON.toJSONString(typeMap));
                } catch (Exception e) {
                    log.error("更新Redis类型缓存失败", e);
                    initCache();
                }
            } else {
                initCache();
            }
        } else {
            dictTypeCache.put(dictType, type);
        }
    }
    
    /**
     * 删除字典类型缓存
     */
    private void removeTypeCache(String dictType) {
        if (useRedis) {
            String typeKey = RedisConstants.DICT_TYPE_KEY;
            String jsonStr = redisUtils.get(typeKey);
            if (StringUtils.hasText(jsonStr)) {
                try {
                    Map<String, DictType> typeMap = JSON.parseObject(jsonStr, 
                        new TypeReference<Map<String, DictType>>(){});
                    typeMap.remove(dictType);
                    redisUtils.set(typeKey, JSON.toJSONString(typeMap));
                } catch (Exception e) {
                    log.error("删除Redis类型缓存失败", e);
                }
            }
            
            // 同时删除字典数据
            String dictDataKey = RedisConstants.DICT_DATA_KEY;
            String dataJson = redisUtils.get(dictDataKey);
            if (StringUtils.hasText(dataJson)) {
                try {
                    Map<String, List<DictData>> groupedMap = JSON.parseObject(dataJson, 
                        new TypeReference<Map<String, List<DictData>>>(){});
                    groupedMap.remove(dictType);
                    redisUtils.set(dictDataKey, JSON.toJSONString(groupedMap));
                } catch (Exception e) {
                    log.error("删除Redis数据缓存失败", e);
                }
            }
        } else {
            dictTypeCache.remove(dictType);
            dictCache.remove(dictType);
        }
    }
    
    /**
     * 更新字典数据的类型编码
     */
    private void updateDictDataType(String oldType, String newType, String operator) {
        List<DictData> dictDataList = dictDataMapper.selectByDictType(oldType);
        for (DictData data : dictDataList) {
            data.setDictType(newType);
            data.setUpdateBy(operator);
            data.setUpdateTime(LocalDateTime.now());
            dictDataMapper.updateById(data);
        }
    }
    
    /**
     * 检查字典值是否存在
     */
    private DictData checkDictValueExists(String dictType, String dictValue, Long excludeId) {
        LambdaQueryWrapper<DictData> wrapper = new LambdaQueryWrapper<DictData>()
                .eq(DictData::getDictType, dictType)
                .eq(DictData::getDictValue, dictValue);
        if (excludeId != null) {
            wrapper.ne(DictData::getId, excludeId);
        }
        return dictDataMapper.selectOne(wrapper);
    }
    
    /**
     * 清除指定类型的默认值
     */
    private void clearDefaultValue(String dictType) {
        clearDefaultValue(dictType, null);
    }
    
    /**
     * 清除指定类型的默认值（排除指定ID）
     */
    private void clearDefaultValue(String dictType, Long excludeId) {
        LambdaUpdateWrapper<DictData> wrapper = new LambdaUpdateWrapper<DictData>()
                .eq(DictData::getDictType, dictType)
                .eq(DictData::getIsDefault, 1);
        if (excludeId != null) {
            wrapper.ne(DictData::getId, excludeId);
        }
        wrapper.set(DictData::getIsDefault, 0);
        dictDataMapper.update(null, wrapper);
    }
    
    /**
     * 转换为VO对象
     */
    private DictDataVO convertToDataVO(DictData dictData) {
        if (dictData == null) {
            return null;
        }
        DictDataVO vo = new DictDataVO();
        BeanUtils.copyProperties(dictData, vo);
        return vo;
    }
    
    /**
     * 转换为VO对象
     */
    private DictTypeVO convertToTypeVO(DictType dictType) {
        if (dictType == null) {
            return null;
        }
        DictTypeVO vo = new DictTypeVO();
        BeanUtils.copyProperties(dictType, vo);
        
        // 可选：同时加载该类型下的字典数据
        List<DictData> dictDataList = getDictDataListFromCache(dictType.getDictType());
        if (dictDataList != null && !dictDataList.isEmpty()) {
            List<DictDataVO> dataVOList = dictDataList.stream()
                    .map(this::convertToDataVO)
                    .collect(Collectors.toList());
            vo.setDictDataList(dataVOList);
        }
        
        return vo;
    }
}