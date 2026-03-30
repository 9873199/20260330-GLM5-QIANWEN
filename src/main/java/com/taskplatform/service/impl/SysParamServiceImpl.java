package com.taskplatform.service.impl;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.taskplatform.common.constant.RedisConstants;
import com.taskplatform.dto.SysParamDTO;
import com.taskplatform.entity.SysParam;
import com.taskplatform.exception.BusinessException;
import com.taskplatform.mapper.SysParamMapper;
import com.taskplatform.service.SysParamService;
import com.taskplatform.util.RedisUtils;
import com.taskplatform.vo.SysParamVO;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j @Service @RequiredArgsConstructor
public class SysParamServiceImpl implements SysParamService
{

    private final SysParamMapper sysParamMapper;

    @Autowired(required = false)
    private RedisUtils redisUtils; // 可能为null（如果没有Redis）

    // 本地内存缓存（作为备用）
    private final Map<String, String> localCache = new ConcurrentHashMap<>();

    // 是否使用Redis的标志
    private boolean useRedis = false;

    @PostConstruct
    public void init()
    {
        // 检查Redis是否可用
        if (redisUtils != null)
        {
            try
            {
                redisUtils.set("test", "test", 10);
                useRedis = true;
                log.info("Redis连接成功，使用Redis作为参数缓存");
            } catch (Exception e)
            {
                log.warn("Redis连接失败，使用本地内存作为参数缓存: {}", e.getMessage());
            }
        } else
        {
            log.info("Redis未配置，使用本地内存作为参数缓存");
        }

        // 初始化缓存
        initCache();
    }

    @Override
    public void initCache()
    {
        log.info("开始初始化参数缓存...");
        try
        {
            // 查询所有启用的参数
            List<SysParam> paramList = sysParamMapper.selectAllEnabled();

            if (useRedis)
            {
                // 使用Redis缓存
                String redisKey = RedisConstants.SYS_PARAM_KEY;
                Map<String, String> paramMap = paramList.stream()
                        .collect(Collectors.toMap(SysParam::getParamKey, SysParam::getParamValue, (v1, v2) -> v2));
                redisUtils.set(redisKey, JSON.toJSONString(paramMap), RedisConstants.SYS_PARAM_EXPIRE);
                log.info("参数已加载到Redis，共{}条", paramMap.size());
            } else
            {
                // 使用本地内存缓存
                localCache.clear();
                paramList.forEach(param -> localCache.put(param.getParamKey(), param.getParamValue()));
                log.info("参数已加载到本地内存，共{}条", localCache.size());
            }
        } catch (Exception e)
        {
            log.error("初始化参数缓存失败", e);
        }
    }

    @Override
    public Page<SysParamVO> getParamList(Integer pageNum, Integer pageSize, String paramKey, Integer paramType)
    {
        Page<SysParam> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<SysParam> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(paramKey))
        {
            wrapper.like(SysParam::getParamKey, paramKey);
        }
        if (paramType != null)
        {
            wrapper.eq(SysParam::getParamType, paramType);
        }
        wrapper.orderByAsc(SysParam::getSort);

        Page<SysParam> paramPage = sysParamMapper.selectPage(page, wrapper);

        Page<SysParamVO> voPage = new Page<>();
        BeanUtils.copyProperties(paramPage, voPage, "records");
        voPage.setRecords(paramPage.getRecords().stream().map(this::convertToVO).collect(Collectors.toList()));

