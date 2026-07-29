package cn.caijiajia.feecalculator.service.repaytrial.impl;

import cn.caijiajia.feecalculator.common.bo.RepayTrialPlanBo;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialOrder;
import cn.caijiajia.feecalculator.service.repaytrial.EarlySettleCalculatorMethod;
import cn.caijiajia.feecalculator.service.repaytrial.RepayTrialService;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 全收计算规则，对客不减免
 *
 * @author zhangxin
 * @date 2019-12-09 10:44
 */
@Service
public class EarlySettleByFullImpl implements EarlySettleCalculatorMethod {

    @Override
    public void earlySettleCalculator(RepayTrialOrder originalOrder, Date repayDate, List<RepayTrialPlanBo> repayTrialPlanBoList, boolean changeRepayAmount, boolean isBill) {
        distributeBankFee(originalOrder, repayTrialPlanBoList, changeRepayAmount);
    }




}
