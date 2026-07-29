package cn.caijiajia.payment.util.decisionroute.inner;

import cn.caijiajia.loanutil.enums.DecisionRouteEnum;
import cn.caijiajia.payment.util.decisionroute.DecisionRoute;
import cn.caijiajia.payment.util.decisionroute.DecisionTypeUtil;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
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
public class CompareUtil implements DecisionTypeUtil {
    private static Logger logger = LoggerFactory.getLogger(DecisionRoute.class);

    private static final int PROPERTY_SIZE = 3;

    @Override
    public boolean getResult(Map<String, Object> map, JSONObject jsonObject) {
        List<Object> properties = jsonObject.getJSONArray(DecisionRouteEnum.PROPERTIES.getValue());
        if (!CollectionUtils.isEmpty(properties) && properties.size() == PROPERTY_SIZE) {
            String left = properties.get(0).toString();
            String mid = properties.get(1).toString();
            String right = properties.get(2).toString();
            left = getMapProps(map, left);
            right = getMapProps(map, right);
            if (left == null || right == null) {
                return false;
            }
            try {
                switch (mid) {
                    case ">":
                        return Integer.parseInt(left) > Integer.parseInt(right);
                    case "=":
                        return left.equals(right);
                    case "<":
                        return Integer.parseInt(left) < Integer.parseInt(right);
                    case "<=":
                        return Integer.parseInt(left) <= Integer.parseInt(right);
                    case ">=":
                        return Integer.parseInt(left) >= Integer.parseInt(right);
                    case "in":
                        return right.contains(left) && StringUtils.isNotBlank(left);
                    case "startsWith":
                        return left.startsWith(right);
                    case "greater":
                        return left.compareTo(right) > 0;
                    case "less":
                        return left.compareTo(right) < 0;
                    case "greaterOrEqual":
                        return left.compareTo(right) >= 0;
                    case "lessThanOrEqual":
                        return left.compareTo(right) <= 0;
                    default:
                        logger.error("loan-util.util.DecisionRoute.getDecisionResult: 不支持" + mid + "操作");
                        return false;
                }
            } catch (Exception e) {
                logger.error("loan-util.util.DecisionRoute.getDecisionResult: properties列表内字符串转化整数出错", e);
                return false;
            }
        }
        logger.error("loan-util.util.DecisionRoute.getDecisionResult: properties出错");
        return false;
    }

    private String getMapProps(Map<String, Object> map, String key) {
        if (key.contains("$")) {
            if (map.get(key.substring(1, key.length())) == null) {
                logger.warn("loan-util.util.DecisionRoute.getDecisionResult: map的" + key + "不能为空");
                return null;
            } else {
                return map.get(key.substring(1, key.length())).toString();
            }
        }
        return key;
    }
}
