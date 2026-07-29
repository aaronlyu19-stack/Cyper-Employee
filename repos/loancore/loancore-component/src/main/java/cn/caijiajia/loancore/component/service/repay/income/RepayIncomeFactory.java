package cn.caijiajia.loancore.component.service.repay.income;

import cn.caijiajia.loancore.component.service.repay.trial.RepayIncomeImplType;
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
public class RepayIncomeFactory {

    @Autowired
    @Qualifier("repayIncomeServiceMap")
    private Map<RepayIncomeImplType, IPackageRepayIncomeService> repayCalculatorServiceMap;

    public IPackageRepayIncomeService getRepayIncomeService(RepayIncomeImplType repayIncomeImplType) {
        return repayCalculatorServiceMap.get(repayIncomeImplType);
    }

}
