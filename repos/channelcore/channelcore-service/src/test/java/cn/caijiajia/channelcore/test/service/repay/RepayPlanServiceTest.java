package cn.caijiajia.channelcore.test.service.repay;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayPlanServiceImpl;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <p>
 * </p>
 *
 * @author xun.wang
 * @since 2020-11-06 12:05:28
 */
@Ignore
public class RepayPlanServiceTest  {
    @InjectMocks
    private RepayPlanServiceImpl repayPlanServiceImpl;

    @Mock
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Mock
    private LoanDelegator loanDelegator;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void getRepayPlan() throws Exception {
        LendOrderExt orderExt=new LendOrderExt();

        when(lendOrderExtWrapMapper,"queryExtByOrderNo", any()).thenReturn(orderExt);
        StageOrdersResp stageOrdersResp=new StageOrdersResp();
        OrdersInfo o=new OrdersInfo();
        o.setAccountNo("1");
        o.setPrincipal(1111);
        o.setStage(11);

        OrdersInfo.PlanInfo planInfo=new OrdersInfo.PlanInfo();
        planInfo.setPrincipal(11);

        o.setPlanInfoList(Lists.newArrayList(planInfo));

        stageOrdersResp.setOrdersInfoList(Lists.newArrayList(o));
        when(loanDelegator,"getOrdersInfo",any(), any(), any(), any()).thenReturn(stageOrdersResp);

        RepayPlanReq planReq=new RepayPlanReq();
        planReq.setOrderNo("1234567890");
        repayPlanServiceImpl.getRepayPlan(planReq);
    }

    @Test
    public void dealTransferPayOffPlanResp() {
        OrderPlanResp orderPlanResp = new OrderPlanResp();
        orderPlanResp.setPrincipal(100000);
        orderPlanResp.setPaidFee(0);
        orderPlanResp.setPaidPrepaymentFee(0);
        orderPlanResp.setPaidWarrantyFee(100);
        orderPlanResp.setPaidLateFee(0);
        orderPlanResp.setPaidCompoundInterest(0);
        orderPlanResp.setPaidInterest(0);
        repayPlanServiceImpl.dealSoldPayOffPlanResp(orderPlanResp);
    }
}

