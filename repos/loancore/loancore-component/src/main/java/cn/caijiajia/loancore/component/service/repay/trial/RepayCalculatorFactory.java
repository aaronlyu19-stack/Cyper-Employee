package cn.caijiajia.loancore.component.service.repay.trial;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/9/12 6:41 PM
 */
@Component
public class RepayCalculatorFactory {

    @Autowired
    @Qualifier("repayCalculatorServiceMap")
    private Map<RepayTrialType, IRepayCalculatorService> repayCalculatorServiceMap;

    public IRepayCalculatorService getRepayCalculatorService(RepayTrialType repayTrialEnum) {
        return repayCalculatorServiceMap.get(repayTrialEnum);
    }

}
