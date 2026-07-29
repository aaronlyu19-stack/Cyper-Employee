package cn.caijiajia.channelcore.test.handler.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.defaults.handle.repay.RepayPlanHandlerService;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.lendengine.common.resp.LendGetUserLendDataResp;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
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
public class RepayPlanTest extends PowerMockBaseTest {
    @InjectMocks
    private RepayPlanHandlerService repayPlanHandlerService;

    @Mock
    private ILendBasicService iLendBasicService;
    @Mock
    private IRepayPlanService iRepayPlanService;
    @Mock
    private IUserService iUserService;
    @Mock
    private ConfigsUtil configsUtil;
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
        lendOrder.setUpdatedAt(new Date());
        when(iLendBasicService, "queryBySerialAndChannel" ,any(),any()).thenReturn(lendOrder);
        when(iLendBasicService, "queryByOrderNoAndChannel" ,any(),any()).thenReturn(new LendOrder());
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

        when(iRepayPlanService, "getRepayPlan" ,any()).thenReturn(orderInfoResp);
        when(iUserService, "queryByCuidAndChannel" ,any(),any()).thenReturn(new UserInfo());
        doAnswer( invocation -> {return null; }).when(iUserService, "updateDefaultCard" ,any(),any(),any());
        when(iUserService, "queryByCuid" ,any()).thenReturn(new UserInfo());
        when(iUserService, "queryByUidAndChannel" ,any(),any()).thenReturn(new UserInfo());
        when(iUserService, "registerUser" ,any(),any(),any()).thenReturn(new UserInfo());
        when(iUserService, "queryByUid" ,any()).thenReturn(new UserInfo());
        when(configsUtil, "getEgressMapping" ).thenReturn(Maps.newHashMap());
        when(configsUtil, "getMobileWhiteList" ).thenReturn(Maps.newHashMap());
        when(configsUtil, "getChannelBusinessType" ,any()).thenReturn(new String());
        when(configsUtil, "getChannelLendSource" ,any()).thenReturn(new String());
        when(configsUtil, "getChannelParam" ,any()).thenReturn(new JSONObject());
        HttpReqContextLocal.creation();
        repayPlanHandlerService.handle(new RepayPlanRequest());
    }
}

