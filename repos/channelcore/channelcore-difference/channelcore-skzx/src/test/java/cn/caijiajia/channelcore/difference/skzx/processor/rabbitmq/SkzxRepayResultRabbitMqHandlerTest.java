package cn.caijiajia.channelcore.difference.skzx.processor.rabbitmq;


import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.skzx.service.repay.SkzxRepayPlanService;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.integration.http.feign.repayengine.RepayengineDelegator;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.mockito.stubbing.Answer;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;

/**
 * @author wuxiaoxing
 * @date 2023/1/6 14:28
 */
public class SkzxRepayResultRabbitMqHandlerTest {

    @InjectMocks
    private SkzxRepayResultRabbitMqHandler skzxRepayResultRabbitMqHandler;

    @Mock
    private ILendBasicService lendBasicService;

    @Mock
    private IRepayPlanService repayPlanService;

    @Spy
    private SkzxRepayPlanService skzxRepayPlanService;

    @Mock
    private IRepayBasicService repayBasicService;

    @Mock
    private CommonService commonService;

    @Mock
    private RepayengineDelegator repayengineDelegator;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        ReflectionTestUtils.setField(skzxRepayPlanService, "lendBasicService", lendBasicService);

        Mockito.when(lendBasicService.queryByOrderNoAndChannel(Mockito.anyString(),Mockito.anyString()))
                .thenAnswer((Answer<LendOrder>) invocationOnMock -> {
                    LendOrder lendOrder= new LendOrder();
                    lendOrder.setOrderNo("AS202301051000029");
                    lendOrder.setSerial("LR6329736946088411136");
                    lendOrder.setChannel("SKZX");
                    lendOrder.setCuid("PUR6329076739687579650");
                    lendOrder.setLoanStatus(LendOrderStatusEnum.PAY_OFF.name());
                    lendOrder.setUpdatedAt(new Date());
                    return lendOrder;
                });

        Mockito.when(lendBasicService.queryExtBySerialAndChannel(Mockito.anyString(),Mockito.anyString()))
                .thenAnswer((Answer<LendOrderExt>) invocationOnMock -> {
                    String result = "{\"assetId\":\"FOCUS_LOAN\",\"bank\":\"FOCUS_LOAN\",\"businessType\":\"API_ASSET\",\"channel\":\"SKZX\",\"createdAt\":1672891219000,\"extInfo\":\"{\\\"idCardOcrInfo\\\":{\\\"idCardNoOCR\\\":\\\"4503**********3654\\\",\\\"duetimeOCR\\\":\\\"20400101\\\",\\\"nameOCR\\\":\\\"金*\\\",\\\"negative\\\":\\\"4eba3776e1fc615bfeb419999ab14fe9\\\",\\\"addressOCR\\\":\\\"广东省*******************68室\\\",\\\"ethnicOCR\\\":\\\"汉\\\",\\\"beginTimeOCR\\\":\\\"20150220\\\",\\\"positive\\\":\\\"3f31aad51043a2bf83d5a34e36c5e5eb\\\",\\\"sexOCR\\\":\\\"M\\\",\\\"issueOrgOCR\\\":\\\"昌吉市公安局\\\"},\\\"geoInfo\\\":{\\\"latitude\\\":\\\"22.535648\\\",\\\"longitude\\\":\\\"114.029214\\\"},\\\"repayMethod\\\":\\\"01\\\",\\\"api_appen_lend_available_limit\\\":9900000,\\\"loanAmt\\\":\\\"1000.00\\\",\\\"loanApplyNo\\\":\\\"LR6329736946088411136\\\",\\\"userId\\\":\\\"PUR6329076739687579650\\\",\\\"agreementTime\\\":\\\"2023-01-05T09:46:28.000+0800\\\",\\\"bankCardInfo\\\":{\\\"bankCode\\\":\\\"0004\\\",\\\"bankCardNo\\\":\\\"6236691671002049878\\\",\\\"userMobile\\\":\\\"17866661903\\\",\\\"idCardNo\\\":\\\"450300198410113654\\\",\\\"userName\\\":\\\"金融\\\"},\\\"loanTime\\\":\\\"2023-01-05T09:46:28.000+0800\\\",\\\"productCode\\\":\\\"3099\\\",\\\"loanPurpose\\\":\\\"06\\\",\\\"partnerCreditNo\\\":\\\"449083d5-8312-42ae-80ec-813aa63e5981\\\",\\\"term\\\":\\\"12\\\"}\",\"firstOrderNo\":\"AS202301051000010\",\"id\":1522,\"innerSerial\":\"560008d8-9293-44f8-bfbb-17c44d34e66a\",\"message\":\"已放款\",\"orderNo\":\"AS202301051000010\",\"serial\":\"LR6329736946088411136\",\"status\":\"SUCCESS\",\"uid\":\"0896fee4-2295-4136-9035-7124c4e8ad3f\",\"updatedAt\":1672891506000}";
                    return JSON.parseObject(result,LendOrderExt.class);
                });

