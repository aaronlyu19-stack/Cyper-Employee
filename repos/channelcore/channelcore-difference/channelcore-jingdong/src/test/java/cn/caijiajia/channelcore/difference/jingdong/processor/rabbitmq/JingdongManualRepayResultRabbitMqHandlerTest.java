package cn.caijiajia.channelcore.difference.jingdong.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.jingdong.entity.JingdongBizInfo;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongResponseBody;
import cn.caijiajia.channelcore.entity.mqdto.ManualRepayResultInfoRabbitMqRequest;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.common.vo.StagePlanVo;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class JingdongManualRepayResultRabbitMqHandlerTest extends PowerMockBaseTest {

    @InjectMocks
    JingdongManulaRepayResultRabbitMqHandler jingdongManulaRepayResultRabbitMqHandler;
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
    private ICreditQueryService creditQueryService;

    @Test
    public void verifyParameter() {
        ManualRepayResultInfoRabbitMqRequest repayApplyResultMsg = new ManualRepayResultInfoRabbitMqRequest();
        repayApplyResultMsg.setRepayDetailList(Lists.newArrayList(StagePlanVo.builder().build()));
        jingdongManulaRepayResultRabbitMqHandler.verifyParameter(repayApplyResultMsg);
    }

    @Test
    public void handle() {
        ManualRepayResultInfoRabbitMqRequest repayApplyResultMsg=new ManualRepayResultInfoRabbitMqRequest();
        HttpReqContextLocal.creation();



        List<StagePlanVo> repayDetailList =new ArrayList<>();
        StagePlanVo planRepayDetail=new StagePlanVo();
        planRepayDetail.setOrderNo("000001");
        planRepayDetail.setStagePlanNo("1");

        StagePlanVo planRepayDetail01=new StagePlanVo();
        planRepayDetail01.setOrderNo("000002");
        planRepayDetail01.setStagePlanNo("2");

        repayDetailList.add(planRepayDetail);
        repayDetailList.add(planRepayDetail01);
        repayApplyResultMsg.setRepayDetailList(repayDetailList);
        repayApplyResultMsg.setCreateAt(new Date());
        repayApplyResultMsg.setUpdateAt(new Date());

        LendOrder lendOrder = new LendOrder();
        lendOrder.setSerial("10000001");
        try {
            //1
            when(lendBasicService, "queryByOrderNoAndChannel", any(),any()).thenReturn(lendOrder);
            JingdongResponseBody responseBody=new JingdongResponseBody();
            responseBody.setBizInfo(new JingdongBizInfo());
            when(commonService, "egressPost", any(),any(),any(),any()).thenReturn(responseBody);
            when(creditQueryService, "creditQuery", any(),any()).thenReturn(new QueryCreditResponse() {
            });

            //2
            OrderInfoResp orderInfoResp =new OrderInfoResp();
            List<OrderPlanResp> plans=new ArrayList<>();
            OrderPlanResp orderPlanResp=new OrderPlanResp();
            orderPlanResp.setStagePlanNo("1");
            orderPlanResp.setStageNo(1);
            orderPlanResp.setLendStatus("THIRD_PAYING");
            orderPlanResp.setExceedStatus("M0");
            orderPlanResp.setAmount(1212);
            orderPlanResp.setPrincipal(121);
            orderPlanResp.setFee(21212);
            orderPlanResp.setInterest(221);
            orderPlanResp.setPrepaymentFee(22121);
            orderPlanResp.setWarrantyFee(212);
            orderPlanResp.setLateFee(0);
            orderPlanResp.setLeftLateFee(0);
            orderPlanResp.setLeftAmount(212);
            orderPlanResp.setLeftPrincipal(212);
            orderPlanResp.setLeftFee(212);
            orderPlanResp.setLeftInterest(21);
            orderPlanResp.setLeftPrepaymentFee(2);
            orderPlanResp.setInterest(0);
            orderPlanResp.setLeftInterest(0);
            orderPlanResp.setLeftWarrantyFee(2);
            orderPlanResp.setRepaymentDate(DateUtil.getNewDate());
            orderPlanResp.setDeductType("MANUAL_REPAY");
            plans.add(orderPlanResp);
            orderInfoResp.setPlans(plans);
            orderInfoResp.setLendTime(new Date());
            orderInfoResp.setLendStatus(StageOrderStatus.PAY_OFF.name());
            when(repayPlanService, "getRepayPlan", any()).thenReturn(orderInfoResp);

            //3
            PowerMockito.doNothing().when(lendBasicService).payOffByOrderNo(any(),any());

            }   catch (Exception e) {
            e.printStackTrace();
        }

        jingdongManulaRepayResultRabbitMqHandler.handle(repayApplyResultMsg);
    }

    @Test
    public void convertToDo() {
        jingdongManulaRepayResultRabbitMqHandler.convertToDo(new RepayApplyResultMsg());
    }

    @Test
    public void convertToDto() {
        jingdongManulaRepayResultRabbitMqHandler.convertToDto(new Object());
    }
}