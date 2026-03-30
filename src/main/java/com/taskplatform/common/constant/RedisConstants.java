package com.taskplatform.common.constant;

public class RedisConstants {
    
    // ========== 短信验证码 ==========
    public static final String SMS_CODE_KEY = "sms:code:";
    public static final String SMS_RATE_LIMIT_KEY = "sms:rate:";
    public static final Long SMS_CODE_EXPIRE = 300L;
    
    // ========== 登录Token ==========
    public static final String LOGIN_TOKEN_KEY = "login:token:";
    public static final Long TOKEN_EXPIRE = 2592000L; // 30天
    
    // ========== 任务相关常量 ==========
    /** 任务默认最大参与人数 */
    public static final Integer TASK_DEFAULT_MAX_PARTICIPANTS = 4;
    
    /** 任务最大标题长度 */
    public static final Integer TASK_MAX_TITLE_LENGTH = 100;
    
    /** 任务最大描述长度 */
    public static final Integer TASK_MAX_DESCRIPTION_LENGTH = 1000;
    
    /** 附近任务默认查询半径（公里） */
    public static final Double TASK_DEFAULT_NEARBY_RADIUS = 5.0;
    
    // ========== 任务锁 ==========
    public static final String TASK_LOCK_KEY = "task:lock:";
    public static final Long TASK_LOCK_EXPIRE = 10L;
    
    // ========== 用户锁 ==========
    public static final String USER_LOCK_KEY = "user:lock:";
    
    // ========== 支付锁 ==========
    public static final String PAYMENT_LOCK_KEY = "payment:lock:";
    
    // ========== 系统参数缓存 ==========
    public static final String SYS_PARAM_KEY = "system:params";
    public static final Long SYS_PARAM_EXPIRE = 86400L;
    
    // ========== 字典缓存 ==========
    public static final String DICT_DATA_KEY = "system:dict:data";
    public static final String DICT_TYPE_KEY = "system:dict:type";
    public static final Long DICT_EXPIRE = 86400L;
    
    // ========== 聊天缓存 ==========
    public static final String CHAT_COUNT_KEY = "chat:count:";
    public static final String CHAT_LATEST_ID_KEY = "chat:latest:id:";
    public static final String CHAT_LIST_KEY = "chat:list:";
    public static final String CHAT_MESSAGE_KEY = "chat:message:";
    public static final Long CHAT_CACHE_EXPIRE = 3600L;
    public static final Long CHAT_COUNT_EXPIRE = 86400L;
}