package cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.impl;

import cn.caijiajia.feecalculator.client.bankgateway.BankGateWayClient;
import cn.caijiajia.feecalculator.common.constant.TrialSceneEnum;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.service.CommonBaseTest;
import cn.caijiajia.feecalculator.service.Configs;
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
 * @Date:Create: in 2023/12/18 16:28
 */
public class EnhanceOrderInfoStrategyDImplTest extends CommonBaseTest {
    @InjectMocks
    EnhanceOrderInfoStrategyDImpl enhanceOrderInfoStrategyD;
    @Spy
    private OrderInfoEnhanceService orderInfoEnhanceService;

    @Spy
    private Configs configs;

    @Mock
    private BankGateWayClient bankGateWayClient;

    public static final String  COMMON_REPAY_TRIAL = "repaytrialbank";

    @Override
    public void initData() {
        Mockito.when(bankGateWayClient.repayTrial(Mockito.any(), Mockito.any())).thenReturn(279225);
        ReflectionTestUtils.setField(orderInfoEnhanceService, "bankGateWayClient", bankGateWayClient);
    }

    @Test
    public void doStrategy() {
        OrderInfoBo orderInfoBo = loadTestObj(COMMON_REPAY_TRIAL, "order_info_bo_D.json", OrderInfoBo.class);
        String trialScene = TrialSceneEnum.INCOME.name();
        enhanceOrderInfoStrategyD.doStrategy(orderInfoBo, 269225, trialScene);
    }
}