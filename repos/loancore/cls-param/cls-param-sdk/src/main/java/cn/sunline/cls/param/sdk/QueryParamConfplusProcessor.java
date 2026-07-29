package cn.sunline.cls.param.sdk;

import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import cn.caijiajia.confplus.starter.ConfClient;
import cn.caijiajia.confplus.starter.manager.AppConfManager;
import cn.sunline.cls.param.api.confplus.IConfplusQueryProcessor;
import cn.sunline.common.KC;
import cn.sunline.common.constant.Constants;

@Component
public class QueryParamConfplusProcessor implements IConfplusQueryProcessor{
	
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private ConfClient confClient;//远程操作confplus类
	
	@Autowired
	private AppConfManager confCache;//缓存操作confplus类
	
	@Value("${spring.application.name}")
	private String application;
	
	@Value("${loancoreopr.application.name:loancoreopr}")
	private String loancoreopr;
	
	/**
	 * 从配置中心（confplus）获取参数
	 * @param className 类名
	 * @param key 主键值
	 * @return 参数字符串，或主键集合字符串
	 */
	@Override
	public String getParamConf(String className, String key) {
		logger.info("开始查询{}类{}参数：【{}】", className, key);
		String name = getRealName(className, key);
        String value = null;
		try {
		    value = (String)confCache.getValue(name);
        }catch (Exception ex){
		    logger.warn("从confplus 获取name[{}]异常", name, ex);
        }
		if(value == null) {//如果缓存没取到，执行应用关联后，在拉取一次。
			relateConf(name);
			value = (String)confCache.getValue(name);
		}
		logger.info("查询到{}类{}参数：【{}】", className, key, value);
		return value;
	}
	
	/**
	 * 从配置中心（confplus）获取参数
	 * @param className 类名
	 * @return 该类下的所有参数配置的map
	 */
	@Override
	public Map<String, String> getParamMapConf(String className) {
		Set<String> keys = getParamKeys(className);
		Map<String, String> values = new LinkedHashMap<String, String>();
		for(String key : keys) {
			values.put(key, getParamConf(className, key));
		}
		return values;
	}
	
	/**
	 * 从配置中心（confplus）获取参数
	 * @param className 类名
	 * @param key 主键以key打头的参数配置
	 * @return 该类下的所有参数配置的map
	 */
	@Override
	public Map<String, String> getParamMapConf(String className, String key) {
		Set<String> keys = getParamKeys(className);
		Map<String, String> values = new LinkedHashMap<String, String>();
		for(String tmp : keys) {
			if(tmp.startsWith(key)) {
				values.put(tmp, getParamConf(className, tmp));
			}
		}
		return values;
	}
	
	/**
	 * 从配置中心（confplus）获取参数keys集合
	 * @param className 类名
	 * * @param retry 是否执行拉取在重试一次
	 * @return 该类参数的所有主键集合
	 */
	private Set<String> getParamKeys(String className) {
		String keysStr = getParamConf(className, null);
		if(keysStr == null) {
			return new HashSet<String>();
		}else {
			return new HashSet<String>(Arrays.asList(keysStr.split(comma)));
		}
	}
	
	/**
	 * 关联配置
	 */
	private void relateConf(String name) {
		try {
			confClient.relateAppConfig(application, name);
		} catch (Exception e) {
			logger.warn("{}拉取配置{}异常", application, name, e);
		}
		logger.info("{}拉取配置{}完成", application, name);
	}
	
	private String getRealName(String className, String key) {
		if(className.indexOf(point) > 0) {
			className = className.substring(className.lastIndexOf(point)+1);
		}
		String org = KC.threadLocal.getCurrentOrg();
		org = KC.string.isEmpty(org) ? Constants.ORG : org;
		return loancoreopr + org + className + (key == null ? "" : key);
	}

}
