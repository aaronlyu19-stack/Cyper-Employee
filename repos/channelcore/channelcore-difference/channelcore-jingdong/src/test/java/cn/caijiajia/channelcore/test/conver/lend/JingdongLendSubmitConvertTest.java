package cn.caijiajia.channelcore.test.conver.lend;

import cn.caijiajia.applycenter.common.req.supplement.SceneSupplymentReq;
import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.jingdong.conver.credit.JingdongCreditApplyConvert;
import cn.caijiajia.channelcore.difference.jingdong.conver.lend.JingdongLendSubmitConvert;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongOutDTO;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.lend.JingdongLendSubmitRequest;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.lend.JingdongLendSubmitResponse;
import cn.caijiajia.channelcore.difference.jingdong.service.JingDongBeforeLendSubmitServiceImpl;
import cn.caijiajia.channelcore.difference.jingdong.service.JingDongQueryCreditInfoServiceImpl;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.delegator.CreditcoreDelegator;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.dict.ApiLendPurposeDictService;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcore.service.util.ContactCheckUtil;
import cn.caijiajia.creditcore.common.resp.CreditDataCollectResp;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.hutool.core.util.ReflectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;

import static cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant.RouteName_Code;
import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class JingdongLendSubmitConvertTest {

    @InjectMocks
    private JingdongLendSubmitConvert jingdongLendSubmitConvert;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Mock
    private IBindCardService bindCardServiceImpl;
    @Mock
    private ICreditQueryService creditQueryService;
    @Mock
    private ILendQueryService lendQueryService;

    @Spy
    private JingDongQueryCreditInfoServiceImpl jingDongQueryCreditInfoService;

    @Mock
    private CommonService commonService;

    @Mock
    private ApiLendPurposeDictService apiLendPurposeDictService;
    @InjectMocks
    private JingDongBeforeLendSubmitServiceImpl jingDongBeforeLendSubmitService;

    @Spy
    private JingdongCreditApplyConvert jingdongCreditApplyConvert;
    @Mock
    private CreditcoreDelegator creditcoreDelegator;
    @Spy
    private LendTrackingService lendTrackingService;

    @Mock
    private TrackingProducer trackingProducer;

    @Mock
    private LoanLifeTokenWrapMapper loanLifeTokenWrapMapper;

    @Mock
    private ContactCheckUtil contactCheckUtil;

    private String channel() {
        return RouteName_Code;
    }

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        ReflectUtil.setFieldValue(jingDongQueryCreditInfoService, "commonService", commonService);
        Mockito.when(apiLendPurposeDictService.apiLendPurpose(Mockito.anyString(), Mockito.any(), Mockito.any())).thenReturn(null);
        CreditDataCollectResp creditDataCollectResp = JSON.parseObject("{\"collectStatus\":\"SUCCESS\",\"createdAt\":1718938701298,\"creditName\":\"LBS_GEO\",\"data\":{\"LbsGetGeo\":{\"address\":\"辽宁铁岭市开原市开原街道福源华城\",\"province\":\"辽宁\",\"city\":\"铁岭市\",\"countryTown\":\"开原市\",\"meridian\":\"124.057926\",\"parallel\":\"42.553261\",\"message\":\"OK\",\"status\":\"1\"}},\"dataId\":\"a7d83d81-8ada-43b6-85b1-977dcfa31b5d\",\"dataSource\":\"EXTERNAL\",\"requestCreditName\":\"LBS_GEO\",\"requestId\":\"aa63b27a-282f-4b56-b58a-8b4792d3f1ee\",\"supplier\":\"LBS\",\"uid\":\"75a29c0c-ef32-4850-92a8-734285a604bb\"}", CreditDataCollectResp.class);
        Mockito.doNothing().when(creditcoreDelegator).dataCollect(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any());

        ReflectionTestUtils.setField(lendTrackingService, "trackingProducer", trackingProducer);
        ReflectionTestUtils.setField(lendTrackingService, "loanLifeTokenWrapMapper", loanLifeTokenWrapMapper);
        ReflectionTestUtils.setField(lendTrackingService, "configsUtil", configsUtil);
    }
    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        when(userApplyWrapMapper, "getUserApplyBySerial", any(), any()).thenReturn(new UserApply());
        when(lendBasicService, "queryBySerialAndChannel", any(), any()).thenReturn(null);
        when(configsUtil, "getChannelParam", any()).thenReturn(new JSONObject() {
        });
        when(userApplyLogWrapMapper, "getUserApplyLogBySerialAndChannelLatest", any(),any()).thenReturn(new UserApplyLog() {
        });
        when(bindCardServiceImpl,"idempCompelBindCard",any()).thenReturn(null);
        when(creditQueryService, "creditQuery", any(),any()).thenReturn(new QueryCreditResponse() {
        });
        jingdongLendSubmitConvert.convertorToRequest(JSONObject.parseObject("{\n" +
                "    \"repaymentMethod\": \"EQUAL_PRINCIPAL_INTEREST\",\n" +
                "    \"productId\": \"1917980058\",\n" +
                "    \"couponInfo\": {},\n" +
                "    \"cashUseWay\": \"DAILY_CONSUMPTION\",\n" +
                "    \"realLenderInfo\": {\n" +
                "        \"realLenderId\": \"huanbei_001_ht01\"\n" +
                "    },\n" +
                "    \"paymentAmount\": \"4700000\",\n" +
                "    \"userId\": \"6cc88af646f14933a662c85b055cfb47\",\n" +
                "    \"paymentNo\": \"ss21220718461260963\",\n" +
                "    \"bankCardInfo\": {\n" +
                "        \"agreementNo\": \"12022071220102040209\",\n" +
                "        \"bankNo\": \"ICBC\",\n" +
                "        \"bankName\": \"工商银行\",\n" +
                "        \"userTel\": \"1824***08\",\n" +
                "        \"cardNo\": \"6227***44\",\n" +
                "        \"certificateNo\": \"5101***38\",\n" +
                "        \"certificateType\": \"0\",\n" +
                "        \"username\": \"李冰封\"\n" +
                "    },\n" +
                "    \"applyNo\": \"1220720471748012\",\n" +
                "    \"notifyUrl\": \"http://59.151.67.81:1239/inv/crpl/loan/v2\",\n" +
                "    \"paymentTime\": \"20220712183839\",\n" +
                "    \"loanPeriod\": \"12\"\n" +
                "}"));
        JingdongLendSubmitResponse lendSubmitResponse=new JingdongLendSubmitResponse();
        jingdongLendSubmitConvert.convertToDto(lendSubmitResponse);

        //公共异常处理
        ServiceException serviceException=new ServiceException();
        serviceException.setErrorCode("aaa");
        jingdongLendSubmitConvert.exceptionConvert(serviceException);
        jingdongLendSubmitConvert.exceptionConvert(new BizException());
        jingdongLendSubmitConvert.exceptionConvert(new TerminationException(JingdongOutDTO.builder()
                .build()));

    }

    public void test1() throws Exception {
        HttpReqContextLocal.creation();
        when(userApplyWrapMapper, "getUserApplyBySerial", any(), any()).thenReturn(new UserApply());
        LendOrder lendOrder=new LendOrder();
        lendOrder.setAmount(100000L);
        lendOrder.setLoanStatus("LEND_SUCCESS");
        lendOrder.setCreatedAt(new Date());
        lendOrder.setLentTime(new Date());
        when(lendBasicService, "queryBySerialAndChannel", any(), any()).thenReturn(lendOrder);
        when(configsUtil, "getChannelParam", any()).thenReturn(new JSONObject() {
        });
        when(userApplyLogWrapMapper, "getUserApplyLogBySerialAndChannelLatest", any(),any()).thenReturn(new UserApplyLog() {
        });
        when(bindCardServiceImpl,"idempCompelBindCard",any()).thenReturn(null);
        QueryCreditResponse queryCreditResponse = new QueryCreditResponse();
        when(creditQueryService, "creditQuery", any(),any()).thenReturn(queryCreditResponse);
        OrdersInfo ordersInfo = JSON.parseObject("{\"accountNo\":\"0131624796392213\",\"annualFeeRate\":26.99000000,\"assetId\":\"FOCUS_LOAN\",\"bank\":\"FOCUS_LOAN\",\"businessType\":\"API_ASSET\",\"calcFeeMethod\":\"EQUAL_PRINCIPAL_AND_FEE\",\"calculatorVersion\":\"ALL_IRR\",\"capitalIRR\":0.05360000,\"channel\":\"SKZX\",\"couponWarrantyFeeDownAmount\":0,\"createdAt\":1672891504000,\"cusOrderNo\":\"316247963931543326\",\"cutDayExceedStatus\":\"M0\",\"exceedDay\":0,\"exceedStatus\":\"M0\",\"feeRate\":0.02249167,\"firstInterestDate\":1672848000000,\"interestAprRate\":0.152150268335064,\"interestRate\":0.00065500,\"lendCardId\":\"c5eac112-d471-4359-97ed-11f3a0cb2b02\",\"lendConfigs\":{\"realAnnualFeeRate\":0.269908576560569},\"lendStatus\":\"LENDING\",\"orderAmount\":115216,\"orderFee\":15216,\"orderInterest\":0,\"orderLateFee\":0,\"orderLeftAmount\":86413,\"orderLeftFee\":8968,\"orderLeftInterest\":0,\"orderLeftLateFee\":0,\"orderLeftPrincipal\":77445,\"orderLeftWarrantyFee\":0,\"orderNo\":\"AS202301051000010\",\"orderWarrantyFee\":0,\"originAnnualFeeRate\":26.99000000,\"originalOrderWarrantyFee\":0,\"planInfoList\":[{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":9601,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":2249,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":9601,\"paidCompound\":0,\"paidFee\":2249,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":7352,\"paidWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":7352,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaidAt\":1672382939000,\"repaymentDate\":1675526400000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":1,\"stagePlanNo\":\"AS2023010510000101200\",\"warrantyFee\":0,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":9601,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":2084,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":9601,\"paidCompound\":0,\"paidFee\":2084,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":7517,\"paidWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":7517,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaidAt\":1672382847000,\"repaymentDate\":1677945600000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":2,\"stagePlanNo\":\"AS2023010510000101201\",\"warrantyFee\":0,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":9601,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":1915,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":9601,\"paidCompound\":0,\"paidFee\":1915,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":7686,\"paidWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":7686,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaidAt\":1672384743000,\"repaymentDate\":1680624000000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":3,\"stagePlanNo\":\"AS2023010510000101202\",\"warrantyFee\":0,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":9601,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":1742,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1742,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":7859,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"paidAmount\":0,\"paidCompound\":0,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":0,\"paidWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":7859,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaymentDate\":1683216000000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":4,\"stagePlanNo\":\"AS2023010510000101203\",\"warrantyFee\":0,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":9601,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":1565,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1565,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8036,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"paidAmount\":0,\"paidCompound\":0,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":0,\"paidWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":8036,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaymentDate\":1685894400000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":5,\"stagePlanNo\":\"AS2023010510000101204\",\"warrantyFee\":0,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":9601,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":1384,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1384,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8217,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"paidAmount\":0,\"paidCompound\":0,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":0,\"paidWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":8217,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaymentDate\":1688486400000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":6,\"stagePlanNo\":\"AS2023010510000101205\",\"warrantyFee\":0,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":9601,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":1200,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1200,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8401,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"paidAmount\":0,\"paidCompound\":0,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":0,\"paidWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":8401,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaymentDate\":1691164800000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":7,\"stagePlanNo\":\"AS2023010510000101206\",\"warrantyFee\":0,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":9601,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":1011,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1011,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8590,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"paidAmount\":0,\"paidCompound\":0,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":0,\"paidWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":8590,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaymentDate\":1693843200000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":8,\"stagePlanNo\":\"AS2023010510000101207\",\"warrantyFee\":0,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":9601,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":817,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":817,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8784,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"paidAmount\":0,\"paidCompound\":0,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":0,\"paidWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":8784,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaymentDate\":1696435200000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":9,\"stagePlanNo\":\"AS2023010510000101208\",\"warrantyFee\":0,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":9601,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":620,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":620,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8981,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"paidAmount\":0,\"paidCompound\":0,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":0,\"paidWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":8981,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaymentDate\":1699113600000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":10,\"stagePlanNo\":\"AS2023010510000101209\",\"warrantyFee\":0,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":9601,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":418,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":418,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":9183,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"paidAmount\":0,\"paidCompound\":0,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":0,\"paidWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":9183,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaymentDate\":1701705600000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":11,\"stagePlanNo\":\"AS2023010510000101210\",\"warrantyFee\":0,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0},{\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"amount\":9605,\"compensateStatus\":\"NOT_COMPENSATED\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":211,\"interest\":0,\"lateFee\":0,\"leftAmount\":9605,\"leftFee\":211,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":9394,\"leftRebateAmt\":0,\"leftRebateGuarFeeAmt\":0,\"leftRebateInterestAmt\":0,\"leftRebatePrinAmt\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"paidAmount\":0,\"paidCompound\":0,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidPrepaymentFee\":0,\"paidPrincipal\":0,\"paidWarrantyFee\":0,\"prepaymentFee\":0,\"principal\":9394,\"rebatedAmt\":0,\"rebatedGuarFeeAmt\":0,\"rebatedInterestAmt\":0,\"rebatedPrinAmt\":0,\"repaymentDate\":1704384000000,\"schdTotRebateAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"schdTotRebateInterestAmt\":0,\"schdTotRebatePrinAmt\":0,\"stageNo\":12,\"stagePlanNo\":\"AS2023010510000101211\",\"warrantyFee\":0,\"workOrderFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0}],\"principal\":100000,\"product\":\"API_ASSET_SELF\",\"productCd\":\"API_ASSET_SELF\",\"productGroupCd\":\"DEFAULT_ORDER_GROUP\",\"settleConfigs\":{\"couponEffectiveType\":\"\"},\"snapshot\":{\"calcFeeMethod\":\"EQUAL_PRINCIPAL_AND_FEE\"},\"stage\":12,\"uid\":\"0896fee4-2295-4136-9035-7124c4e8ad3f\"}",OrdersInfo.class);
        Mockito.when(lendQueryService.lendQuery(Mockito.any())).thenReturn(ordersInfo);
        Assertions.assertThrows(TerminationException.class, () -> jingdongLendSubmitConvert.convertorToRequest(JSONObject.parseObject("{\n" +
                "    \"repaymentMethod\": \"EQUAL_PRINCIPAL_INTEREST\",\n" +
                "    \"productId\": \"1917980058\",\n" +
                "    \"couponInfo\": {},\n" +
                "    \"cashUseWay\": \"DAILY_CONSUMPTION\",\n" +
                "    \"realLenderInfo\": {\n" +
                "        \"realLenderId\": \"huanbei_001_ht01\"\n" +
                "    },\n" +
                "    \"paymentAmount\": \"4700000\",\n" +
                "    \"userId\": \"6cc88af646f14933a662c85b055cfb47\",\n" +
                "    \"paymentNo\": \"ss21220718461260963\",\n" +
                "    \"bankCardInfo\": {\n" +
                "        \"agreementNo\": \"12022071220102040209\",\n" +
                "        \"bankNo\": \"ICBC\",\n" +
                "        \"bankName\": \"工商银行\",\n" +
                "        \"userTel\": \"1824***08\",\n" +
                "        \"cardNo\": \"6227***44\",\n" +
                "        \"certificateNo\": \"5101***38\",\n" +
                "        \"certificateType\": \"0\",\n" +
                "        \"username\": \"李冰封\"\n" +
                "    },\n" +
                "    \"applyNo\": \"1220720471748012\",\n" +
                "    \"notifyUrl\": \"http://59.151.67.81:1239/inv/crpl/loan/v2\",\n" +
                "    \"paymentTime\": \"20220712183839\",\n" +
                "    \"loanPeriod\": \"12\"\n" +
                "}")));
    }


    @Test
    public void test3() throws Exception {
        HttpReqContextLocal.creation();
        when(userApplyWrapMapper, "getUserApplyBySerial", any(), any()).thenReturn(new UserApply());
        when(lendBasicService, "queryBySerialAndChannel", any(), any()).thenReturn(null);
        when(configsUtil, "getChannelParam", any()).thenReturn(new JSONObject() {
        });
        String str = "{\"sysInfo\":{\"sysCode\":\"sysCode_877d01b94397\",\"sysMsg\":\"sysMsg_eaa928fbe188\",\"sysTime\":\"sysTime_211b1deee2d6\"},\"bizInfo\":{\"emergList\":[{\"emergName\":\"xiayu\",\"emergRelation\":\"PARENT\",\"emergTel\":\"17718131069\"}],\"bizCode\":\"bizCode_1733fe80d53a\",\"bizMsg\":\"bizMsg_4c02c158fb16\"}}";

        JSONObject jsonObject = JSON.parseObject(str);
        Mockito.when(commonService.egressPost(Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.any())).thenReturn(str);
        when(userApplyLogWrapMapper, "getUserApplyLogBySerialAndChannelLatest", any(),any()).thenReturn(new UserApplyLog() {
        });
        when(bindCardServiceImpl,"idempCompelBindCard",any()).thenReturn(null);
        when(creditQueryService, "creditQuery", any(),any()).thenReturn(new QueryCreditResponse() {
        });

        Request request = jingdongLendSubmitConvert.convertorToRequest(JSONObject.parseObject("{\"userId\":\"d956ac4554fe4629b8b51abc3239f89f\",\"applyNo\":\"12305181110066507867\",\"paymentNo\":\"212305181110066578310\",\"paymentTime\":\"20230518111212\",\"productId\":\"1942355213\",\"paymentAmount\":\"1200000\",\"loanPeriod\":\"12\",\"repaymentMethod\":\"EQUAL_PRINCIPAL_INTEREST\",\"notifyUrl\":\"https://jie.baitiao.com/inv/crpl/loan/v2\",\"cashUseWay\":\"DAILY_CONSUMPTION\",\"bankCardInfo\":{\"agreementNo\":\"2023051820526304841\",\"bankName\":\"建设银行\",\"bankNo\":\"CCB\",\"cardNo\":\"6236123412341231863\",\"certificateNo\":\"123123199909095271\",\"certificateType\":\"0\",\"userTel\":\"18512341162\",\"username\":\"张三\"},\"realLenderInfo\":{\"realLenderId\":\"12345789\"},\"ocrInfo\":{\"address\":\"XXXXXXX\",\"ethnicGroups\":\"汉\",\"idNumber\":\"123123199909095271\",\"name\":\"张三\",\"sex\":\"男\",\"signPlace\":\"隆回县公安局\",\"validDate\":\"20170615_20270615\"},\"riskLabelInfo\":{\"orderLimitTest\":\"0\"},\"interactionSource\":\"1\",\"userInfo\":{\"userId\":\"5f656829c8c54aa5b4095c0442cb4acf\",\"username\":\"张三\",\"certNo\":\"123456199909091776\",\"userTel\":\"13212343225\",\"homeAddressArea\":\"石碣镇\",\"homeAddressCity\":\"东莞市\",\"homeAddressCountry\":\"\",\"homeAddressDetail\":\"XXX21 号\",\"homeAddressProvince\":\"广东\",\"unitName\":\"XXXXX 公司\",\"unitTel\":\"\",\"education\":\"MIDDLESCHOOL\",\"marriage\":\"UNMARRIED\",\"monthlyIncome\":\"LEVEL_3\",\"profession\":\"PROFESSION_006\",\"school\":\"XX 中学\",\"ip\":\"123.123.123.123\"}}"));

    }

    /**
     * 字段校验-不通过
     * @throws Exception
     */
    @Test
    public void test4() throws Exception {
        HttpReqContextLocal.creation();
        when(userApplyWrapMapper, "getUserApplyBySerial", any(), any()).thenReturn(new UserApply());
        when(lendBasicService, "queryBySerialAndChannel", any(), any()).thenReturn(null);
        when(configsUtil, "getChannelParam", any()).thenReturn(new JSONObject() {
        });
        String str = "{\"sysInfo\":{\"sysCode\":\"sysCode_877d01b94397\",\"sysMsg\":\"sysMsg_eaa928fbe188\",\"sysTime\":\"sysTime_211b1deee2d6\"},\"bizInfo\":{\"emergList\":[{\"emergRelation\":\"PARENT\",\"emergTel\":\"17718131069\"}],\"bizCode\":\"bizCode_1733fe80d53a\",\"bizMsg\":\"bizMsg_4c02c158fb16\"}}";

        JSONObject jsonObject = JSON.parseObject(str);
        Mockito.when(commonService.egressPost(Mockito.anyString(), Mockito.anyString(), Mockito.any() , Mockito.any())).thenReturn(str);
        when(userApplyLogWrapMapper, "getUserApplyLogBySerialAndChannelLatest", any(),any()).thenReturn(new UserApplyLog() {
        });
        when(bindCardServiceImpl,"idempCompelBindCard",any()).thenReturn(null);
        when(creditQueryService, "creditQuery", any(),any()).thenReturn(new QueryCreditResponse() {
        });
        jingdongLendSubmitConvert.convertorToRequest(JSONObject.parseObject("{\"ocrInfo\":{\"signPlace\":\"遂宁市公安局安居分局\",\"address\":\"四川省遂宁市***2号\",\"validDate\":\"20210622_20410622\",\"sex\":\"女\",\"ethnicGroups\":\"汉\",\"name\":\"米侨\",\"idNumber\":\"510***42\"},\"repaymentMethod\":\"EQUAL_PRINCIPAL_INTEREST\",\"productId\":\"1917980058\",\"couponInfo\":{},\"cashUseWay\":\"DAILY_CONSUMPTION\",\"realLenderInfo\":{\"realLenderId\":\"huanbei_001_yl01\"},\"riskLabelInfo\":{\"orderLimitTest\":\"0\"},\"paymentAmount\":\"600000\",\"userId\":\"36461489702844869947399ae3bf5e07\",\"interactionSource\":\"0\",\"paymentNo\":\"212407021113475726707\",\"bankCardInfo\":{\"agreementNo\":\"2022111720596431383\",\"bankNo\":\"ICBC\",\"bankName\":\"工商银行\",\"userTel\":\"187***88\",\"cardNo\":\"621***98\",\"certificateNo\":\"510***42\",\"certificateType\":\"0\",\"username\":\"米侨\"},\"applyNo\":\"1221014108460689518\",\"notifyUrl\":\"https://jie.baitiao.com/inv/crpl/loan/v2\",\"paymentTime\":\"20240702201425\",\"loanPeriod\":\"12\"}"));
    }


    @Test
    public void test5() throws Exception {
        HttpReqContextLocal.creation();
        when(userApplyWrapMapper, "getUserApplyBySerial", any(), any()).thenReturn(new UserApply());
        when(lendBasicService, "queryBySerialAndChannel", any(), any()).thenReturn(null);
        when(configsUtil, "getChannelParam", any()).thenReturn(new JSONObject() {
        });
        String str = "{\"sysInfo\":{\"sysCode\":\"sysCode_877d01b94397\",\"sysMsg\":\"sysMsg_eaa928fbe188\",\"sysTime\":\"sysTime_211b1deee2d6\"},\"bizInfo\":{\"emergList\":[{\"emergName\":\"xiayu\",\"emergRelation\":\"PARENT\",\"emergTel\":\"17718131069\"}],\"bizCode\":\"bizCode_1733fe80d53a\",\"bizMsg\":\"bizMsg_4c02c158fb16\"}}";

        JSONObject jsonObject = JSON.parseObject(str);
        Mockito.when(commonService.egressPost(Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.any())).thenReturn(str);
        when(userApplyLogWrapMapper, "getUserApplyLogBySerialAndChannelLatest", any(),any()).thenReturn(new UserApplyLog() {
        });
        when(bindCardServiceImpl,"idempCompelBindCard",any()).thenReturn(null);
        when(creditQueryService, "creditQuery", any(),any()).thenReturn(new QueryCreditResponse() {
        });
        LendSubmitRequest request = (LendSubmitRequest)jingdongLendSubmitConvert.convertorToRequest(JSONObject.parseObject("{\"userId\":\"d956ac4554fe4629b8b51abc3239f89f\",\"applyNo\":\"12305181110066507867\",\"paymentNo\":\"212305181110066578310\",\"paymentTime\":\"20230518111212\",\"productId\":\"1942355213\",\"paymentAmount\":\"1200000\",\"loanPeriod\":\"12\",\"repaymentMethod\":\"EQUAL_PRINCIPAL_INTEREST\",\"notifyUrl\":\"https://jie.baitiao.com/inv/crpl/loan/v2\",\"cashUseWay\":\"DAILY_CONSUMPTION\",\"bankCardInfo\":{\"agreementNo\":\"2023051820526304841\",\"bankName\":\"建设银行\",\"bankNo\":\"CCB\",\"cardNo\":\"6236123412341231863\",\"certificateNo\":\"123123199909095271\",\"certificateType\":\"0\",\"userTel\":\"18512341162\",\"username\":\"张三\"},\"realLenderInfo\":{\"realLenderId\":\"12345789\"},\"ocrInfo\":{\"address\":\"XXXXXXX\",\"ethnicGroups\":\"汉\",\"idNumber\":\"123123199909095271\",\"name\":\"张三\",\"sex\":\"男\",\"signPlace\":\"隆回县公安局\",\"validDate\":\"20170615_20270615\"},\"riskLabelInfo\":{\"orderLimitTest\":\"0\"},\"interactionSource\":\"1\",\"userInfo\":{\"userId\":\"5f656829c8c54aa5b4095c0442cb4acf\",\"username\":\"张三\",\"certNo\":\"123456199909091776\",\"userTel\":\"13212343225\",\"homeAddressArea\":\"石碣镇\",\"homeAddressCity\":\"东莞市\",\"homeAddressCountry\":\"\",\"homeAddressDetail\":\"XXX21 号\",\"homeAddressProvince\":\"广东\",\"unitName\":\"XXXXX 公司\",\"unitTel\":\"\",\"education\":\"MIDDLESCHOOL\",\"marriage\":\"UNMARRIED\",\"monthlyIncome\":\"LEVEL_3\",\"profession\":\"PROFESSION_006\",\"school\":\"XX 中学\",\"ip\":\"123.123.123.123\"}}"));
        JingdongLendSubmitRequest jingdongLendSubmitRequest = JSON
                .parseObject(request.getOriginRequest(), JingdongLendSubmitRequest.class);
        SceneSupplymentReq withdrawContactInfo = jingDongBeforeLendSubmitService.getWithdrawContactInfo("",channel(), request.getUserId(), jingdongLendSubmitRequest);
    }
}