        Mockito.when(repayPlanService.getRepayPlan(Mockito.any()))
                .thenAnswer((Answer<OrderInfoResp>) invocationOnMock -> {
                    String result = "{\"accountNo\":\"0131624796392213\",\"annualFeeRate\":26.99000000,\"assetId\":\"FOCUS_LOAN\",\"bank\":\"FOCUS_LOAN\",\"businessType\":\"API_ASSET\",\"cusOrderNo\":\"316247963931543326\",\"discountedEarlySettleFee\":0,\"earlySettleAmount\":0,\"exceedDay\":0,\"exceedStatus\":\"M0\",\"feeRate\":0.02249167,\"firstInterestDate\":1672848000000,\"interestRate\":0.00065500,\"lendCardId\":\"c5eac112-d471-4359-97ed-11f3a0cb2b02\",\"lendStatus\":\"LENDING\",\"lendTime\":1672891504000,\"orderNo\":\"AS202301051000010\",\"orderType\":\"API_ASSET\",\"originalEarlySettleFee\":0,\"plans\":[{\"amount\":9601,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":2249,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":7352,\"repaidAt\":1672382939000,\"repaymentDate\":1675526400000,\"stageNo\":1,\"stagePlanNo\":\"AS2023010510000101200\",\"warrantyFee\":0},{\"amount\":9601,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":2084,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":7517,\"repaidAt\":1672382847000,\"repaymentDate\":1677945600000,\"stageNo\":2,\"stagePlanNo\":\"AS2023010510000101201\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1915,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1915,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":7686,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":7686,\"repaymentDate\":1680624000000,\"stageNo\":3,\"stagePlanNo\":\"AS2023010510000101202\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1742,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1742,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":7859,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":7859,\"repaymentDate\":1683216000000,\"stageNo\":4,\"stagePlanNo\":\"AS2023010510000101203\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1565,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1565,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8036,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8036,\"repaymentDate\":1685894400000,\"stageNo\":5,\"stagePlanNo\":\"AS2023010510000101204\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1384,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1384,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8217,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8217,\"repaymentDate\":1688486400000,\"stageNo\":6,\"stagePlanNo\":\"AS2023010510000101205\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1200,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1200,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8401,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8401,\"repaymentDate\":1691164800000,\"stageNo\":7,\"stagePlanNo\":\"AS2023010510000101206\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1011,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1011,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8590,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8590,\"repaymentDate\":1693843200000,\"stageNo\":8,\"stagePlanNo\":\"AS2023010510000101207\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":817,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":817,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8784,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8784,\"repaymentDate\":1696435200000,\"stageNo\":9,\"stagePlanNo\":\"AS2023010510000101208\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":620,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":620,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8981,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8981,\"repaymentDate\":1699113600000,\"stageNo\":10,\"stagePlanNo\":\"AS2023010510000101209\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":418,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":418,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":9183,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":9183,\"repaymentDate\":1701705600000,\"stageNo\":11,\"stagePlanNo\":\"AS2023010510000101210\",\"warrantyFee\":0},{\"amount\":9605,\"exceedStatus\":\"M0\",\"fee\":211,\"interest\":0,\"lateFee\":0,\"leftAmount\":9605,\"leftFee\":211,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":9394,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":9394,\"repaymentDate\":1704384000000,\"stageNo\":12,\"stagePlanNo\":\"AS2023010510000101211\",\"warrantyFee\":0}],\"principal\":100000,\"totalStage\":12,\"uid\":\"0896fee4-2295-4136-9035-7124c4e8ad3f\"}";
                    return JSON.parseObject(result,OrderInfoResp.class);
                });

