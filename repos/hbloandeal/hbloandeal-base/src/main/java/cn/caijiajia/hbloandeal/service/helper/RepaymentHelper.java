package cn.caijiajia.hbloandeal.service.helper;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.util.decision.DecisionRoute;
import cn.caijiajia.loanproduct.common.constant.ErrorResponseConstants;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * Created by huchaofeng on 2017/5/16.
 */
@Component
@Slf4j
public class RepaymentHelper {

    @Autowired
    private Configs configs;

    @Autowired
    private DecisionRoute decisionRoute;

    public void isAvailableRepay() {
        if (configs.getAvailableRepayTime() != null) {
            DateTime now = new DateTime(new Date());
            Map<String, Object> params = new HashMap<>();
            params.put("hourOfDay", now.getHourOfDay());
            params.put("minuteOfHour", now.getMinuteOfHour());
            String resultStr = decisionRoute.getDecisionResult(params, configs.getAvailableRepayTime());
            if (StringUtils.isNotEmpty(resultStr)) {
                log.info("RepaymentService is not available, cause:" + resultStr);
                throw new CjjClientException(ErrorResponseConstants.REPAYMENT_TIME_ERROR_CODE, resultStr);
            }
        }
    }
}
