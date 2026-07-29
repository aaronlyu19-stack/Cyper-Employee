package cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.impl;

import cn.caijiajia.feecalculator.common.v3.bo.OrderBo;
import cn.caijiajia.feecalculator.service.CommonBaseTest;
import org.junit.Test;
import org.mockito.InjectMocks;


/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/12/18 20:21
 */
public class RechargeTrialDeductsServiceImplTest extends CommonBaseTest {
    @InjectMocks
    RechargeTrialDeductsServiceImpl rechargeTrialDeductsService;
    public static final String  COMMON_REPAY_TRIAL = "repaytrialbank";
    @Test
    public void doStrategy() {
        OrderBo orderBo = loadTestObj(COMMON_REPAY_TRIAL, "order_bo_income_adjust_amount2.json", OrderBo.class);
        rechargeTrialDeductsService.orderTotalLeftAmount(orderBo);
    }

}