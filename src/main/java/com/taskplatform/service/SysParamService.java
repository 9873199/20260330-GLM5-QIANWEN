package com.taskplatform.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.taskplatform.dto.SysParamDTO;
import com.taskplatform.vo.SysParamVO;

public interface SysParamService
{

    /**
     * 分页查询参数列表
     */
    Page<SysParamVO> getParamList(Integer pageNum, Integer pageSize, String paramKey, Integer paramType);

    /**
     * 查询参数详情
     */
    SysParamVO getParamDetail(Long id);

    /**
     * 根据参数键查询参数值
     */
    String getParamValue(String paramKey);

    /**
     * 根据参数键查询参数值（带默认值）
     */
    String getParamValue(String paramKey, String defaultValue);

    /**
     * 获取整数类型参数
     */
    Integer getIntegerParam(String paramKey, Integer defaultValue);

    /**
     * 获取布尔类型参数
     */
    Boolean getBooleanParam(String paramKey, Boolean defaultValue);

    /**
     * 获取JSON类型参数
     */
    Map<String, Object> getJsonParam(String paramKey);

    /**
     * 获取所有参数（Map形式）
     */
    Map<String, String> getAllParams();

    /**
     * 新增参数
     */
    SysParamVO createParam(SysParamDTO paramDTO, String operator);

    /**
     * 更新参数
     */
    SysParamVO updateParam(Long id, SysParamDTO paramDTO, String operator);

    /**
     * 更新参数值
     */
    void updateParamValue(String paramKey, String paramValue, String operator);

    /**
     * 删除参数
     */
    void deleteParam(Long id);

    /**
     * 批量删除参数
     */
    void batchDeleteParams(List<Long> ids);

    /**
     * 刷新缓存
     */
    void refreshCache();

    /**
     * 初始化加载参数到缓存
     */
    void initCache();

    /**
     * 获取Long类型参数
     * 
     * @param paramKey 参数键
     * @param defaultValue 默认值
     * @return 参数值
     */
    Long getLongParam(String paramKey, Long defaultValue);

    /**
     * 获取Decimal类型参数
     * 
     * @param paramKey 参数键
     * @param defaultValue 默认值
     * @return 参数值
     */
    BigDecimal getDecimalParam(String paramKey, BigDecimal defaultValue);

}
