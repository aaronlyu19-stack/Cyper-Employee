package cn.caijiajia.channelcore.difference.fql.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

public class NameTransUtil {
	
	/**
	 * 下划线转驼峰
	 */
	public static final HumpNameFilter humpNameFilter = new HumpNameFilter();
	
	/**
	 * 驼峰转下划线
	 */
	public static final SnakeNameFilter snakeNameFilter = new SnakeNameFilter();
	
	/**
	 * 下划线转驼峰
	 */
	public static JSONObject humpName(JSONObject req){
		JSONObject result = JSONObject.parseObject(JSON.toJSONString(req, humpNameFilter));
		return result;
	}
	
	/**
	 * 驼峰转下划线
	 */
	public static JSONObject snakeName(JSONObject req){
		JSONObject result = JSONObject.parseObject(JSON.toJSONString(req, snakeNameFilter));
		return result;
	}

}
