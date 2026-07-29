package cn.caijiajia.payment.util.decisionroute.inner;

import cn.caijiajia.loanutil.enums.DecisionRouteEnum;
import com.alibaba.fastjson.JSONObject;
import org.mvel2.MVEL;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * <p>
 * Title:UserPayUtil
 * </p>
 * <p>
 * Description:
 * </p>
 * <p>
 * Company:
 * </p>
 *
 * @author chencheng
 * @date 2016年11月23日下午4:31:00
 */
@Component
public class MvelUtil extends CompareUtil {
    @Override
    public boolean getResult(Map<String, Object> map, JSONObject jsonObject) {
        String expression = jsonObject.getString(DecisionRouteEnum.EXPRESSION.getValue());
        //替换变量
        String newExpression = expression.replaceAll("\\$","");
        Boolean result = (Boolean) MVEL.eval(newExpression, map);
        return result;
    }

}
