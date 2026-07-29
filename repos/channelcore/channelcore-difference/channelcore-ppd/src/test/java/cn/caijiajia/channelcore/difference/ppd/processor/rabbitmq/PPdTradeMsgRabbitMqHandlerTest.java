package cn.caijiajia.channelcore.difference.ppd.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdNotifOutDTO;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.TradeMsgRabbitMqRequest;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditQueryServiceImpl;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayPlanServiceImpl;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loanutil.enums.DeductTypeEnum;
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
 * @date 2023/12/11 16:31
 */
public class PPdTradeMsgRabbitMqHandlerTest {

    @InjectMocks
    private PPdTradeMsgRabbitMqHandler rabbitMqHandler;

    @Mock
    private LendBasicServiceImpl lendBasicService;

    @Mock
    private RepayPlanServiceImpl repayPlanService;

    @Mock
    private CreditQueryServiceImpl creditQueryServiceImpl;

    @Mock
    private CommonService commonService;

    @Mock
    private ChannelcoreProductImpl channelcoreProductImpl;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void verifyParameter() {
    }

    @Test
    public void handle() {
        // Arrange
//        TradeMsgRabbitMqRequest request = JSON.parseObject("{\"bizSerial\":\"6906e237-f09e-4303-b4d1-3a503adbf56d\",\"extInfoMap\":{\"MANUAL_DEDUCT\":\"MANUAL_PARTIAL_DEDUCT\",\"assetType\":\"heavyAsset\"},\"failureAmount\":0,\"finishedTime\":1702282213000,\"lockSerial\":\"6906e237-f09e-4303-b4d1-3a503adbf56d\",\"message\":\"\",\"mq_request_id\":\"f5158596-c161-46ca-a985-1b6438decdf7\",\"payResultItemList\":[{\"failureAmount\":0,\"message\":\"\",\"payInstrumentNo\":\"621***44\",\"payType\":\"DEBIT_CARD\",\"repayChannel\":\"\",\"successAmount\":1400}],\"rebackAmount\":0,\"rebackChannel\":\"\",\"reduceAmount\":0,\"repayApplyNo\":\"6906e237-f09e-4303-b4d1-3a503adbf56d\",\"repayApplySplit\":false,\"repayChannel\":\"\",\"repayDetailList\":[{\"compoundInterest\":0,\"customerNo\":\"01136758421\",\"deductBillNo\":\"003b99fb-4d0c-4d6e-8919-ec2f99a6b657\",\"deductCreatedAt\":1702282208000,\"deductDesc\":\"入账成功\",\"deductEndedAt\":1702282212776,\"deductStartedAt\":1702282209574,\"deductStatus\":\"RECORD_SUCCESS\",\"earlySettleFee\":0,\"fee\":0,\"interest\":0,\"lateFee\":0,\"orderNo\":\"AS202***67\",\"payChannel\":\"PAYMENT\",\"payType\":\"DEBIT_CARD\",\"principle\":1400,\"recordEndedAt\":1702282214024,\"recordStartedAt\":1702282213242,\"repayAmount\":1400,\"repayChannel\":\"ALLINPAY\",\"stagePlanNo\":\"AS2022121010051671211\",\"uid\":\"a2b648eb-f7b3-4cbe-9f50-2344c954d359\",\"warrantyFee\":0}],\"repayEnhanceDetailList\":[{\"accountNo\":\"011367584212201\",\"amount\":100458,\"annualFeeRate\":35.99000000,\"assetId\":\"DYCCB_ZSPH\",\"bank\":\"DYCCB\",\"businessType\":\"API_ASSET\",\"deductType\":\"MANUAL_DEDUCT\",\"earlySettleFee\":0,\"fee\":450,\"interest\":0,\"lateFee\":0,\"leftAmount\":98058,\"leftEarlySettleFee\":0,\"leftFee\":450,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrincipal\":83360,\"leftWarrantyFee\":14248,\"orderNo\":\"AS202***67\",\"orderStatus\":\"EXCEED\",\"planExceedStatus\":\"M1\",\"planStatus\":\"LENDING\",\"principal\":85760,\"productCd\":\"API_ASSET_SELF\",\"repaymentAmount\":1400,\"repaymentCompoundInterest\":0,\"repaymentDate\":1702137600000,\"repaymentEarlySettleFee\":0,\"repaymentFee\":0,\"repaymentInterest\":0,\"repaymentLateFee\":0,\"repaymentPrincipal\":1400,\"repaymentWarrantyFee\":0,\"stage\":12,\"stagePlanNo\":\"AS2022121010051671211\",\"supportAnyRepayInd\":\"N\",\"uid\":\"a2b648eb-f7b3-4cbe-9f50-2344c954d359\",\"warrantyFee\":14248}],\"repayTag\":\"\",\"repayType\":\"BY_STAGE_PLAN\",\"repayWay\":\"MANUAL_DEDUCT\",\"requestSource\":\"accountingoperation\",\"sceneCode\":\"usr_mdt\",\"stageOrderNoList\":[\"AS202***67\"],\"stagePlanNoList\":[\"AS2022121010051671211\"],\"standardCodeList\":[],\"status\":\"SUCCESS\",\"successAmount\":1400,\"uid\":\"a2b648eb-f7b3-4cbe-9f50-2344c954d359\"}",
//                TradeMsgRabbitMqRequest.class);

        TradeMsgRabbitMqRequest request = new TradeMsgRabbitMqRequest();

        List<Integer> repaymentStagesList = new ArrayList<>();
        repaymentStagesList.add(1);
        repaymentStagesList.add(2);

        request.setRepayDetailList(Lists.newArrayList());

        TradeMsgRabbitMqRequest.RepayDetail repayDetail = new TradeMsgRabbitMqRequest.RepayDetail();
        repayDetail.setStageOrderNo("orderNo");
        repayDetail.setStage(1);
        repayDetail.setRepaymentDate(new Date());

        request.getRepayDetailList().add(repayDetail);
        request.setDeductType(DeductTypeEnum.AUTO_DEDUCT);

        OrderInfoResp orderInfoResp = new OrderInfoResp();
        List<OrderPlanResp> plans = new ArrayList<>();
        OrderPlanResp plan = new OrderPlanResp();
        plan.setStageNo(1);
        plan.setRepaymentDate(new Date());
        plan.setStagePlanNo("AS2022121010051671211");
        plan.setAmount(100000);
        plan.setPrincipal(100000);
        plan.setInterest(1000);
        plan.setWarrantyFee(10000);
        plan.setFee(1000);
        plan.setLateFee(10);
        plan.setPrepaymentFee(100);
        plans.add(plan);
        orderInfoResp.setPlans(plans);
        orderInfoResp.setLendStatus(StageOrderStatus.LENDING.name());

        LendOrder lendOrder = new LendOrder();
        lendOrder.setLoanStatus("LEND_SUCCESS");
        lendOrder.setSerial("serial");
        lendOrder.setChannel("channel");
        lendOrder.setUid("uid");

        Mockito.when(repayPlanService.getRepayPlan(Mockito.any())).thenReturn(orderInfoResp);

        Mockito.when(lendBasicService.queryByOrderNo("orderNo")).thenReturn(lendOrder);
        Mockito.when(creditQueryServiceImpl.getUserApply("uid", "channel")).thenReturn(new UserApply());
        PPdNotifOutDTO outDto = new PPdNotifOutDTO();
        outDto.setCode(200);
        Mockito.when(commonService.egressPost(Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.any())).thenReturn(outDto);
        Mockito.doNothing().when(channelcoreProductImpl).sendRouterEventExceedMsg(Mockito.anyString(), Mockito.anyString(), Mockito.any());

        // Act
        RabbitMqProcessResponse response = rabbitMqHandler.handle(request);

    }

    @Test
    public void convertToDo() {
    }

    @Test
    public void convertToDto() {
    }
}