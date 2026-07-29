package cn.caijiajia.channelcore.test.handler.repay;

import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.channelcore.dal.mybatis.model.*;
import cn.caijiajia.channelcore.difference.defaults.handle.repay.RepaySubmitHandlerService;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.repay.IRepaySubmitService;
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
public class RepaySubmitTest extends PowerMockBaseTest {
    @InjectMocks
    private RepaySubmitHandlerService repaySubmitHandlerService;

    @Mock
    private Map map;
    @Mock
    private IRepayBasicService iRepayBasicService;
    @Mock
    private ILendBasicService iLendBasicService;
    @Mock
    private IRepayPlanService iRepayPlanService;
    @Mock
    private IUserService iUserService;
    @Mock
    private ICardBasicService iCardBasicService;
    @Mock
    private ApplicationContext applicationContext;
    @Mock
    private IRepaySubmitService repaySubmitService;
    @Test
    public void handle() throws Exception {
       
        when(iRepayBasicService, "updateStatusAndMessageBySerialAndChannelAndOrderNo" ,any(),any(),any(),any(),any()).thenReturn(1);
        doAnswer( invocation -> {return null; }).when(iRepayBasicService, "saveRepayOrder" ,any());
        when(iRepayBasicService, "queryBySerialAndChannel" ,any(),any()).thenReturn(null);
        when(iRepayBasicService, "queryByInnerSerial" ,any()).thenReturn(new RepayOrder());
        when(iRepayBasicService, "updateInnerSerialBySerialAndChannelAndOrderNo",any(),any(),any(),any()).thenReturn(1);
        when(iRepayBasicService, "updateStatusAndMessageByInnerSerial" ,any(),any(),any()).thenReturn(1);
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
        when(iUserService, "queryByCuidAndChannel" ,any(),any()).thenReturn(new UserInfo());
        doAnswer( invocation -> {return null; }).when(iUserService, "updateDefaultCard" ,any(),any(),any());
        when(iUserService, "queryByCuid" ,any()).thenReturn(new UserInfo());
        when(iUserService, "queryByUidAndChannel" ,any(),any()).thenReturn(new UserInfo());
        when(iUserService, "registerUser" ,any(),any(),any()).thenReturn(new UserInfo());
        when(iUserService, "queryByUid" ,any()).thenReturn(new UserInfo());
        BindCard bindCard=new BindCard();
        bindCard.setSignStatus("Y");
        bindCard.setBankCardNo("123");
        when(iCardBasicService, "queryByCuidAndChannelAndCardNo" ,any(),any(),any()).thenReturn(bindCard);
        when(iCardBasicService, "getCardByCardNo" ,any()).thenReturn(new CardWrapper());
        when(iCardBasicService, "getCardByCardId" ,any()).thenReturn(new CardWrapper());
        when(iCardBasicService, "getUserCards" ,any(),any(),any(),any()).thenReturn(Lists.newArrayList());
        HttpReqContextLocal.creation();
        Map<String, IRepaySubmitService> repaySubmitServiceMap= (Map<String, IRepaySubmitService>) Whitebox.getInternalState(repaySubmitHandlerService,"repaySubmitServiceMap");
        List<OrderPlanResp> plans=new ArrayList<>();
        plans.add(OrderPlanResp.builder().lendStatus("LENDING").stageNo(12).exceedStatus("M0").build());
        when(iRepayPlanService, "getRepayPlan" ,any()).thenReturn(OrderInfoResp.builder().plans(plans).build());
        repaySubmitServiceMap.put("SINGLE",repaySubmitService);
        when(repaySubmitService, "repaySubmit" ,any()).thenReturn(null);
        repaySubmitHandlerService.handle(RepaySubmitRequest.builder().periodNos("12").build());
        repaySubmitServiceMap.put("PAYOFF",repaySubmitService);
        repaySubmitHandlerService.handle(RepaySubmitRequest.builder().periodNos("all").build());
        repaySubmitServiceMap.put("MULTI",repaySubmitService);

        plans=new ArrayList<>();
        when(iRepayPlanService, "getRepayPlan" ,any()).thenReturn(OrderInfoResp.builder().plans(plans).build());
        plans.add(OrderPlanResp.builder().lendStatus("LENDING").stageNo(1).exceedStatus("M0").build());
        plans.add(OrderPlanResp.builder().lendStatus("LENDING").stageNo(2).exceedStatus("M0").build());
        repaySubmitHandlerService.handle(RepaySubmitRequest.builder().periodNos("1,2").build());
    }
}

