package cn.caijiajia.channelcore.difference.ppd.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdNotifOutDTO;
import cn.caijiajia.channelcore.difference.ppd.service.PpdRepayNotifyService;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditQueryServiceImpl;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayPlanServiceImpl;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/12/11 15:56
 */
public class PPdRepayengineResultRabbitMqHandlerTest {

    @Mock
    private RepayBasicServiceImpl repayBasicService;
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

    @InjectMocks
    private PPdRepayengineResultRabbitMqHandler handler;

    @Spy
    private PpdRepayNotifyService ppdRepayNotifyService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        ReflectionTestUtils.setField(ppdRepayNotifyService, "creditQueryServiceImpl", creditQueryServiceImpl);
        ReflectionTestUtils.setField(ppdRepayNotifyService, "repayPlanService", repayPlanService);
        ReflectionTestUtils.setField(ppdRepayNotifyService, "commonService", commonService);

        PPdNotifOutDTO outDto = new PPdNotifOutDTO();
        outDto.setCode(200);
        Mockito.when(commonService.egressPost(Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.any())).thenReturn(outDto);
    }

    @Test
    public void verifyParameter() {
    }


    @Test
    public void testSuccess() {
        Mockito.when(repayBasicService.queryByInnerSerial(Mockito.anyString())).thenAnswer(invocationOnMock -> null);

        Mockito.when(lendBasicService.queryByOrderNoAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"amount\":100000,\"auditStatus\":\"audited\",\"bankCardNo\":\"690755534809422065\",\"bankName\":\"CMB\",\"channel\":\"PPD\",\"createdAt\":1713328587000,\"cuid\":\"91b1848b6baf97eee458343765af8047\",\"id\":3596,\"lendDate\":1713283200000,\"lentTime\":1713328743000,\"loanStatus\":\"PAY_OFF\",\"message\":\"已还清\",\"orderNo\":\"AS202404171000014\",\"payOffTime\":1713858019000,\"purpose\":\"日常消费\",\"serial\":\"sstest59604813\",\"stage\":6,\"uid\":\"083d0d60-8ce5-4c22-9efe-2554f6eed30f\",\"updatedAt\":1713858021000}";
                    return JSON.parseObject(result, LendOrder.class);
                });
        Mockito.when(repayPlanService.getRepayPlan(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"accountNo\":\"0131628028122201\",\"annualFeeRate\":35.99000000,\"assetId\":\"FOCUS_LOAN\",\"bank\":\"FOCUS_LOAN\",\"businessType\":\"API_ASSET\",\"cusOrderNo\":\"316280281244H45430\",\"discountedEarlySettleFee\":0,\"earlySettleAmount\":0,\"exceedDay\":0,\"exceedStatus\":\"M0\",\"feeRate\":0.02999167,\"firstInterestDate\":1713283200000,\"interestRate\":0.00066600,\"lendCardId\":\"4d334f20-a156-4649-b725-d3ca5d6f4c40\",\"lendStatus\":\"PAY_OFF\",\"lendTime\":1713328742000,\"orderNo\":\"AS202404171000014\",\"orderType\":\"API_ASSET\",\"originalEarlySettleFee\":0,\"plans\":[{\"amount\":18459,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":2999,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":18459,\"prepaymentFee\":0,\"principal\":15460,\"repaidAt\":1741849277000,\"repaymentDate\":1713369600000,\"stageNo\":1,\"stagePlanNo\":\"AS2024041710000140600\",\"warrantyFee\":0},{\"amount\":16204,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_DEDUCT_ALL\",\"exceedStatus\":\"M0\",\"fee\":280,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":16204,\"prepaymentFee\":0,\"principal\":15924,\"repaidAt\":1741851619000,\"repaymentDate\":1718553600000,\"stageNo\":2,\"stagePlanNo\":\"AS2024041710000140601\",\"warrantyFee\":0},{\"amount\":16401,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_DEDUCT_ALL\",\"exceedStatus\":\"M0\",\"fee\":0,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":16401,\"prepaymentFee\":0,\"principal\":16401,\"repaidAt\":1741851619000,\"repaymentDate\":1721145600000,\"stageNo\":3,\"stagePlanNo\":\"AS2024041710000140602\",\"warrantyFee\":0},{\"amount\":16893,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_DEDUCT_ALL\",\"exceedStatus\":\"M0\",\"fee\":0,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":16893,\"prepaymentFee\":0,\"principal\":16893,\"repaidAt\":1741851619000,\"repaymentDate\":1723824000000,\"stageNo\":4,\"stagePlanNo\":\"AS2024041710000140603\",\"warrantyFee\":0},{\"amount\":17400,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_DEDUCT_ALL\",\"exceedStatus\":\"M0\",\"fee\":0,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":17400,\"prepaymentFee\":0,\"principal\":17400,\"repaidAt\":1741851619000,\"repaymentDate\":1726502400000,\"stageNo\":5,\"stagePlanNo\":\"AS2024041710000140604\",\"warrantyFee\":0},{\"amount\":17922,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_DEDUCT_ALL\",\"exceedStatus\":\"M0\",\"fee\":0,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":17922,\"prepaymentFee\":0,\"principal\":17922,\"repaidAt\":1741851619000,\"repaymentDate\":1729094400000,\"stageNo\":6,\"stagePlanNo\":\"AS2024041710000140605\",\"warrantyFee\":0}],\"principal\":100000,\"productCd\":\"API_ASSET_SELF\",\"productGroupCd\":\"DEFAULT_ORDER_GROUP\",\"settleDate\":1741795200000,\"totalStage\":6,\"uid\":\"083d0d60-8ce5-4c22-9efe-2554f6eed30f\"}";
                    return JSON.parseObject(result, OrderInfoResp.class);
                });
        Mockito.when(creditQueryServiceImpl.getUserApply(Mockito.anyString(), Mockito.anyString())).thenAnswer(invocationOnMock -> {
            String result = "{\"assetAccountExpireDate\":1715788800000,\"assetAuditStatus\":\"ACCEPTED\",\"assetLimit\":10000000,\"channel\":\"PPD\",\"createdAt\":1713262627000,\"creditLimit\":10000000,\"cuid\":\"91b1848b6baf97eee458343765af8047\",\"firstBusType\":\"API_ASSET\",\"id\":40947,\"lawid\":\"24ebda10-b5b3-439c-8acd-fdd257b3089b\",\"lightLimit\":0,\"outerRiskCode\":\"shuhe_api\",\"serial\":\"5afcbcde-fbda-11ee-91e0-00163e0655ea\",\"status\":\"ACCEPTED\",\"uid\":\"083d0d60-8ce5-4c22-9efe-2554f6eed30f\",\"updatedAt\":1713262639000}";
            return JSON.parseObject(result, UserApply.class);
        });


        String request = "{\"payResultItemList\":[{\"payType\":\"DEBIT_CARD\",\"payInstrumentNo\":\"690***05\",\"repayChannel\":\"\",\"failureAmount\":0,\"message\":\"\",\"successAmount\":84820}],\"reduceAmount\":7476,\"bizSerial\":\"9f7695e3-ab31-4592-8bc8-1788f166e306\",\"stageOrderNoList\":[\"AS202404171000014\"],\"failureAmount\":0,\"repayTag\":\"\",\"repayType\":\"BY_STAGE_PLAN\",\"uid\":\"083d0d60-8ce5-4c22-9efe-2554f6eed30f\",\"repayWay\":\"MANUAL_DEDUCT\",\"repayEnhanceDetailList\":[{\"repaymentAmount\":16204,\"deductType\":\"MANUAL_DEDUCT\",\"warrantyFee\":0,\"leftCompoundInterest\":null,\"fee\":280,\"compoundInterest\":null,\"orderStatus\":\"PAY_OFF\",\"planStatus\":\"PAY_OFF\",\"leftLateFee\":0,\"repaymentWarrantyFee\":0,\"repaymentInterest\":0,\"principal\":15924,\"uid\":\"083d0d60-8ce5-4c22-9efe-2554f6eed30f\",\"bank\":\"FOCUS_LOAN\",\"leftPrincipal\":0,\"interest\":0,\"assetId\":\"FOCUS_LOAN\",\"repaymentDate\":1718553600000,\"accountNo\":\"0131628028122201\",\"leftAmount\":0,\"leftInterest\":0,\"repaymentPrincipal\":15924,\"repaymentCompoundInterest\":0,\"supportAnyRepayInd\":\"N\",\"amount\":16204,\"orderNo\":\"AS202404171000014\",\"planExceedStatus\":\"M0\",\"annualFeeRate\":35.99000000,\"repaymentLateFee\":0,\"repaymentEarlySettleFee\":0,\"repaymentFee\":280,\"stagePlanNo\":\"AS2024041710000140601\",\"leftFee\":0,\"stage\":2,\"earlySettleFee\":0,\"lateFee\":0,\"businessType\":\"API_ASSET\",\"leftEarlySettleFee\":0,\"leftWarrantyFee\":0,\"productCd\":\"API_ASSET_SELF\"},{\"repaymentAmount\":16401,\"deductType\":\"MANUAL_DEDUCT\",\"warrantyFee\":0,\"leftCompoundInterest\":null,\"fee\":0,\"compoundInterest\":null,\"orderStatus\":\"PAY_OFF\",\"planStatus\":\"PAY_OFF\",\"leftLateFee\":0,\"repaymentWarrantyFee\":0,\"repaymentInterest\":0,\"principal\":16401,\"uid\":\"083d0d60-8ce5-4c22-9efe-2554f6eed30f\",\"bank\":\"FOCUS_LOAN\",\"leftPrincipal\":0,\"interest\":0,\"assetId\":\"FOCUS_LOAN\",\"repaymentDate\":1721145600000,\"accountNo\":\"0131628028122201\",\"leftAmount\":0,\"leftInterest\":0,\"repaymentPrincipal\":16401,\"repaymentCompoundInterest\":0,\"supportAnyRepayInd\":\"N\",\"amount\":16401,\"orderNo\":\"AS202404171000014\",\"planExceedStatus\":\"M0\",\"annualFeeRate\":35.99000000,\"repaymentLateFee\":0,\"repaymentEarlySettleFee\":0,\"repaymentFee\":0,\"stagePlanNo\":\"AS2024041710000140602\",\"leftFee\":0,\"stage\":3,\"earlySettleFee\":0,\"lateFee\":0,\"businessType\":\"API_ASSET\",\"leftEarlySettleFee\":0,\"leftWarrantyFee\":0,\"productCd\":\"API_ASSET_SELF\"},{\"repaymentAmount\":16893,\"deductType\":\"MANUAL_DEDUCT\",\"warrantyFee\":0,\"leftCompoundInterest\":null,\"fee\":0,\"compoundInterest\":null,\"orderStatus\":\"PAY_OFF\",\"planStatus\":\"PAY_OFF\",\"leftLateFee\":0,\"repaymentWarrantyFee\":0,\"repaymentInterest\":0,\"principal\":16893,\"uid\":\"083d0d60-8ce5-4c22-9efe-2554f6eed30f\",\"bank\":\"FOCUS_LOAN\",\"leftPrincipal\":0,\"interest\":0,\"assetId\":\"FOCUS_LOAN\",\"repaymentDate\":1723824000000,\"accountNo\":\"0131628028122201\",\"leftAmount\":0,\"leftInterest\":0,\"repaymentPrincipal\":16893,\"repaymentCompoundInterest\":0,\"supportAnyRepayInd\":\"N\",\"amount\":16893,\"orderNo\":\"AS202404171000014\",\"planExceedStatus\":\"M0\",\"annualFeeRate\":35.99000000,\"repaymentLateFee\":0,\"repaymentEarlySettleFee\":0,\"repaymentFee\":0,\"stagePlanNo\":\"AS2024041710000140603\",\"leftFee\":0,\"stage\":4,\"earlySettleFee\":0,\"lateFee\":0,\"businessType\":\"API_ASSET\",\"leftEarlySettleFee\":0,\"leftWarrantyFee\":0,\"productCd\":\"API_ASSET_SELF\"},{\"repaymentAmount\":17400,\"deductType\":\"MANUAL_DEDUCT\",\"warrantyFee\":0,\"leftCompoundInterest\":null,\"fee\":0,\"compoundInterest\":null,\"orderStatus\":\"PAY_OFF\",\"planStatus\":\"PAY_OFF\",\"leftLateFee\":0,\"repaymentWarrantyFee\":0,\"repaymentInterest\":0,\"principal\":17400,\"uid\":\"083d0d60-8ce5-4c22-9efe-2554f6eed30f\",\"bank\":\"FOCUS_LOAN\",\"leftPrincipal\":0,\"interest\":0,\"assetId\":\"FOCUS_LOAN\",\"repaymentDate\":1726502400000,\"accountNo\":\"0131628028122201\",\"leftAmount\":0,\"leftInterest\":0,\"repaymentPrincipal\":17400,\"repaymentCompoundInterest\":0,\"supportAnyRepayInd\":\"N\",\"amount\":17400,\"orderNo\":\"AS202404171000014\",\"planExceedStatus\":\"M0\",\"annualFeeRate\":35.99000000,\"repaymentLateFee\":0,\"repaymentEarlySettleFee\":0,\"repaymentFee\":0,\"stagePlanNo\":\"AS2024041710000140604\",\"leftFee\":0,\"stage\":5,\"earlySettleFee\":0,\"lateFee\":0,\"businessType\":\"API_ASSET\",\"leftEarlySettleFee\":0,\"leftWarrantyFee\":0,\"productCd\":\"API_ASSET_SELF\"},{\"repaymentAmount\":17922,\"deductType\":\"MANUAL_DEDUCT\",\"warrantyFee\":0,\"leftCompoundInterest\":null,\"fee\":0,\"compoundInterest\":null,\"orderStatus\":\"PAY_OFF\",\"planStatus\":\"PAY_OFF\",\"leftLateFee\":0,\"repaymentWarrantyFee\":0,\"repaymentInterest\":0,\"principal\":17922,\"uid\":\"083d0d60-8ce5-4c22-9efe-2554f6eed30f\",\"bank\":\"FOCUS_LOAN\",\"leftPrincipal\":0,\"interest\":0,\"assetId\":\"FOCUS_LOAN\",\"repaymentDate\":1729094400000,\"accountNo\":\"0131628028122201\",\"leftAmount\":0,\"leftInterest\":0,\"repaymentPrincipal\":17922,\"repaymentCompoundInterest\":0,\"supportAnyRepayInd\":\"N\",\"amount\":17922,\"orderNo\":\"AS202404171000014\",\"planExceedStatus\":\"M0\",\"annualFeeRate\":35.99000000,\"repaymentLateFee\":0,\"repaymentEarlySettleFee\":0,\"repaymentFee\":0,\"stagePlanNo\":\"AS2024041710000140605\",\"leftFee\":0,\"stage\":6,\"earlySettleFee\":0,\"lateFee\":0,\"businessType\":\"API_ASSET\",\"leftEarlySettleFee\":0,\"leftWarrantyFee\":0,\"productCd\":\"API_ASSET_SELF\"}],\"sceneCode\":\"not_usr_mdt\",\"_EVENT_TRACK_ID\":\"28516acf-b034-4edf-bc7c-cdde9e59e995\",\"standardCodeList\":[],\"rebackAmount\":0,\"rebackChannel\":\"\",\"lockSerial\":\"9f7695e3-ab31-4592-8bc8-1788f166e306\",\"requestSource\":\"accountingoperation\",\"message\":\"\",\"successAmount\":84820,\"repayApplySplit\":false,\"extInfoMap\":{\"MANUAL_DEDUCT\":\"MANUAL_DEDUCT_ALL\",\"repayDeductedAmount\":\"7476\",\"assetType\":\"heavyAsset\"},\"stagePlanNoList\":[\"AS2024041710000140601\",\"AS2024041710000140602\",\"AS2024041710000140603\",\"AS2024041710000140604\",\"AS2024041710000140605\"],\"repayCategory\":null,\"repayChannel\":\"\",\"finishedTime\":1713858019000,\"rebackCardNo\":null,\"repayApplyNo\":\"9f7695e3-ab31-4592-8bc8-1788f166e306\",\"repayDetailList\":[{\"principle\":17922,\"warrantyFee\":0,\"fee\":0,\"compoundInterest\":0,\"repayAmount\":17922,\"deductStartedAt\":1713858018538,\"uid\":\"083d0d60-8ce5-4c22-9efe-2554f6eed30f\",\"deductCreatedAt\":1713858018000,\"payType\":\"DEBIT_CARD\",\"deductEndedAt\":1713858018610,\"interest\":0,\"deductBillNo\":\"634b2ccd-a8e1-4b3c-a013-9d592fc62f9f\",\"billNo\":null,\"orderNo\":\"AS202404171000014\",\"deductDesc\":\"入账成功\",\"recordEndedAt\":1713858020992,\"stagePlanNo\":\"AS2024041710000140605\",\"customerName\":null,\"repayChannel\":\"ALLINPAY\",\"earlySettleFee\":0,\"lateFee\":0,\"deductStatus\":\"RECORD_SUCCESS\",\"payChannel\":\"PAYMENT\",\"recordStartedAt\":1713858019555,\"customerNo\":\"013162802812\"},{\"principle\":17400,\"warrantyFee\":0,\"fee\":0,\"compoundInterest\":0,\"repayAmount\":17400,\"deductStartedAt\":1713858018538,\"uid\":\"083d0d60-8ce5-4c22-9efe-2554f6eed30f\",\"deductCreatedAt\":1713858018000,\"payType\":\"DEBIT_CARD\",\"deductEndedAt\":1713858018610,\"interest\":0,\"deductBillNo\":\"634b2ccd-a8e1-4b3c-a013-9d592fc62f9f\",\"billNo\":null,\"orderNo\":\"AS202404171000014\",\"deductDesc\":\"入账成功\",\"recordEndedAt\":1713858020992,\"stagePlanNo\":\"AS2024041710000140604\",\"customerName\":null,\"repayChannel\":\"ALLINPAY\",\"earlySettleFee\":0,\"lateFee\":0,\"deductStatus\":\"RECORD_SUCCESS\",\"payChannel\":\"PAYMENT\",\"recordStartedAt\":1713858019555,\"customerNo\":\"013162802812\"},{\"principle\":16893,\"warrantyFee\":0,\"fee\":0,\"compoundInterest\":0,\"repayAmount\":16893,\"deductStartedAt\":1713858018538,\"uid\":\"083d0d60-8ce5-4c22-9efe-2554f6eed30f\",\"deductCreatedAt\":1713858018000,\"payType\":\"DEBIT_CARD\",\"deductEndedAt\":1713858018610,\"interest\":0,\"deductBillNo\":\"634b2ccd-a8e1-4b3c-a013-9d592fc62f9f\",\"billNo\":null,\"orderNo\":\"AS202404171000014\",\"deductDesc\":\"入账成功\",\"recordEndedAt\":1713858020992,\"stagePlanNo\":\"AS2024041710000140603\",\"customerName\":null,\"repayChannel\":\"ALLINPAY\",\"earlySettleFee\":0,\"lateFee\":0,\"deductStatus\":\"RECORD_SUCCESS\",\"payChannel\":\"PAYMENT\",\"recordStartedAt\":1713858019555,\"customerNo\":\"013162802812\"},{\"principle\":16401,\"warrantyFee\":0,\"fee\":0,\"compoundInterest\":0,\"repayAmount\":16401,\"deductStartedAt\":1713858018538,\"uid\":\"083d0d60-8ce5-4c22-9efe-2554f6eed30f\",\"deductCreatedAt\":1713858018000,\"payType\":\"DEBIT_CARD\",\"deductEndedAt\":1713858018610,\"interest\":0,\"deductBillNo\":\"634b2ccd-a8e1-4b3c-a013-9d592fc62f9f\",\"billNo\":null,\"orderNo\":\"AS202404171000014\",\"deductDesc\":\"入账成功\",\"recordEndedAt\":1713858020992,\"stagePlanNo\":\"AS2024041710000140602\",\"customerName\":null,\"repayChannel\":\"ALLINPAY\",\"earlySettleFee\":0,\"lateFee\":0,\"deductStatus\":\"RECORD_SUCCESS\",\"payChannel\":\"PAYMENT\",\"recordStartedAt\":1713858019555,\"customerNo\":\"013162802812\"},{\"principle\":15924,\"warrantyFee\":0,\"fee\":280,\"compoundInterest\":0,\"repayAmount\":16204,\"deductStartedAt\":1713858018538,\"uid\":\"083d0d60-8ce5-4c22-9efe-2554f6eed30f\",\"deductCreatedAt\":1713858018000,\"payType\":\"DEBIT_CARD\",\"deductEndedAt\":1713858018610,\"interest\":0,\"deductBillNo\":\"634b2ccd-a8e1-4b3c-a013-9d592fc62f9f\",\"billNo\":null,\"orderNo\":\"AS202404171000014\",\"deductDesc\":\"入账成功\",\"recordEndedAt\":1713858020992,\"stagePlanNo\":\"AS2024041710000140601\",\"customerName\":null,\"repayChannel\":\"ALLINPAY\",\"earlySettleFee\":0,\"lateFee\":0,\"deductStatus\":\"RECORD_SUCCESS\",\"payChannel\":\"PAYMENT\",\"recordStartedAt\":1713858019555,\"customerNo\":\"013162802812\"}],\"status\":\"SUCCESS\"}";
        RepayApplyResultMsg repayApplyResultMsg = JSON.parseObject(request, RepayApplyResultMsg.class);
        handler.handle(repayApplyResultMsg);
    }

    @Test
    public void handle() {
        // Mock request
        String request = "{\"bizSerial\":\"6906e237-f09e-4303-b4d1-3a503adbf56d\",\"extInfoMap\":{\"MANUAL_DEDUCT\":\"MANUAL_PARTIAL_DEDUCT\",\"assetType\":\"heavyAsset\"},\"failureAmount\":0,\"finishedTime\":1702282213000,\"lockSerial\":\"6906e237-f09e-4303-b4d1-3a503adbf56d\",\"message\":\"\",\"mq_request_id\":\"f5158596-c161-46ca-a985-1b6438decdf7\",\"payResultItemList\":[{\"failureAmount\":0,\"message\":\"\",\"payInstrumentNo\":\"621***44\",\"payType\":\"DEBIT_CARD\",\"repayChannel\":\"\",\"successAmount\":1400}],\"rebackAmount\":0,\"rebackChannel\":\"\",\"reduceAmount\":0,\"repayApplyNo\":\"6906e237-f09e-4303-b4d1-3a503adbf56d\",\"repayApplySplit\":false,\"repayChannel\":\"\",\"repayDetailList\":[{\"compoundInterest\":0,\"customerNo\":\"01136758421\",\"deductBillNo\":\"003b99fb-4d0c-4d6e-8919-ec2f99a6b657\",\"deductCreatedAt\":1702282208000,\"deductDesc\":\"入账成功\",\"deductEndedAt\":1702282212776,\"deductStartedAt\":1702282209574,\"deductStatus\":\"RECORD_SUCCESS\",\"earlySettleFee\":0,\"fee\":0,\"interest\":0,\"lateFee\":0,\"orderNo\":\"AS202***67\",\"payChannel\":\"PAYMENT\",\"payType\":\"DEBIT_CARD\",\"principle\":1400,\"recordEndedAt\":1702282214024,\"recordStartedAt\":1702282213242,\"repayAmount\":1400,\"repayChannel\":\"ALLINPAY\",\"stagePlanNo\":\"AS2022121010051671211\",\"uid\":\"a2b648eb-f7b3-4cbe-9f50-2344c954d359\",\"warrantyFee\":0}],\"repayEnhanceDetailList\":[{\"accountNo\":\"011367584212201\",\"amount\":100458,\"annualFeeRate\":35.99000000,\"assetId\":\"DYCCB_ZSPH\",\"bank\":\"DYCCB\",\"businessType\":\"API_ASSET\",\"deductType\":\"MANUAL_DEDUCT\",\"earlySettleFee\":0,\"fee\":450,\"interest\":0,\"lateFee\":0,\"leftAmount\":98058,\"leftEarlySettleFee\":0,\"leftFee\":450,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrincipal\":83360,\"leftWarrantyFee\":14248,\"orderNo\":\"AS202***67\",\"orderStatus\":\"EXCEED\",\"planExceedStatus\":\"M1\",\"planStatus\":\"LENDING\",\"principal\":85760,\"productCd\":\"API_ASSET_SELF\",\"repaymentAmount\":1400,\"repaymentCompoundInterest\":0,\"repaymentDate\":1702137600000,\"repaymentEarlySettleFee\":0,\"repaymentFee\":0,\"repaymentInterest\":0,\"repaymentLateFee\":0,\"repaymentPrincipal\":1400,\"repaymentWarrantyFee\":0,\"stage\":12,\"stagePlanNo\":\"AS2022121010051671211\",\"supportAnyRepayInd\":\"N\",\"uid\":\"a2b648eb-f7b3-4cbe-9f50-2344c954d359\",\"warrantyFee\":14248}],\"repayTag\":\"\",\"repayType\":\"BY_STAGE_PLAN\",\"repayWay\":\"MANUAL_DEDUCT\",\"requestSource\":\"accountingoperation\",\"sceneCode\":\"usr_mdt\",\"stageOrderNoList\":[\"AS202***67\"],\"stagePlanNoList\":[\"AS2022121010051671211\"],\"standardCodeList\":[],\"status\":\"SUCCESS\",\"successAmount\":1400,\"uid\":\"a2b648eb-f7b3-4cbe-9f50-2344c954d359\"}";

        RepayApplyResultMsg repayApplyResultMsg = JSON.parseObject(request, RepayApplyResultMsg.class);

        // Mock repayBasicService
        LendOrder lendOrder = new LendOrder();
        Mockito.when(lendBasicService.queryByOrderNoAndChannel(Mockito.anyString(), Mockito.anyString())).thenReturn(lendOrder);

        // Mock lendOrderBasicService
        Mockito.when(repayBasicService.queryByInnerSerial(Mockito.anyString())).thenReturn(new RepayOrder());

        // Mock repayPlanService
        OrderInfoResp orderInfoResp = new OrderInfoResp();
        List<OrderPlanResp> plans = new ArrayList<>();
        OrderPlanResp plan = new OrderPlanResp();
        plan.setStageNo(12);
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
        Mockito.when(repayPlanService.getRepayPlan(Mockito.any())).thenReturn(orderInfoResp);

        // Mock creditQueryServiceImpl
        UserApply credit = new UserApply();
        Mockito.when(creditQueryServiceImpl.getUserApply(Mockito.anyString(), Mockito.anyString())).thenReturn(credit);

        // Mock commonService
        PPdNotifOutDTO outDto = new PPdNotifOutDTO();
        outDto.setCode(200);
        Mockito.when(commonService.egressPost(Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.any())).thenReturn(outDto);

        // Mock channelcoreProductImpl
        Mockito.doNothing().when(channelcoreProductImpl).sendRouterEventExceedMsg(Mockito.anyString(), Mockito.anyString(), Mockito.any());

        // Invoke handle method
        handler.handle(repayApplyResultMsg);


    }

    @Test
    public void convertToDo() {
    }

    @Test
    public void convertToDto() {
    }
}