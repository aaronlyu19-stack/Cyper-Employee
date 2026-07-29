package cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.impl;

import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.feecalculator.client.bankgateway.BankGateWayClient;
import cn.caijiajia.feecalculator.common.constant.TrialSceneEnum;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.service.CommonBaseTest;
import cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.OrderInfoEnhanceService;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.springframework.test.util.ReflectionTestUtils;


/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/12/18 16:00
 */
public class EnhanceOrderInfoStrategyCImplTest extends CommonBaseTest {
    @InjectMocks
    EnhanceOrderInfoStrategyCImpl enhanceOrderInfoStrategyC;
    @Spy
    private OrderInfoEnhanceService orderInfoEnhanceService;

    @Mock
    private BankGateWayClient bankGateWayClient;

    public static final String  COMMON_REPAY_TRIAL = "repaytrialbank";

    @Override
    public void initData() {
        Mockito.when(bankGateWayClient.commonTrial(Mockito.any())).thenReturn(loadTestObj(COMMON_REPAY_TRIAL, "common_repay_trial_resp.json", CommonRepayTrialResp.class));
        ReflectionTestUtils.setField(orderInfoEnhanceService, "bankGateWayClient", bankGateWayClient);
    }

    @Test
    public void doStrategy() {
        OrderInfoBo orderInfoBo = loadTestObj(COMMON_REPAY_TRIAL, "order_info_bo_c.json", OrderInfoBo.class);
        String trialScene = TrialSceneEnum.INCOME.name();
        enhanceOrderInfoStrategyC.doStrategy(orderInfoBo, 269225, trialScene);
    }

}