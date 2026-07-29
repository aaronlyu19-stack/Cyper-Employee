package cn.caijiajia.repayengine.service.common.impl;

import cn.caijiajia.repayengine.common.enums.DecisionRouteEnum;
import cn.caijiajia.repayengine.service.common.ReturnProcessService;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @desc：TODO
 * @date：2019-07-23 10:48
 * @author：lujie
 */
@Component("repaySpitByBankLimit")
public class RepaySpitByBankLimitService implements ReturnProcessService {
    private static final int PROPERTY_SIZE = 3;


    @Override
    public String getResult(Map<String, Object> map, JSONObject jsonObject) {
        List<Integer> amountList = Lists.newArrayList();
        List<Object> properties = jsonObject.getJSONArray(DecisionRouteEnum.PROPERTIES.getValue());
        Integer deductAmount = (Integer) map.get("deductAmount");
        Integer deductSingleLimit = null;
        if (!CollectionUtils.isEmpty(properties) && properties.size() == PROPERTY_SIZE) {
            String right = properties.get(2).toString();
            if (right.contains("$")) {
                deductSingleLimit = (Integer) map.get(right.substring(1));
            } else {
                deductSingleLimit = Integer.parseInt(right);
            }
        }

        int total = deductAmount / deductSingleLimit;
        if (deductAmount % deductSingleLimit == 0) {
            for (int i = 0; i < total; i++) {
                amountList.add(deductSingleLimit);
            }
        } else {
            for (int i = 0; i < total; i++) {
                amountList.add(deductSingleLimit);
            }
            amountList.add(deductAmount - deductSingleLimit * total);
        }


        return JSONObject.toJSONString(amountList);
    }
}
