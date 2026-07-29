package cn.caijiajia.repayengine.service.common.impl;

import cn.caijiajia.repayengine.common.enums.DecisionRouteEnum;
import cn.caijiajia.repayengine.service.common.DecisionTypeService;
import com.alibaba.fastjson.JSONObject;
import org.mvel2.MVEL;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @desc：TODO
 * @date：2019-07-23 10:57
 * @author：lujie
 */
@Component("mvelUtil")
public class MvelDecisionRouteService implements DecisionTypeService {
    @Override
    public boolean getResult(Map<String, Object> map, JSONObject jsonObject) {
        String expression = jsonObject.getString(DecisionRouteEnum.EXPRESSION.getValue());
        //替换变量
        String newExpression = expression.replaceAll("\\$", "");
        Boolean result = (Boolean) MVEL.eval(newExpression, map);
        return result;
    }
}
