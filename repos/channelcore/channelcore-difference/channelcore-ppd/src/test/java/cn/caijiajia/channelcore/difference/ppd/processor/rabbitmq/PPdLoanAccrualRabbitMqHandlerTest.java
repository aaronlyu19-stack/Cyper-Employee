package cn.caijiajia.channelcore.difference.ppd.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.ppd.entity.mqdto.PPdRepayPlanNotifyBo;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdNotifOutDTO;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.LoanAccrualRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditQueryServiceImpl;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayPlanServiceImpl;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/12/11 14:12
 */
public class PPdLoanAccrualRabbitMqHandlerTest {

    @Mock
    private LendBasicServiceImpl lendBasicService;

    @Mock
    private CreditQueryServiceImpl creditQueryServiceImpl;

    @Mock
    private RepayPlanServiceImpl repayPlanService;

    @Mock
    private RepayBasicServiceImpl repayBasicServiceImpl;

    @Mock
    private CommonService commonService;

    @InjectMocks
    private PPdLoanAccrualRabbitMqHandler ppdLoanAccrualRabbitMqHandler;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void verifyParameter() {
    }

    @Test
    public void handle() {
        // Mock input
        LoanAccrualRabbitMqRequest request = new LoanAccrualRabbitMqRequest();
        List<String> orderNos = new ArrayList<>();
        orderNos.add("order1");
        orderNos.add("order2");
        request.setOrderNos(orderNos);
        request.setChannel("channel1");

        // Mock output
        List<String> orderList = new ArrayList<>();
        orderList.add("order1");
        orderList.add("order2");

        LendOrder lendOrder1 = new LendOrder();
        lendOrder1.setOrderNo("order1");
        lendOrder1.setChannel("channel1");
        lendOrder1.setLoanStatus("LEND_SUCCESS");
        lendOrder1.setUpdatedAt(new Date());
        lendOrder1.setLendDate(new Date());

        LendOrder lendOrder2 = new LendOrder();
        lendOrder2.setOrderNo("order2");
        lendOrder2.setChannel("channel1");
        lendOrder2.setLoanStatus("PAY_OFF");
        lendOrder2.setUpdatedAt(new Date());
        lendOrder2.setLendDate(new Date());

        Mockito.when(lendBasicService.queryByOrderNoAndChannel(Mockito.anyString(), Mockito.anyString())).thenReturn(lendOrder1);
        Mockito.when(lendBasicService.queryByOrderNoAndChannel(Mockito.anyString(), Mockito.anyString())).thenReturn(lendOrder2);

        UserApply userApply = new UserApply();
        userApply.setSerial("serial1");
        Mockito.when(creditQueryServiceImpl.getUserApply(Mockito.anyString(), Mockito.anyString())).thenReturn(userApply);

        RepayPlanReq repayPlanReq = RepayPlanReq.builder()
                .serial("serial1")
                .channel("channel1")
                .build();

        OrderInfoResp orderInfoResp = new OrderInfoResp();
        orderInfoResp.setPlans(new ArrayList<>());
        orderInfoResp.setAnnualFeeRate(new BigDecimal(36));
        Mockito.when(repayPlanService.getRepayPlan(Mockito.any())).thenReturn(orderInfoResp);

        OrderPlanResp orderPlanResp = new OrderPlanResp();
        PPdRepayPlanNotifyBo.PlanInfo planInfo = new PPdRepayPlanNotifyBo.PlanInfo();
        List<PPdRepayPlanNotifyBo.PlanInfo> notifyPlan = new ArrayList<>();
        notifyPlan.add(planInfo);
        PPdRepayPlanNotifyBo notify = PPdRepayPlanNotifyBo.builder()
                .orderNo("serial1")
                .loanNo("serial1")
                .bankCard("bankCard1")
                .openBank("bankName1")
                .canPrepay(1)
                .repaymentPlan(notifyPlan)
                .canPrepayTime(new Date().getTime())
                .orderRate(0.05F)
                .build();

        PPdNotifOutDTO outDto = new PPdNotifOutDTO();
        outDto.setCode(200);
        Mockito.when(commonService.egressPost(Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.any()))
                .thenReturn(outDto);

        // Execute the method to be tested
        RabbitMqProcessResponse result = ppdLoanAccrualRabbitMqHandler.handle(request);

    }

    @Test
    public void convertToDo() {
    }

    @Test
    public void convertToDto() {
    }
}