package cn.caijiajia.repayengine.service.common.impl;

import cn.caijiajia.repayengine.common.enums.DecisionRouteEnum;
import cn.caijiajia.repayengine.service.common.DecisionTypeService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @desc：TODO
 * @date：2019-07-23 10:54
 * @author：lujie
 */
@Component("compareUtil")
@Slf4j
public class ComparedDecisionRouteService implements DecisionTypeService {

    private static final int PROPERTY_SIZE = 3;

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
                        log.error("loan-util.util.DecisionRoute.getDecisionResult: 不支持" + mid + "操作");
                        return false;
                }
            } catch (Exception e) {
                log.error("loan-util.util.DecisionRoute.getDecisionResult: properties列表内字符串转化整数出错", e);
                return false;
            }
        }
        log.error("loan-util.util.DecisionRoute.getDecisionResult: properties出错");
        return false;
    }

    private String getMapProps(Map<String, Object> map, String key) {
        if (key.contains("$")) {
            if (map.get(key.substring(1, key.length())) == null) {
                log.warn("loan-util.util.DecisionRoute.getDecisionResult: map的" + key + "不能为空");
                return null;
            } else {
                return map.get(key.substring(1, key.length())).toString();
            }
        }
        return key;
    }
}
