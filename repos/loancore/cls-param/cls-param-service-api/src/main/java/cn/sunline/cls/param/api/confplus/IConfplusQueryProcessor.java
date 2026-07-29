package cn.sunline.cls.param.api.confplus;

import java.util.Map;

public interface IConfplusQueryProcessor extends IConfplusProcessor {
	
	/**
	 * 从配置中心（confplus）获取参数
	 * @param className 类名
	 * @param key 主键值
	 * @return 参数字符串，或主键集合字符串
	 */
	public String getParamConf(String className, String key);
	
	/**
	 * 从配置中心（confplus）获取参数
	 * @param className 类名
	 * @return 该类下的所有参数配置的map
	 */
	public Map<String, String> getParamMapConf(String className);
	
	/**
	 * 从配置中心（confplus）获取参数
	 * @param className 类名
	 * @param key 主键已key打头的参数配置
	 * @return 该类下的所有参数配置的map
	 */
	public Map<String, String> getParamMapConf(String className, String key);

}
