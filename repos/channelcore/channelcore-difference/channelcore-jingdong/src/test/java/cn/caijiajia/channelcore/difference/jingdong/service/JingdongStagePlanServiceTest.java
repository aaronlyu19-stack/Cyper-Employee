package cn.caijiajia.channelcore.difference.jingdong.service;

import cn.caijiajia.channelcore.constants.enums.Indicator;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import java.util.Date;

import static org.junit.Assert.*;

/**
 * @author wuxiaoxing
 * @date 2024/12/14 11:19
 */
public class JingdongStagePlanServiceTest {

    @InjectMocks
    private JingdongStagePlanService stagePlanService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void convertPlanStatus() {
        OrderPlanResp orderPlanResp = new OrderPlanResp();
        orderPlanResp.setSoldPayoff(Indicator.Y.name());
        stagePlanService.convertPlanStatus(orderPlanResp);
    }

    @Test
    public void repaymentRealTime() {
        OrderPlanResp orderPlanResp = new OrderPlanResp();
        orderPlanResp.setSoldPayoff(Indicator.Y.name());
        orderPlanResp.setSoldPayoffTime(new Date());
        stagePlanService.repaymentRealTime(orderPlanResp);
    }
}