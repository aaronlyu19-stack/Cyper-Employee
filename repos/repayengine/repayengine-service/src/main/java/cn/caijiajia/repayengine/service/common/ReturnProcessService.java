package cn.caijiajia.repayengine.service.common;

import com.alibaba.fastjson.JSONObject;

import java.util.Map;

/**
 * @desc：TODO
 * @date：2019-07-23 10:47
 * @author：lujie
 */
public interface ReturnProcessService {
    String getResult(Map<String, Object> var1, JSONObject var2);
}