        return voPage;
    }

    @Override
    public SysParamVO getParamDetail(Long id)
    {
        SysParam param = sysParamMapper.selectById(id);
        if (param == null)
        {
            throw new BusinessException("参数不存在");
        }
        return convertToVO(param);
    }

    @Override
    public String getParamValue(String paramKey)
    {
        return getParamValue(paramKey, null);
    }

    @SuppressWarnings("unchecked") @Override
    public String getParamValue(String paramKey, String defaultValue)
    {
        String value = null;

        if (useRedis)
        {
            // 从Redis获取
            String redisKey = RedisConstants.SYS_PARAM_KEY;
            String jsonStr = redisUtils.get(redisKey);
            if (StringUtils.hasText(jsonStr))
            {
                Map<String, String> paramMap = JSON.parseObject(jsonStr, Map.class);
                value = paramMap.get(paramKey);
            }
        } else
        {
            // 从本地内存获取
            value = localCache.get(paramKey);
        }

        // 如果缓存没有，从数据库查询
        if (value == null)
        {
            SysParam param = sysParamMapper.selectByKey(paramKey);
            if (param != null)
            {
                value = param.getParamValue();
                // 更新缓存
                updateCache(paramKey, value);
            }
        }

        return value != null ? value : defaultValue;
    }

    @Override
    public Integer getIntegerParam(String paramKey, Integer defaultValue)
    {
        String value = getParamValue(paramKey);
        if (value == null)
        {
            return defaultValue;
        }
        try
        {
            return Integer.parseInt(value);
        } catch (NumberFormatException e)
        {
            log.warn("参数{}的值{}不是有效的整数", paramKey, value);
            return defaultValue;
        }
    }

    @Override
    public Boolean getBooleanParam(String paramKey, Boolean defaultValue)
    {
        String value = getParamValue(paramKey);
        if (value == null)
        {
            return defaultValue;
        }
        return "true".equalsIgnoreCase(value) || "1".equals(value) || "yes".equalsIgnoreCase(value);
    }

    @Override
    public Map<String, Object> getJsonParam(String paramKey)
    {
        String value = getParamValue(paramKey);
        if (value == null)
        {
            return new HashMap<>();
        }
        try
        {
            return JSON.parseObject(value);
        } catch (Exception e)
        {
            log.warn("参数{}的值{}不是有效的JSON", paramKey, value);
            return new HashMap<>();
        }
    }

    @SuppressWarnings("unchecked") @Override
    public Map<String, String> getAllParams()
    {
        if (useRedis)
        {
            String redisKey = RedisConstants.SYS_PARAM_KEY;
            String jsonStr = redisUtils.get(redisKey);
            if (StringUtils.hasText(jsonStr))
            {
                return JSON.parseObject(jsonStr, Map.class);
            }
        } else
        {
            return new HashMap<>(localCache);
        }

        // 缓存没有，从数据库加载
        List<SysParam> paramList = sysParamMapper.selectAllEnabled();
        return paramList.stream()
                .collect(Collectors.toMap(SysParam::getParamKey, SysParam::getParamValue, (v1, v2) -> v2));
    }

    @Override @Transactional(rollbackFor = Exception.class)
    public SysParamVO createParam(SysParamDTO paramDTO, String operator)
    {
        // 检查参数键是否已存在
        SysParam existParam = sysParamMapper.selectByKey(paramDTO.getParamKey());
        if (existParam != null)
        {
            throw new BusinessException("参数键已存在");
        }

        SysParam param = new SysParam();
        BeanUtils.copyProperties(paramDTO, param);
        param.setCreateBy(operator);

        sysParamMapper.insert(param);

        // 更新缓存
        updateCache(param.getParamKey(), param.getParamValue());

        return convertToVO(param);
    }

    @Override @Transactional(rollbackFor = Exception.class)
    public SysParamVO updateParam(Long id, SysParamDTO paramDTO, String operator)
    {
        SysParam param = sysParamMapper.selectById(id);
        if (param == null)
        {
            throw new BusinessException("参数不存在");
        }

        // 如果修改了参数键，检查是否冲突
        if (!param.getParamKey().equals(paramDTO.getParamKey()))
        {
            SysParam existParam = sysParamMapper.selectByKey(paramDTO.getParamKey());
            if (existParam != null && !existParam.getId().equals(id))
            {
                throw new BusinessException("参数键已存在");
            }
        }

        // 保存旧值，用于缓存更新
        String oldKey = param.getParamKey();

        BeanUtils.copyProperties(paramDTO, param);
        param.setUpdateBy(operator);

        sysParamMapper.updateById(param);

        // 更新缓存
        if (!oldKey.equals(param.getParamKey()))
        {
            // 键变了，删除旧的缓存
            removeCache(oldKey);
        }
        updateCache(param.getParamKey(), param.getParamValue());

        return convertToVO(param);
    }

    @Override @Transactional(rollbackFor = Exception.class)
    public void updateParamValue(String paramKey, String paramValue, String operator)
    {
        SysParam param = sysParamMapper.selectByKey(paramKey);
        if (param == null)
        {
            throw new BusinessException("参数不存在");
        }

        param.setParamValue(paramValue);
        param.setUpdateBy(operator);

        sysParamMapper.updateById(param);

        // 更新缓存
        updateCache(paramKey, paramValue);
    }

    @Override @Transactional(rollbackFor = Exception.class)
    public void deleteParam(Long id)
    {
        SysParam param = sysParamMapper.selectById(id);
        if (param == null)
        {
            throw new BusinessException("参数不存在");
        }

        sysParamMapper.deleteById(id);

        // 删除缓存
        removeCache(param.getParamKey());
    }

    @Override @Transactional(rollbackFor = Exception.class)
    public void batchDeleteParams(List<Long> ids)
    {
        for (Long id : ids)
        {
            deleteParam(id);
        }
    }

    @Override
    public void refreshCache()
    {
        log.info("手动刷新参数缓存");
        initCache();
    }

    /**
     * 更新单个参数缓存
     */
    @SuppressWarnings("unchecked")
    private void updateCache(String paramKey, String paramValue)
    {
        if (useRedis)
        {
            String redisKey = RedisConstants.SYS_PARAM_KEY;
            String jsonStr = redisUtils.get(redisKey);
            if (StringUtils.hasText(jsonStr))
            {
                Map<String, String> paramMap = JSON.parseObject(jsonStr, Map.class);
                paramMap.put(paramKey, paramValue);
                redisUtils.set(redisKey, JSON.toJSONString(paramMap), RedisConstants.SYS_PARAM_EXPIRE);
            } else
            {
                // Redis中没有，重新加载全部
                initCache();
            }
        } else
        {
            localCache.put(paramKey, paramValue);
        }
    }

    /**
     * 删除单个参数缓存
     */
    @SuppressWarnings("unchecked")
    private void removeCache(String paramKey)
    {
        if (useRedis)
        {
            String redisKey = RedisConstants.SYS_PARAM_KEY;
            String jsonStr = redisUtils.get(redisKey);
            if (StringUtils.hasText(jsonStr))
            {
                Map<String, String> paramMap = JSON.parseObject(jsonStr, Map.class);
                paramMap.remove(paramKey);
                redisUtils.set(redisKey, JSON.toJSONString(paramMap), RedisConstants.SYS_PARAM_EXPIRE);
            }
        } else
        {
            localCache.remove(paramKey);
        }
    }

    /**
     * 转换为VO
     */
    private SysParamVO convertToVO(SysParam param)
    {
        SysParamVO vo = new SysParamVO();
        BeanUtils.copyProperties(param, vo);
        return vo;
    }

    @Override
    public Long getLongParam(String paramKey, Long defaultValue)
    {
        String value = getParamValue(paramKey);
        if (value == null)
        {
            return defaultValue;
        }
        try
        {
            return Long.parseLong(value);
        } catch (NumberFormatException e)
        {
            log.warn("参数 {} 的值 {} 不是有效的Long类型，使用默认值 {}", paramKey, value, defaultValue);
            return defaultValue;
        }
    }

    @Override
    public BigDecimal getDecimalParam(String paramKey, BigDecimal defaultValue)
    {
        String value = getParamValue(paramKey);
        if (value == null)
        {
            return defaultValue;
        }
        try
        {
            return new BigDecimal(value);
        } catch (NumberFormatException e)
        {
            log.warn("参数 {} 的值 {} 不是有效的BigDecimal类型，使用默认值 {}", paramKey, value, defaultValue);
            return defaultValue;
        }
    }
}
