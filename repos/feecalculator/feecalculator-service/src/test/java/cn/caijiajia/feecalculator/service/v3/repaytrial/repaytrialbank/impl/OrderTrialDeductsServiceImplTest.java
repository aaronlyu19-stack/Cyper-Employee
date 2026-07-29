package cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.impl;

import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.OrderBo;
import cn.caijiajia.feecalculator.service.CommonBaseTest;
import org.junit.Test;
import org.mockito.InjectMocks;

import static org.junit.Assert.*;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/12/18 17:34
 */
public class OrderTrialDeductsServiceImplTest extends CommonBaseTest {

    @InjectMocks
    OrderTrialDeductsServiceImpl orderTrialDeductsService;
    public static final String  COMMON_REPAY_TRIAL = "repaytrialbank";
    @Test
    public void orderTotalLeftAmount() {
        OrderBo orderBo = loadTestObj(COMMON_REPAY_TRIAL, "order_bo.json", OrderBo.class);
        orderTrialDeductsService.orderTotalLeftAmount(orderBo);

    }
}