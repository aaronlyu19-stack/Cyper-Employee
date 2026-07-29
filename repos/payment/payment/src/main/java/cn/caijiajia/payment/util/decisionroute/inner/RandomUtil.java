package cn.caijiajia.payment.util.decisionroute.inner;

import cn.caijiajia.loanutil.enums.DecisionRouteEnum;
import cn.caijiajia.payment.util.decisionroute.DecisionRoute;
import cn.caijiajia.payment.util.decisionroute.DecisionTypeUtil;
import com.alibaba.fastjson.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;

/**
 * Created by jianghaibo on 16/11/21.
 */
@Component
public class RandomUtil implements DecisionTypeUtil {
    private static Logger logger = LoggerFactory.getLogger(DecisionRoute.class);

    private static final int PROPERTY_SIZE = 2;

    @Override
    public boolean getResult(Map<String, Object> map, JSONObject jsonObject){
        List<Object> properties = jsonObject.getJSONArray(DecisionRouteEnum.PROPERTIES.getValue());
        if (!CollectionUtils.isEmpty(properties) && properties.size() == PROPERTY_SIZE) {
            String restPercent = properties.get(0).toString();
            String percent = properties.get(1).toString();
            if (restPercent == null || percent == null){
                logger.error("loan-util.util.DecisionRoute.getDecisionResult: 随机分配比例不能为空");
                return false;
            }
            if (Double.parseDouble(restPercent) == 0){
                logger.error("loan-util.util.DecisionRoute.getDecisionResult: 剩余百分比的不能为0");
                return false;
            }
            double random = Math.random();
            return random < (Double.parseDouble(percent) / Double.parseDouble(restPercent));
        }
        logger.error("loan-util.util.DecisionRoute.getDecisionResult: properties出错");
        return false;
    }
}
