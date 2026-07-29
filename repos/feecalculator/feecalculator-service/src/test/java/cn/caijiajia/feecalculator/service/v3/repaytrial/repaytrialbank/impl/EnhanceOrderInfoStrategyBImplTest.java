package cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.impl;

import cn.caijiajia.feecalculator.common.constant.TrialSceneEnum;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.service.CommonBaseTest;
import org.junit.Test;
import org.mockito.InjectMocks;

import static cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.impl.EnhanceOrderInfoStrategyAImplTest.COMMON_REPAY_TRIAL;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/12/15 18:26
 */
public class EnhanceOrderInfoStrategyBImplTest extends CommonBaseTest {

    @InjectMocks
    EnhanceOrderInfoStrategyBImpl enhanceOrderInfoStrategyB;
    @Override
    public void initData() {

    }
    @Test
    public void doStrategy() {
        OrderInfoBo orderInfoBo = loadTestObj(COMMON_REPAY_TRIAL, "order_info_bo_b.json", OrderInfoBo.class);
        String trialScene = TrialSceneEnum.INCOME.name();
        enhanceOrderInfoStrategyB.doStrategy(orderInfoBo, 269225, trialScene);
    }
}