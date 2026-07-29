package cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.impl;

import cn.caijiajia.feecalculator.common.v3.bo.OrderBo;
import cn.caijiajia.feecalculator.common.v3.bo.TrialDeductBo;
import cn.caijiajia.feecalculator.service.CommonBaseTest;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;

import java.util.List;

import static org.junit.Assert.*;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/12/18 18:07
 */
public class RechargeDeductDistributionServiceImplTest extends CommonBaseTest {
    @InjectMocks
    RechargeDeductDistributionServiceImpl rechargeDeductDistributionService;
    public static final String  COMMON_REPAY_TRIAL = "repaytrialbank";
    @Test
    public void orderTotalLeftAmount() {
        OrderBo orderBo = loadTestObj(COMMON_REPAY_TRIAL, "order_bo_income_adjust_amount.json", OrderBo.class);
        TrialDeductBo trialDeductBo = new TrialDeductBo();
        trialDeductBo.setTrialAmount(200);
        List<ComponentsEnum> repayComponents = Lists.newArrayList(ComponentsEnum.PRINCIPAL);
        rechargeDeductDistributionService.getIncomeAdjustAmountInfoMap(orderBo, trialDeductBo, repayComponents, null);

    }

    @Test
    public void orderTotalLeftAmount2() {
        OrderBo orderBo = loadTestObj(COMMON_REPAY_TRIAL, "order_bo.json", OrderBo.class);
        TrialDeductBo trialDeductBo = new TrialDeductBo();
        trialDeductBo.setTrialAmount(200);
        List<ComponentsEnum> repayComponents = Lists.newArrayList(ComponentsEnum.PRINCIPAL);
        rechargeDeductDistributionService.getIncomeAdjustAmountInfoMap(orderBo, trialDeductBo, repayComponents, null);

    }



}