        Mockito.when(repayBasicService.queryBySerialAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer((Answer<RepayOrder>) invocationOnMock -> {
                    return null;
                });

        Mockito.when(commonService.egressPost(Mockito.anyString(),Mockito.anyString(),Mockito.any(),Mockito.any(),Mockito.any()))
                .thenAnswer((Answer<Object>) invocationOnMock -> {
                    System.out.println(JSON.toJSONString(invocationOnMock.getArguments()[2]));
                    return null;
                });

        Mockito.when(repayengineDelegator.queryApplyResult(Mockito.any()))
                .thenAnswer((Answer<RepayApplyResultResp>) invocationOnMock -> {
                    String result = "{\"bizSerial\":\"72b706cc-c829-41ef-a6e0-e6f6d9f2dec7\",\"createAt\":1673333153000,\"extInfoMap\":{\"sceneCode\":\"usr_mdt\",\"extRepayType\":\"\",\"assetType\":\"heavyAsset\"},\"failureAmount\":74009,\"lockSerial\":\"e65ea055-9951-469f-a9cc-bcd0b055d7fe\",\"message\":\"啊啊啊\",\"reduceAmount\":0,\"repayAmount\":74009,\"repayApplyNo\":\"e65ea055-9951-469f-a9cc-bcd0b055d7fe\",\"repayApplySplit\":false,\"repayDetailList\":[{\"deductDesc\":\"前序扣款单扣款失败:DeductBill(uid=0896fee4-2295-4136-9035-7124c4e8ad3f, repayApplyNo=e65ea055-9951-469f-a9cc-bcd0b055d7fe, repaymentBillN\",\"deductStatus\":\"ABORTED\",\"payChannel\":\"PAYMENT\",\"payType\":\"DEBIT_CARD\",\"repayChannel\":\"PAYMENT\",\"stagePlanNo\":\"-\"}],\"repayTag\":\"\",\"repayType\":\"BY_STAGE_PLAN\",\"repayWay\":\"AUTO_DEDUCT\",\"requestSource\":\"APP\",\"stageOrderNoList\":[\"AS202301061000011\"],\"stagePlanItemList\":[{\"amount\":74009,\"stageOrderNo\":\"AS202301061000011\",\"stagePlanNo\":\"AS2023010610000110602\"}],\"stagePlanNoList\":[\"AS2023010610000110602\"],\"standardCodeList\":[\"P100034\"],\"status\":\"FAILURE\",\"successAmount\":0,\"uid\":\"0896fee4-2295-4136-9035-7124c4e8ad3f\",\"updateAt\":1673333154000}";
                    RepayApplyResultResp repayApplyResultResp = JSON.parseObject(result, RepayApplyResultResp.class);
                    repayApplyResultResp.getStagePlanItemList().forEach(e->{
                        e.setStageOrderNo("AS202301051000029");
                    });
                    return repayApplyResultResp;
                });



        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.SKZX.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.SKZX.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.SKZX.getChannel());
    }

    @Test
    public void testHandle(){
        String messgae = "{\"payResultItemList\":[{\"payType\":\"DEBIT_CARD\",\"payInstrumentNo\":\"6200***93\",\"repayChannel\":\"\",\"failureAmount\":0,\"message\":\"\",\"successAmount\":30000}],\"reduceAmount\":0,\"bizSerial\":\"219067e3-bba6-4a51-aacb-f0e33bdc63c0\",\"stageOrderNoList\":[\"AS202301051000029\"],\"failureAmount\":0,\"repayTag\":\"\",\"mq_request_id\":\"e9efa6f2-3cd0-47d1-a6df-800c0be29158\",\"repayType\":\"BY_STAGE_PLAN\",\"uid\":\"b254d635-108f-4b70-8709-a8650c879172\",\"repayWay\":\"AUTO_DEDUCT\",\"repayEnhanceDetailList\":[{\"repaymentAmount\":30000,\"deductType\":\"AUTO_DEDUCT\",\"warrantyFee\":0,\"fee\":22492,\"orderStatus\":\"LENDING\",\"planStatus\":\"LENDING\",\"leftLateFee\":0,\"repaymentWarrantyFee\":0,\"repaymentInterest\":0,\"principal\":73521,\"uid\":\"b254d635-108f-4b70-8709-a8650c879172\",\"bank\":\"FOCUS_LOAN\",\"leftPrincipal\":43521,\"interest\":0,\"assetId\":\"FOCUS_LOAN\",\"accountNo\":\"0131624797472213\",\"leftAmount\":66013,\"leftInterest\":0,\"repaymentPrincipal\":30000,\"repaymentCompoundInterest\":0,\"supportAnyRepayInd\":\"N\",\"amount\":96013,\"orderNo\":\"AS202301051000029\",\"planExceedStatus\":\"M0\",\"annualFeeRate\":26.99000000,\"repaymentLateFee\":0,\"repaymentEarlySettleFee\":0,\"repaymentFee\":0,\"stagePlanNo\":\"AS2023010510000291200\",\"leftFee\":22492,\"stage\":1,\"earlySettleFee\":0,\"lateFee\":0,\"businessType\":\"API_ASSET\",\"leftEarlySettleFee\":0,\"leftWarrantyFee\":0,\"productCd\":\"API_ASSET_SELF\"}],\"sceneCode\":\"usr_mdt\",\"standardCodeList\":[],\"rebackAmount\":0,\"rebackChannel\":\"\",\"lockSerial\":\"c6d96077-ce92-4e6f-921e-f49db88c4aa6\",\"requestSource\":\"APP\",\"message\":\"\",\"successAmount\":30000,\"repayApplySplit\":true,\"extInfoMap\":{\"extRepayType\":\"\",\"assetType\":\"heavyAsset\"},\"stagePlanNoList\":[\"AS2023010510000291200\"],\"repayChannel\":\"\",\"finishedTime\":1672976421000,\"repayApplyNo\":\"c6d96077-ce92-4e6f-921e-f49db88c4aa6\",\"repayDetailList\":[{\"principle\":30000,\"warrantyFee\":0,\"fee\":0,\"compoundInterest\":0,\"repayAmount\":30000,\"deductStartedAt\":1672976420803,\"uid\":\"b254d635-108f-4b70-8709-a8650c879172\",\"deductCreatedAt\":1672976420000,\"payType\":\"DEBIT_CARD\",\"deductEndedAt\":1672976420880,\"interest\":0,\"deductBillNo\":\"bee83a8d-fd7f-48b3-b323-64c214ba7038\",\"orderNo\":\"AS202301051000029\",\"deductDesc\":\"入账成功\",\"recordEndedAt\":1672976422040,\"stagePlanNo\":\"AS2023010510000291200\",\"repayChannel\":\"ALLINPAY\",\"earlySettleFee\":0,\"lateFee\":0,\"deductStatus\":\"RECORD_SUCCESS\",\"payChannel\":\"PAYMENT\",\"recordStartedAt\":1672976421659,\"customerNo\":\"013162479747\"}],\"status\":\"SUCCESS\"}";
        skzxRepayResultRabbitMqHandler.handle(JSON.parseObject(messgae, RepayApplyResultMsg.class));


        RepayApplyResultMsg request = JSON.parseObject(messgae, RepayApplyResultMsg.class);
        request.setRepayDetailList(null);
        skzxRepayResultRabbitMqHandler.handle(request);
    }
}