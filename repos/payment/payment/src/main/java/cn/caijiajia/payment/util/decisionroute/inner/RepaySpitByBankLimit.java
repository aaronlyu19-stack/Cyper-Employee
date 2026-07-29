package cn.caijiajia.payment.util.decisionroute.inner;

import cn.caijiajia.loanutil.enums.DecisionRouteEnum;
import cn.caijiajia.payment.util.decisionroute.ReturnProcessUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;

/**
 * Created by xuhualong on 2017/1/22.
 */
@Component
public class RepaySpitByBankLimit implements ReturnProcessUtil {
    private static final int PROPERTY_SIZE = 3;


    @Override
    public String getResult(Map<String, Object> map, JSONObject jsonObject) {
        List<Integer> amountList = Lists.newArrayList();
        List<Object> properties = jsonObject.getJSONArray(DecisionRouteEnum.PROPERTIES.getValue());
        Integer deductAmount = (Integer) map.get("deductAmount");
        Integer deductSingleLimit = null;
        if (!CollectionUtils.isEmpty(properties) && properties.size() == PROPERTY_SIZE) {
            String right = properties.get(2).toString();
            if (right.contains("$")){
                deductSingleLimit = (Integer) map.get(right.substring(1));
            }else {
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
