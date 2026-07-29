package cn.caijiajia.hbloandeal.util.decision;

import com.alibaba.fastjson.JSONObject;
import org.mvel2.MVEL;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class MvelUtil extends CompareUtil {
    @Override
    public boolean getResult(Map<String, Object> map, JSONObject jsonObject) {
        String expression = jsonObject.getString(DecisionRouteEnum.EXPRESSION.getValue());
        //替换变量
        String newExpression = expression.replaceAll("\\$", "");
        Boolean result = (Boolean) MVEL.eval(newExpression, map);
        return result;
    }

}
