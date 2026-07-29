package cn.sunline.cls.param.api.confplus;

public interface IConfplusPushProcessor extends IConfplusProcessor {
	
	/**
	 * 删除配置中心（confplus）的参数
	 * @param className 类名
	 * @param key 主键值
	 */
	public void delParamConf(String className, String key);
	
	/**
	 * 推送新增、修改的参数到配置中心（confplus）
	 * @param className 类名
	 * @param key 主键值
	 * @param param 参数内容xml字符串
	 */
	public void putParamConf(String className, String key, String param);

}
