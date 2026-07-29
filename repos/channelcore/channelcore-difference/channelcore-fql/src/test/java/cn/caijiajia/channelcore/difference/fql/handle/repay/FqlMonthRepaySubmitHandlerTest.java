package cn.caijiajia.channelcore.difference.fql.handle.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.defaults.handle.repay.RepaySubmitHandlerService;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.repay.FqlMonthRepaySubmitRequest;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.service.common.card.impl.CardBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/12/13 17:47
 */
public class FqlMonthRepaySubmitHandlerTest {

    @InjectMocks
    private FqlMonthRepaySubmitHandler fqlMonthRepaySubmitHandler;

    @Mock
    private LendBasicServiceImpl lendBasicService;

    @Mock
    private LoanDelegator loanDelegator;

    @Mock
    private CardBasicServiceImpl cardBasicService;

    @Mock
    private RepaySubmitHandlerService repaySubmitHandlerService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void verifyParameter() {
    }

    @Test
    public void handle() {
        // Mock request
        FqlMonthRepaySubmitRequest request = new FqlMonthRepaySubmitRequest();
        request.setOpenId("testOpenId");
        request.setFqlTransId("testFqlTransId");
        request.setCardIndex("testCardIndex");
        request.setRepayList("testStagePlanNo");

        // Mock lendOrderList
        List<LendOrder> lendOrderList = new ArrayList<>();
        LendOrder lendOrder = new LendOrder();
        lendOrder.setOrderNo("testOrderNo");
        lendOrder.setUid("testUid");
        lendOrder.setSerial("testSerial");
        lendOrderList.add(lendOrder);
        Mockito.when(lendBasicService.queryUnPayOffOrdersByCuidAndChannel(Mockito.anyString(), Mockito.anyString())).thenReturn(lendOrderList);
        // Mock stageOrderInfoResp
        StageOrdersResp stageOrderInfoResp = new StageOrdersResp();
        OrdersInfo ordersInfo = new OrdersInfo();
        OrdersInfo.PlanInfo planInfo = new OrdersInfo.PlanInfo();
        planInfo.setStageNo(1);
        planInfo.setStagePlanNo("testStagePlanNo");
        planInfo.setRepaymentDate(new Date());
        ordersInfo.setOrderNo("testOrderNo");
        ordersInfo.setPlanInfoList(Lists.newArrayList(planInfo));
        List<OrdersInfo> ordersInfoList = Lists.newArrayList(ordersInfo);
        stageOrderInfoResp.setOrdersInfoList(ordersInfoList);
        Mockito.when(loanDelegator.getOrdersInfo(Mockito.anyString(), Mockito.anyList(), Mockito.anyList(), Mockito.anyBoolean())).thenReturn(stageOrderInfoResp);
        // Mock bindCard
        BindCard bindCard = new BindCard();
        bindCard.setBankCardNo("testBankCardNo");
        bindCard.setMobile("testMobile");
        bindCard.setIdNo("testIdNo");
        bindCard.setName("testName");
        Mockito.when(cardBasicService.queryByCuidAndChannelAndSerial(Mockito.anyString(), Mockito.anyString(), Mockito.anyString())).thenReturn(bindCard);

        // Test handle method
        DefaultResponseBody response = fqlMonthRepaySubmitHandler.handle(request);

    }

    @Test
    public void convertToDo() {
    }

    @Test
    public void convertToDto() {
    }
}