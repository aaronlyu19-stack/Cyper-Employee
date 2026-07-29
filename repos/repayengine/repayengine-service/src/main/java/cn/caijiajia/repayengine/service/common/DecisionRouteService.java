package cn.caijiajia.repayengine.service.common;

import com.alibaba.fastjson.JSONObject;

import java.util.Map;

/**
 * @desc：TODO
 * @date：2019-07-23 10:37
 * @author：lujie
 */
public interface DecisionRouteService {

    public String getDecisionResult(Map<String, Object> map,
                                    JSONObject jsonObject);
}
