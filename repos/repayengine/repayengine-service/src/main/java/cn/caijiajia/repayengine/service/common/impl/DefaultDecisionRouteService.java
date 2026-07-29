package cn.caijiajia.repayengine.service.common.impl;

import cn.caijiajia.repayengine.service.common.DecisionTypeService;
import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @desc：TODO
 * @date：2019-07-23 10:56
 * @author：lujie
 */
@Component("defaultUtil")
public class DefaultDecisionRouteService implements DecisionTypeService {
    public boolean getResult(Map<String, Object> map, JSONObject jsonObject){
        return true;
    }
}
