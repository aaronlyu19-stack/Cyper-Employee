package cn.caijiajia.channelcore.test.handler.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.defaults.handle.repay.RepayQueryHandlerService;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.lendengine.common.resp.LendGetUserLendDataResp;
import com.google.common.collect.Lists;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Date;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.doAnswer;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <p>
 * </p>
 *
 * @author xun.wang
 * @since 2020-11-06 11:45:39
 */
@Ignore
public class RepayQueryTest extends PowerMockBaseTest {
    @InjectMocks
    private RepayQueryHandlerService repayQueryHandlerService;

    @Mock
    private ILendBasicService iLendBasicService;
    @Mock
    private IRepayBasicService iRepayBasicService;
    @Mock
    private IRepayPlanService iRepayPlanService;
    @Mock
    private IUserService iUserService;
    @Test
    public void handle() throws Exception {
        when(iLendBasicService, "queryByOrderNo" ,any()).thenReturn(new LendOrder());
        when(iLendBasicService, "queryLendingOrdersByUid" ,any()).thenReturn(Lists.newArrayList());
        when(iLendBasicService, "queryExtBySerialAndChannel" ,any(),any()).thenReturn(new LendOrderExt());
        doAnswer( invocation -> {return null; }).when(iLendBasicService, "updateStatusAndMessageByOrderNo" ,any(),any(),any());
        when(iLendBasicService, "dealLendResult" ,any()).thenReturn(new LendOrder());
        when(iLendBasicService, "getUserLendData" ,any(),any()).thenReturn(new LendGetUserLendDataResp());
        doAnswer( invocation -> {return null; }).when(iLendBasicService, "saveLendOrder" ,any());
        doAnswer( invocation -> {return null; }).when(iLendBasicService, "updateOrderNoAndStatusBySerialAndChannel" ,any(),any(),any(),any());
        doAnswer( invocation -> {return null; }).when(iLendBasicService, "updateStatusAndMessageBySerialAndChannel" ,any(),any(),any(),any());
        when(iLendBasicService, "queryBySerialAndChannel" ,any(),any()).thenReturn(new LendOrder());
        when(iLendBasicService, "queryByOrderNoAndChannel" ,any(),any()).thenReturn(new LendOrder());
        when(iRepayBasicService, "updateStatusAndMessageBySerialAndChannelAndOrderNo" ,any(),any(),any(),any(),any()).thenReturn(1);
        doAnswer( invocation -> {return null; }).when(iRepayBasicService, "saveRepayOrder" ,any());
        RepayOrder repayOrder=new RepayOrder();
        repayOrder.setUpdatedAt(new Date());
        repayOrder.setStages("[1,2]");
        when(iRepayBasicService, "queryBySerialAndChannel" ,any(),any()).thenReturn(repayOrder);
        when(iRepayBasicService, "queryByInnerSerial" ,any()).thenReturn(new RepayOrder());
        when(iRepayBasicService, "updateInnerSerialBySerialAndChannelAndOrderNo" ,any(),any(),any(),any()).thenReturn(1);
        when(iRepayBasicService, "updateStatusAndMessageByInnerSerial" ,any(),any(),any()).thenReturn(1);
        OrderInfoResp orderInfoResp = new OrderInfoResp();
        OrderPlanResp planResp=new OrderPlanResp();
        planResp.setStageNo(1);
        planResp.setLendStatus("PAY_OFF");
        planResp.setRepaymentDate(new Date());
        planResp.setAmount(100000);
        planResp.setLeftAmount(80000);
        planResp.setPrincipal(1000);
        planResp.setLeftPrincipal(80000);
        planResp.setLeftFee(800);
        planResp.setFee(800);
        planResp.setLeftInterest(800);
        planResp.setInterest(800);
        planResp.setLeftPrepaymentFee(800);
        planResp.setPrepaymentFee(800);
        planResp.setWarrantyFee(800);
        planResp.setLeftWarrantyFee(800);
        planResp.setLateFee(800);
        planResp.setLeftLateFee(800);
        planResp.setExceedStatus("M0");
        orderInfoResp.setPlans(Lists.newArrayList(planResp));
        orderInfoResp.setLendStatus("LENDING");
        when(iRepayPlanService,"getRepayPlan",any()).thenReturn(orderInfoResp);
        when(iUserService, "queryByCuidAndChannel" ,any(),any()).thenReturn(new UserInfo());
        doAnswer( invocation -> {return null; }).when(iUserService, "updateDefaultCard" ,any(),any(),any());
        when(iUserService, "queryByCuid" ,any()).thenReturn(new UserInfo());
        when(iUserService, "queryByUidAndChannel" ,any(),any()).thenReturn(new UserInfo());
        when(iUserService, "registerUser" ,any(),any(),any()).thenReturn(new UserInfo());
        when(iUserService, "queryByUid" ,any()).thenReturn(new UserInfo());
        HttpReqContextLocal.creation();
        repayOrder.setStatus("PROCESSING");
        repayQueryHandlerService.handle(new RepayQueryRequest());

        repayOrder.setStatus("SUBMIT_FAIL");
        repayQueryHandlerService.handle(new RepayQueryRequest());

        repayOrder.setStatus("CREATED");
        repayQueryHandlerService.handle(new RepayQueryRequest());

        repayOrder.setStatus("REPAY_SUCCESS");
        repayQueryHandlerService.handle(new RepayQueryRequest());
    }
}

