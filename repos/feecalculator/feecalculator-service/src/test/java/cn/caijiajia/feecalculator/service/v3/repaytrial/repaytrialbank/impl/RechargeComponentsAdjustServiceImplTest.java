package cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.impl;

import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.feecalculator.client.bankgateway.BankGateWayClient;
import cn.caijiajia.feecalculator.common.v3.bo.OrderBo;
import cn.caijiajia.feecalculator.service.CommonBaseTest;
import cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.OrderInfoEnhanceService;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.Date;

import static org.junit.Assert.*;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/12/18 18:40
 */
public class RechargeComponentsAdjustServiceImplTest extends CommonBaseTest {
    @InjectMocks
    RechargeComponentsAdjustServiceImpl RechargeComponentsAdjustServiceImpl;

    @Mock
    private BankGateWayClient bankGateWayClient;

    public static final String  COMMON_REPAY_TRIAL = "repaytrialbank";

    @Override
    public void initData() {
        Mockito.when(bankGateWayClient.commonTrial(Mockito.any())).thenReturn(loadTestObj(COMMON_REPAY_TRIAL, "common_repay_trial_resp.json", CommonRepayTrialResp.class));
    }

    @Test
    public void doComponentsAdjust() {
        OrderBo orderBo = loadTestObj(COMMON_REPAY_TRIAL, "order_bo_income_adjust_amount.json", OrderBo.class);
        RechargeComponentsAdjustServiceImpl.doComponentsAdjust(orderBo, 100, new Date(), false, new ArrayList<>());
    }

    @Test
    public void enhanceOrderInfo() {
        OrderBo orderBo = loadTestObj(COMMON_REPAY_TRIAL, "order_bo_recharge_components_adjust.json", OrderBo.class);
        RechargeComponentsAdjustServiceImpl.enhanceOrderInfo(orderBo);
    }
}