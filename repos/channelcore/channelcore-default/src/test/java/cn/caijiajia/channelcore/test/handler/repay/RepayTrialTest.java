package cn.caijiajia.channelcore.test.handler.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.defaults.handle.repay.RepayTrialHandlerService;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayTrialTotalResp;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.repay.IRepayTrialService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.lendengine.common.resp.LendGetUserLendDataResp;
import com.google.common.collect.Lists;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.internal.util.reflection.Whitebox;
import org.springframework.context.ApplicationContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
public class RepayTrialTest extends PowerMockBaseTest {
    @InjectMocks
    private RepayTrialHandlerService repayTrialHandlerService;

    @Mock
    private Map map;
    @Mock
    private ILendBasicService iLendBasicService;
    @Mock
    private IRepayPlanService iRepayPlanService;
    @Mock
    private IUserService iUserService;
    @Mock
    private ApplicationContext applicationContext;
    @Mock
    private IRepayTrialService repayTrialService;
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
        LendOrder lendOrder=new LendOrder();
        lendOrder.setLoanStatus("LEND_SUCCESS");
        when(iLendBasicService, "queryBySerialAndChannel" ,any(),any()).thenReturn(lendOrder);
        when(iLendBasicService, "queryByOrderNoAndChannel" ,any(),any()).thenReturn(new LendOrder());
        List<OrderPlanResp> plans=new ArrayList<>();
        plans.add(OrderPlanResp.builder().lendStatus("LENDING").stageNo(12).exceedStatus("M0").build());
        when(iRepayPlanService, "getRepayPlan" ,any()).thenReturn(OrderInfoResp.builder().plans(plans).build());
        when(iUserService, "queryByCuidAndChannel" ,any(),any()).thenReturn(new UserInfo());
        doAnswer( invocation -> {return null; }).when(iUserService, "updateDefaultCard" ,any(),any(),any());
        when(iUserService, "queryByCuid" ,any()).thenReturn(new UserInfo());
        when(iUserService, "queryByUidAndChannel" ,any(),any()).thenReturn(new UserInfo());
        when(iUserService, "registerUser" ,any(),any(),any()).thenReturn(new UserInfo());
        when(iUserService, "queryByUid" ,any()).thenReturn(new UserInfo());
        HttpReqContextLocal.creation();
        Map<String, IRepayTrialService> repayTrialServiceMap= (Map<String, IRepayTrialService>) Whitebox.getInternalState(repayTrialHandlerService,"repayTrialServiceMap");
        repayTrialServiceMap.put("SINGLE",repayTrialService);
        RepayTrialTotalResp repayTrialTotalResp=new RepayTrialTotalResp();
        repayTrialTotalResp.setRepayAmount(0);
        when(repayTrialService, "repayTrial" ,any()).thenReturn(repayTrialTotalResp);
        repayTrialHandlerService.handle(RepayTrialRequest.builder().periodNos("12").build());

        repayTrialServiceMap.put("PAYOFF",repayTrialService);
        repayTrialHandlerService.handle(RepayTrialRequest.builder().periodNos("all").build());
        repayTrialServiceMap.put("MULTI",repayTrialService);

        plans=new ArrayList<>();
        when(iRepayPlanService, "getRepayPlan" ,any()).thenReturn(OrderInfoResp.builder().plans(plans).build());
        plans.add(OrderPlanResp.builder().lendStatus("LENDING").stageNo(1).exceedStatus("M0").build());
        plans.add(OrderPlanResp.builder().lendStatus("LENDING").stageNo(2).exceedStatus("M0").build());
        repayTrialHandlerService.handle(RepayTrialRequest.builder().periodNos("1,2").build());
    }
}

