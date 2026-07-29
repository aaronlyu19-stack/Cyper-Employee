package cn.caijiajia.repayengine.service.common.impl;

import cn.caijiajia.repayengine.common.enums.DecisionRouteEnum;
import cn.caijiajia.repayengine.service.common.DecisionTypeService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @desc：TODO
 * @date：2019-07-23 10:59
 * @author：lujie
 */
@Component("randomUtil")
@Slf4j
public class RandomDecisionRouteService implements DecisionTypeService {

    private static final int PROPERTY_SIZE = 2;

    public boolean getResult(Map<String, Object> map, JSONObject jsonObject) {
        List<Object> properties = jsonObject.getJSONArray(DecisionRouteEnum.PROPERTIES.getValue());
        if (!CollectionUtils.isEmpty(properties) && properties.size() == PROPERTY_SIZE) {
            String restPercent = properties.get(0).toString();
            String percent = properties.get(1).toString();
            if (restPercent == null || percent == null) {
                log.error("loan-util.util.DecisionRoute.getDecisionResult: 随机分配比例不能为空");
                return false;
            }
            if (Double.parseDouble(restPercent) == 0) {
                log.error("loan-util.util.DecisionRoute.getDecisionResult: 剩余百分比的不能为0");
                return false;
            }
            double random = Math.random();
            return random < (Double.parseDouble(percent) / Double.parseDouble(restPercent));
        }
        log.error("loan-util.util.DecisionRoute.getDecisionResult: properties出错");
        return false;
    }
}
