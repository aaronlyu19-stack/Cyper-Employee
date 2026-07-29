package cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.impl;

import cn.caijiajia.feecalculator.common.v3.bo.BankComponentAmount;
import cn.caijiajia.feecalculator.common.v3.bo.BankStagePlan;
import cn.caijiajia.feecalculator.common.v3.bo.OrderBo;
import cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.RepayTrialTypeEnum;
import cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.TrialDeductsService;
import org.springframework.stereotype.Service;

/**
 * <pre>
 *
 * </pre>
 * Created by maxinyu on 2021-04-14.
 */
@Service
public class RechargeTrialDeductsServiceImpl implements TrialDeductsService {

    public static final String TRIAL_DEDUDT = "trialDeducts";

    @Override
    public String getRepayTrialType() {
        return RepayTrialTypeEnum.RETURN_BANK.name().concat("_").concat(TRIAL_DEDUDT);
    }

    @Override
    public int orderTotalLeftAmount(OrderBo orderBo) {
        int totalLeftAmount = 0;
        for (BankStagePlan bankStagePlan : orderBo.getBankRepayPlans()) {
            int leftAmount = bankStagePlan.getComponentAmountMap().values().stream().mapToInt(BankComponentAmount::getRepayAmount).sum();
            totalLeftAmount += leftAmount;
        }
        return totalLeftAmount;
    }
}
