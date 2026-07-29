package cn.caijiajia.channelcore.difference.bairong.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.bairong.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.bairong.entity.mqdto.BairongNotifOutDTO;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class BairongRepayengineResultRabbitMqHandlerTest extends PowerMockBaseTest {

    @InjectMocks
    BairongRepayengineResultRabbitMqHandler bairongRepayengineResultRabbitMqHandler;
    @Mock
    private Configs configs;
    @Mock
    private IUserService userService;
    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private IRepayPlanService repayPlanService;
    @Mock
    private CommonService commonService;
    @Mock
    private ICardBasicService cardBasicService;
    @Mock
    private IRepayBasicService repayBasicService;

    @Test
    public void verifyParameter() {
        bairongRepayengineResultRabbitMqHandler.verifyParameter(new RepayApplyResultMsg());
    }

    @Test
    public void handle() {
        HttpReqContextLocal.creation();


        RepayApplyResultMsg repayApplyResultMsg=new RepayApplyResultMsg();
        repayApplyResultMsg.setSuccessAmount(100000);

        List<PlanRepayDetail> repayDetailList = Lists.newArrayList();
        PlanRepayDetail planRepayDetail = new PlanRepayDetail();
        planRepayDetail.setRepayAmount(1000);
        planRepayDetail.setStagePlanNo("123");
        planRepayDetail.setOrderNo("1");
        planRepayDetail.setDeductStatus(DeductStatus.DEDUCT_SUCCESS);
        repayDetailList.add(planRepayDetail);
        repayApplyResultMsg.setRepayDetailList(repayDetailList);
        repayApplyResultMsg.setRepayWay(RepayWay.MANUAL_DEDUCT);
        repayApplyResultMsg.setFinishedTime(new Date());


        LendOrder lendOrder = new LendOrder();
        lendOrder.setSerial("10000001");
        lendOrder.setOrderNo("1");
        try {
            //1
            when(lendBasicService, "queryByOrderNoAndChannel", any(),any()).thenReturn(lendOrder);

            //2
            OrderInfoResp orderInfoResp =new OrderInfoResp();
            List<OrderPlanResp> plans=new ArrayList<>();
            OrderPlanResp orderPlanResp=new OrderPlanResp();
            orderPlanResp.setStagePlanNo("123");
            orderPlanResp.setLendStatus("THIRD_PAYING");
            orderPlanResp.setExceedStatus("M0");
            orderPlanResp.setAmount(1212);
            orderPlanResp.setPrincipal(121);
            orderPlanResp.setFee(21212);
            orderPlanResp.setInterest(221);
            orderPlanResp.setPrepaymentFee(22121);
            orderPlanResp.setWarrantyFee(212);
            orderPlanResp.setLeftAmount(212);
            orderPlanResp.setLeftPrincipal(212);
            orderPlanResp.setLeftFee(212);
            orderPlanResp.setLeftInterest(21);
            orderPlanResp.setLeftPrepaymentFee(2);
            orderPlanResp.setLeftWarrantyFee(2);
            orderPlanResp.setRepaymentDate(DateUtil.getNewDate());
            orderPlanResp.setStageNo(1);
            orderPlanResp.setDeductType("MANUAL_REPAY");
            plans.add(orderPlanResp);
            orderInfoResp.setPlans(plans);
            orderInfoResp.setLendStatus(StageOrderStatus.PAY_OFF.name());
            orderInfoResp.setOrderNo("1");
            when(repayPlanService, "getRepayPlan", any()).thenReturn(orderInfoResp);

            //3
            PowerMockito.doNothing().when(lendBasicService).payOffByOrderNo(any(),any());

            }   catch (Exception e) {
            e.printStackTrace();
        }

        Mockito.when(repayBasicService.queryByInnerSerial(Mockito.any()))
                .thenAnswer(invocationOnMock -> null);

        Mockito.when(commonService.egressPost(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    BairongNotifOutDTO notifOut = new BairongNotifOutDTO();
                    notifOut.setCode(50003);
                    return notifOut;
                });

        bairongRepayengineResultRabbitMqHandler.handle(repayApplyResultMsg);
    }

    @Test
    public void manualDeducTest(){
        Mockito.when(repayBasicService.queryByInnerSerial(Mockito.any()))
                .thenAnswer(invocationOnMock -> null);

        Mockito.when(commonService.egressPost(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    BairongNotifOutDTO notifOut = new BairongNotifOutDTO();
                    notifOut.setCode(50003);
                    return notifOut;
                });

        RepayApplyResultMsg repayApplyResultMsg=new RepayApplyResultMsg();
        repayApplyResultMsg.setSuccessAmount(100000);

        List<PlanRepayDetail> repayDetailList = Lists.newArrayList();
        PlanRepayDetail planRepayDetail = new PlanRepayDetail();
        planRepayDetail.setRepayAmount(1000);
        planRepayDetail.setStagePlanNo("123");
        repayDetailList.add(planRepayDetail);
        repayApplyResultMsg.setRepayDetailList(repayDetailList);

        bairongRepayengineResultRabbitMqHandler.handle(repayApplyResultMsg);
    }

    @Before
    public void init(){

    }

    @Test
    public void convertToDo() {
        bairongRepayengineResultRabbitMqHandler.convertToDo(new RepayApplyResultMsg());
    }

    @Test
    public void convertToDto() {
        bairongRepayengineResultRabbitMqHandler.convertToDto(new Object());
    }
}