package cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.impl;

import cn.caijiajia.feecalculator.common.constant.TrialSceneEnum;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.service.CommonBaseTest;
import org.junit.Test;
import org.mockito.InjectMocks;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/12/18 17:24
 */
public class EnhanceOrderInfoStrategyFImplTest extends CommonBaseTest {

    @InjectMocks
    EnhanceOrderInfoStrategyFImpl enhanceOrderInfoStrategyF;
    public static final String  COMMON_REPAY_TRIAL = "repaytrialbank";
    @Test
    public void doStrategy() {
        OrderInfoBo orderInfoBo = loadTestObj(COMMON_REPAY_TRIAL, "order_info_bo.json", OrderInfoBo.class);
        String trialScene = TrialSceneEnum.INCOME.name();
        enhanceOrderInfoStrategyF.doStrategy(orderInfoBo, 269225, trialScene);
    }

}