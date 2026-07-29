package cn.caijiajia.channelcore.service.common.access;

import java.util.Map;

public interface AccessTargetInterface {
	/** 撞库结果缓存Key **/
    public static final String ACCESS_REULT_CACHE_REDIS_KEY_PREFIX="channelcore:access_{}";
    /** 撞库结果缓存过期时间（毫秒） **/
    public static final int ACCESS_REULT_CACHE_REDIS_EXPIRATION_TIME = 1000 * 60 ; 
    /** 撞库运行参数 （uid） **/
    public static final String ACCESS_RUN_ARGUMENT_UID = "uid";
    /** 撞库运行参数 （md5Type） **/
    public static final String ACCESS_RUN_ARGUMENT_MD5TYPE = "md5Type";
    /** 撞库运行参数 （accessStep） **/
    public static final String ACCESS_RUN_ARGUMENT_AccessStep = "accessStep";
    /** 撞库运行参数 （mobile） **/
    public static final String ACCESS_RUN_ARGUMENT_MOBILE = "mobile";
    /** 撞库运行参数 （mobilemd5） **/
    public static final String ACCESS_RUN_ARGUMENT_MOBILEMD5 = "mobileMd5";
    /** 撞库运行参数 （idCard） **/
    public static final String ACCESS_RUN_ARGUMENT_IDCARD = "idCard";
    /** 撞库运行参数 （idNoMd5） **/
    public static final String ACCESS_RUN_ARGUMENT_IDNOMD5 = "idNoMd5";
    /** 撞库运行结果参数 **/
    public static final String ACCESS_RUN_ARGUMENT_BizFlowReult = "accessBizflowResult";
    
    public static final String ACCESS_TARGE_DEFAULT = "D#999" , ACCESS_TARGE_TRUE = "true" , 
    		ACCESS_TARGE_FALSE = "false";
    
    
    
	
	/**
	 * <strong>获取标签Key</strong>
	 * @return
	 */
	String getTargeKey () ;
	
	/**
	 * <strong>执行获取标签条件</strong>
	 * 
	 * ** 条件为true执行下方方法
	 * 
	 * @param fact
	 * @return
	 */
	Boolean when (Map<String,Object> fact) ;
	
	/**
	 * <strong>执行动作</strong>
	 * 
	 * @param fact
	 * @return
	 */
	String then (Map<String,Object> fact) ;
}
