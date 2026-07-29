package cn.caijiajia.channelcore.difference.vivo.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay.VivoRepayQueryResponse;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.card.impl.CardBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayPlanServiceImpl;
import cn.caijiajia.channelcore.service.common.user.impl.UserServiceImpl;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Date;

/**
 * @author wuxiaoxing
 * @date 2025/1/21 15:18
 */
public class VivoRepayengineResultRabbitMqHandlerTest {

    @InjectMocks
    private VivoRepayengineResultRabbitMqHandler handler;

    @Mock
    private UserServiceImpl userService;

    @Mock
    private CardBasicServiceImpl cardBasicService;

    @Mock
    private RepayPlanServiceImpl repayPlanService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        Mockito.when(userService.queryByCuidAndChannel(Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    UserInfo userInfo = new UserInfo();
                    return userInfo;
                });

        Mockito.when(cardBasicService.queryByCuidAndChannelAndCardNo(Mockito.any(),Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    BindCard bindCard = new BindCard();
                    bindCard.setBankCardNo("62211111111111173");
                    return bindCard;
                });
        Mockito.when(repayPlanService.getRepayPlan(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String str = "{\"accountNo\":\"0131624866702216\",\"annualFeeRate\":35.99000000,\"assetId\":\"HTBANK\",\"bank\":\"HTBANK\",\"businessType\":\"API_ASSET\",\"cusOrderNo\":\"316248667035U40611\",\"discountedEarlySettleFee\":0,\"earlySettleAmount\":0,\"exceedDay\":0,\"exceedStatus\":\"M0\",\"feeRate\":0.02999167,\"firstInterestDate\":1682784000000,\"interestRate\":0.00098600,\"lendCardId\":\"ae91dd58-77d5-4b03-91e2-2306be801f0b\",\"lendStatus\":\"LENDING\",\"lendTime\":1685416695000,\"orderNo\":\"AS202305301000014\",\"orderType\":\"API_ASSET\",\"originalEarlySettleFee\":0,\"plans\":[{\"amount\":35352,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":550,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":33151,\"repaidAt\":1681808816000,\"repaymentDate\":1685289600000,\"stageNo\":1,\"stagePlanNo\":\"AS2023053010000140300\",\"warrantyFee\":1651},{\"amount\":35352,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":368,\"interest\":0,\"lateFee\":0,\"leftAmount\":35352,\"leftFee\":368,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":33333,\"leftWarrantyFee\":1651,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":33333,\"repaymentDate\":1687968000000,\"stageNo\":2,\"stagePlanNo\":\"AS2023053010000140301\",\"warrantyFee\":1651},{\"amount\":35353,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":184,\"interest\":0,\"lateFee\":0,\"leftAmount\":35353,\"leftFee\":184,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":33516,\"leftWarrantyFee\":1653,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":33516,\"repaymentDate\":1690560000000,\"stageNo\":3,\"stagePlanNo\":\"AS2023053010000140302\",\"warrantyFee\":1653}],\"principal\":100000,\"totalStage\":3,\"uid\":\"fb7993ad-caa3-4caa-bf5e-1124ef0ff53f\"}";
                    OrderInfoResp orderInfoResp = JSON.parseObject(str, OrderInfoResp.class);
                    for (OrderPlanResp plan : orderInfoResp.getPlans()) {
                        if(plan.getStageNo() == 3){
                            plan.setStagePlanNo("AS2024072010983731205");
                            plan.setStageNo(6);
                            plan.setExceedStatus("M0");
                        }
                    }
                    return orderInfoResp;
                })
                .thenAnswer(invocationOnMock -> {
                    String str = "{\"accountNo\":\"0131624866702216\",\"annualFeeRate\":35.99000000,\"assetId\":\"HTBANK\",\"bank\":\"HTBANK\",\"businessType\":\"API_ASSET\",\"cusOrderNo\":\"316248667035U40611\",\"discountedEarlySettleFee\":0,\"earlySettleAmount\":0,\"exceedDay\":0,\"exceedStatus\":\"M0\",\"feeRate\":0.02999167,\"firstInterestDate\":1682784000000,\"interestRate\":0.00098600,\"lendCardId\":\"ae91dd58-77d5-4b03-91e2-2306be801f0b\",\"lendStatus\":\"LENDING\",\"lendTime\":1685416695000,\"orderNo\":\"AS202305301000014\",\"orderType\":\"API_ASSET\",\"originalEarlySettleFee\":0,\"plans\":[{\"amount\":35352,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":550,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":33151,\"repaidAt\":1681808816000,\"repaymentDate\":1685289600000,\"stageNo\":1,\"stagePlanNo\":\"AS2023053010000140300\",\"warrantyFee\":1651},{\"amount\":35352,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":368,\"interest\":0,\"lateFee\":0,\"leftAmount\":35352,\"leftFee\":368,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":33333,\"leftWarrantyFee\":1651,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":33333,\"repaymentDate\":1687968000000,\"stageNo\":2,\"stagePlanNo\":\"AS2023053010000140301\",\"warrantyFee\":1651},{\"amount\":35353,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":184,\"interest\":0,\"lateFee\":0,\"leftAmount\":35353,\"leftFee\":184,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":33516,\"leftWarrantyFee\":1653,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":33516,\"repaymentDate\":1690560000000,\"stageNo\":3,\"stagePlanNo\":\"AS2023053010000140302\",\"warrantyFee\":1653}],\"principal\":100000,\"totalStage\":3,\"uid\":\"fb7993ad-caa3-4caa-bf5e-1124ef0ff53f\"}";
                    OrderInfoResp orderInfoResp = JSON.parseObject(str, OrderInfoResp.class);
                    for (OrderPlanResp plan : orderInfoResp.getPlans()) {
                        if(plan.getStageNo() == 3){
                            plan.setStagePlanNo("AS2024072010983731205");
                            plan.setStageNo(6);
                            plan.setExceedStatus("M1");
                        }
                    }
                    return orderInfoResp;
                })
                .thenAnswer(invocationOnMock -> {
                    String str = "{\"accountNo\":\"0131624866702216\",\"annualFeeRate\":35.99000000,\"assetId\":\"HTBANK\",\"bank\":\"HTBANK\",\"businessType\":\"API_ASSET\",\"cusOrderNo\":\"316248667035U40611\",\"discountedEarlySettleFee\":0,\"earlySettleAmount\":0,\"exceedDay\":0,\"exceedStatus\":\"M0\",\"feeRate\":0.02999167,\"firstInterestDate\":1682784000000,\"interestRate\":0.00098600,\"lendCardId\":\"ae91dd58-77d5-4b03-91e2-2306be801f0b\",\"lendStatus\":\"LENDING\",\"lendTime\":1685416695000,\"orderNo\":\"AS202305301000014\",\"orderType\":\"API_ASSET\",\"originalEarlySettleFee\":0,\"plans\":[{\"amount\":35352,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":550,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":33151,\"repaidAt\":1681808816000,\"repaymentDate\":1685289600000,\"stageNo\":1,\"stagePlanNo\":\"AS2023053010000140300\",\"warrantyFee\":1651},{\"amount\":35352,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":368,\"interest\":0,\"lateFee\":0,\"leftAmount\":35352,\"leftFee\":368,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":33333,\"leftWarrantyFee\":1651,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":33333,\"repaymentDate\":1687968000000,\"stageNo\":2,\"stagePlanNo\":\"AS2023053010000140301\",\"warrantyFee\":1651},{\"amount\":35353,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":184,\"interest\":0,\"lateFee\":0,\"leftAmount\":35353,\"leftFee\":184,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":33516,\"leftWarrantyFee\":1653,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":33516,\"repaymentDate\":1690560000000,\"stageNo\":3,\"stagePlanNo\":\"AS2023053010000140302\",\"warrantyFee\":1653}],\"principal\":100000,\"totalStage\":3,\"uid\":\"fb7993ad-caa3-4caa-bf5e-1124ef0ff53f\"}";
                    OrderInfoResp orderInfoResp = JSON.parseObject(str, OrderInfoResp.class);
                    for (OrderPlanResp plan : orderInfoResp.getPlans()) {
                        if(plan.getStageNo() == 3){
                            plan.setStagePlanNo("AS2024072010983731205");
                            plan.setStageNo(6);
                            plan.setRepaymentDate(new Date());
                            plan.setExceedStatus("M0");
                        }
                    }
                    return orderInfoResp;
                });
    }

    @Test
    public void convertFailRepayQueryResponse() {
        LendOrder lendOrder = new LendOrder();
        lendOrder.setOrderNo("AS202407201098373");
        lendOrder.setSerial("111");
        lendOrder.setCuid("cuid");
        String request = "{\"bizSerial\":\"5e24b048-6ee6-466f-ae47-d94ce7e4c1b2\",\"extInfoMap\":{\"MANUAL_DEDUCT\":\"MANUAL_PARTIAL_DEDUCT\",\"assetType\":\"heavyAsset\"},\"failureAmount\":1000,\"finishedTime\":1737438852000,\"lockSerial\":\"5e24b048-6ee6-466f-ae47-d94ce7e4c1b2\",\"message\":\"银行卡余额不足|\",\"mq_request_id\":\"073483d1-83f0-4920-9460-cffb5b71a021\",\"payResultItemList\":[{\"failureAmount\":1000,\"message\":\"银行卡余额不足\",\"payInstrumentNo\":\"62211111111111173\",\"payType\":\"DEBIT_CARD\",\"repayChannel\":\"BAIDUFULLCARDPAY\",\"successAmount\":0}],\"rebackAmount\":0,\"rebackChannel\":\"\",\"reduceAmount\":0,\"repayApplyNo\":\"5e24b048-6ee6-466f-ae47-d94ce7e4c1b2\",\"repayApplySplit\":false,\"repayChannel\":\"BAIDUFULLCARDPAY|\",\"repayDetailList\":[],\"repayEnhanceDetailList\":[{\"accountNo\":\"011855815392204\",\"amount\":95434,\"annualFeeRate\":35.99000000,\"assetId\":\"LANHAIBANK_ZHX\",\"bank\":\"LANHAIBANK\",\"businessType\":\"API_ASSET\",\"deductType\":\"MANUAL_DEDUCT\",\"earlySettleFee\":0,\"fee\":2333,\"interest\":0,\"lateFee\":0,\"leftAmount\":95434,\"leftEarlySettleFee\":0,\"leftFee\":2333,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrincipal\":78994,\"leftWarrantyFee\":14107,\"orderNo\":\"AS202407201098373\",\"orderStatus\":\"EXCEED\",\"planExceedStatus\":\"M1\",\"planStatus\":\"LENDING\",\"principal\":78994,\"productCd\":\"API_ASSET_SELF\",\"repaymentAmount\":0,\"repaymentCompoundInterest\":0,\"repaymentDate\":1737302400000,\"repaymentEarlySettleFee\":0,\"repaymentFee\":0,\"repaymentInterest\":0,\"repaymentLateFee\":0,\"repaymentPrincipal\":0,\"repaymentWarrantyFee\":0,\"stage\":6,\"stagePlanNo\":\"AS2024072010983731205\",\"supportAnyRepayInd\":\"N\",\"uid\":\"9421853d-baa5-4d56-8f73-4d7ca1a70edb\",\"warrantyFee\":14107}],\"repayTag\":\"\",\"repayType\":\"BY_STAGE_PLAN\",\"repayWay\":\"MANUAL_DEDUCT\",\"requestSource\":\"accountingoperation\",\"sceneCode\":\"usr_mdt\",\"stageOrderNoList\":[\"AS202407201098373\"],\"stagePlanNoList\":[\"AS2024072010983731205\"],\"standardCodeList\":[\"RE200015\"],\"status\":\"FAILURE\",\"successAmount\":0,\"uid\":\"9421853d-baa5-4d56-8f73-4d7ca1a70edb\"}";
        RepayApplyResultMsg repayApplyResultMsg = JSON.parseObject(request, RepayApplyResultMsg.class);
        VivoRepayQueryResponse vivoRepayQueryResponse = handler.convertFailRepayQueryResponse(lendOrder, repayApplyResultMsg, repayApplyResultMsg.getRepayEnhanceDetailList());
        vivoRepayQueryResponse = handler.convertFailRepayQueryResponse(lendOrder, repayApplyResultMsg, repayApplyResultMsg.getRepayEnhanceDetailList());
        vivoRepayQueryResponse = handler.convertFailRepayQueryResponse(lendOrder, repayApplyResultMsg, repayApplyResultMsg.getRepayEnhanceDetailList());
    }
}