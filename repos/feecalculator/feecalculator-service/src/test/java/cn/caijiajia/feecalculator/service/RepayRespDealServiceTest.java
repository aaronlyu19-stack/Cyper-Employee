package cn.caijiajia.feecalculator.service;

import cn.caijiajia.feecalculator.common.constant.RepaySceneEnum;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.RepayCoupon;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentDetailByDeduct;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentOrderResult;
import cn.caijiajia.feecalculator.service.v3.repaytrial.OrderService;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertNotNull;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/5/6 10:33 AM
 */
public class RepayRespDealServiceTest extends CommonBaseTest {

    @InjectMocks
    private RepayRespDealService repayRespDealService;

    @Mock
    private OrderService orderService; // Assuming OrderService is a dependency in RepayRespDealService

    // Add more tests for other methods like orderResultUpdate, getPlanRealRepayAmount, etc.


    @Test
    public void testGetOrderResult() {
        // Setup test data
        List<RepaymentDetailByDeduct> repaymentDetails = new ArrayList<>();
        List<OrderInfoBo> repayOrder = new ArrayList<>();
        RepayCoupon repayCoupon = new RepayCoupon();
        Date repayDate = new Date();
        RepaySceneEnum repaySceneEnum = RepaySceneEnum.DUE_REPAY;

        // Call the method to test
        Map<String, RepaymentOrderResult> result = repayRespDealService.getOrderResult(repaymentDetails, repayOrder, repayCoupon, repayDate, repaySceneEnum);

        // Perform assertions
        assertNotNull("Result should not be null", result);
        // Add more assertions here to validate the result as per your logic
    }

    // Add more tests for other methods like orderResultUpdate, getPlanRealRepayAmount, etc.


    @Test
    public void getOrderResult() {
    }

    @Test
    public void calcRepayResult() {
    }

    @Test
    public void planRebateCoupDeal() {
    }

    @Test
    public void mergeResp() {
    }

    @Test
    public void buildRepayConfigResp() {
    }
}