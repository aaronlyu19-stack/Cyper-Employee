package cn.caijiajia.channelcore.difference.skzx.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.skzx.service.repay.SkzxRepayPlanService;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.mockito.stubbing.Answer;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * @author wuxiaoxing
 * @date 2023/1/6 15:30
 */
public class SkzxRepayQueryConvertTest {

    @InjectMocks
    private SkzxRepayQueryConvert skzxRepayQueryConvert;

    @Spy
    private SkzxRepayPlanService skzxRepayPlanService;

    @Mock
    private ILendBasicService lendBasicService;

    @Mock
    private IRepayPlanService repayPlanService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
        ReflectionTestUtils.setField(skzxRepayPlanService, "lendBasicService", lendBasicService);

        Mockito.when(lendBasicService.queryExtBySerialAndChannel(Mockito.anyString(),Mockito.anyString()))
                .thenAnswer((Answer<LendOrderExt>) invocationOnMock -> {
                    String result = "{\"assetId\":\"FOCUS_LOAN\",\"bank\":\"FOCUS_LOAN\",\"businessType\":\"API_ASSET\",\"channel\":\"SKZX\",\"createdAt\":1672891219000,\"extInfo\":\"{\\\"idCardOcrInfo\\\":{\\\"idCardNoOCR\\\":\\\"4503**********3654\\\",\\\"duetimeOCR\\\":\\\"20400101\\\",\\\"nameOCR\\\":\\\"金*\\\",\\\"negative\\\":\\\"4eba3776e1fc615bfeb419999ab14fe9\\\",\\\"addressOCR\\\":\\\"广东省*******************68室\\\",\\\"ethnicOCR\\\":\\\"汉\\\",\\\"beginTimeOCR\\\":\\\"20150220\\\",\\\"positive\\\":\\\"3f31aad51043a2bf83d5a34e36c5e5eb\\\",\\\"sexOCR\\\":\\\"M\\\",\\\"issueOrgOCR\\\":\\\"昌吉市公安局\\\"},\\\"geoInfo\\\":{\\\"latitude\\\":\\\"22.535648\\\",\\\"longitude\\\":\\\"114.029214\\\"},\\\"repayMethod\\\":\\\"01\\\",\\\"api_appen_lend_available_limit\\\":9900000,\\\"loanAmt\\\":\\\"1000.00\\\",\\\"loanApplyNo\\\":\\\"LR6329736946088411136\\\",\\\"userId\\\":\\\"PUR6329076739687579650\\\",\\\"agreementTime\\\":\\\"2023-01-05T09:46:28.000+0800\\\",\\\"bankCardInfo\\\":{\\\"bankCode\\\":\\\"0004\\\",\\\"bankCardNo\\\":\\\"6236691671002049878\\\",\\\"userMobile\\\":\\\"17866661903\\\",\\\"idCardNo\\\":\\\"450300198410113654\\\",\\\"userName\\\":\\\"金融\\\"},\\\"loanTime\\\":\\\"2023-01-05T09:46:28.000+0800\\\",\\\"productCode\\\":\\\"3099\\\",\\\"loanPurpose\\\":\\\"06\\\",\\\"partnerCreditNo\\\":\\\"449083d5-8312-42ae-80ec-813aa63e5981\\\",\\\"term\\\":\\\"12\\\"}\",\"firstOrderNo\":\"AS202301051000010\",\"id\":1522,\"innerSerial\":\"560008d8-9293-44f8-bfbb-17c44d34e66a\",\"message\":\"已放款\",\"orderNo\":\"AS202301051000010\",\"serial\":\"LR6329736946088411136\",\"status\":\"SUCCESS\",\"uid\":\"0896fee4-2295-4136-9035-7124c4e8ad3f\",\"updatedAt\":1672891506000}";
                    return JSON.parseObject(result,LendOrderExt.class);
                });

        Mockito.when(repayPlanService.getRepayPlan(Mockito.any()))
                .thenAnswer((Answer<OrderInfoResp>) invocationOnMock -> {
                    return JSON.parseObject("{\"accountNo\":\"0131624796392213\",\"annualFeeRate\":26.99000000,\"assetId\":\"FOCUS_LOAN\",\"bank\":\"FOCUS_LOAN\",\"businessType\":\"API_ASSET\",\"cusOrderNo\":\"316247963931543326\",\"discountedEarlySettleFee\":0,\"earlySettleAmount\":0,\"exceedDay\":0,\"exceedStatus\":\"M0\",\"feeRate\":0.02249167,\"firstInterestDate\":1672848000000,\"interestRate\":0.00065500,\"lendCardId\":\"c5eac112-d471-4359-97ed-11f3a0cb2b02\",\"lendStatus\":\"LENDING\",\"lendTime\":1672891504000,\"orderNo\":\"AS202301051000010\",\"orderType\":\"API_ASSET\",\"originalEarlySettleFee\":0,\"plans\":[{\"amount\":9601,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":2249,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":7352,\"repaidAt\":1672382939000,\"repaymentDate\":1675526400000,\"stageNo\":1,\"stagePlanNo\":\"AS2023010510000101200\",\"warrantyFee\":0},{\"amount\":9601,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":2084,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":7517,\"repaidAt\":1672382847000,\"repaymentDate\":1677945600000,\"stageNo\":2,\"stagePlanNo\":\"AS2023010510000101201\",\"warrantyFee\":0},{\"amount\":9601,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":1915,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":7686,\"repaidAt\":1672384743000,\"repaymentDate\":1680624000000,\"stageNo\":3,\"stagePlanNo\":\"AS2023010510000101202\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1742,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1742,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":7859,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":7859,\"repaymentDate\":1683216000000,\"stageNo\":4,\"stagePlanNo\":\"AS2023010510000101203\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1565,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1565,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8036,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8036,\"repaymentDate\":1685894400000,\"stageNo\":5,\"stagePlanNo\":\"AS2023010510000101204\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1384,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1384,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8217,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8217,\"repaymentDate\":1688486400000,\"stageNo\":6,\"stagePlanNo\":\"AS2023010510000101205\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1200,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1200,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8401,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8401,\"repaymentDate\":1691164800000,\"stageNo\":7,\"stagePlanNo\":\"AS2023010510000101206\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1011,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1011,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8590,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8590,\"repaymentDate\":1693843200000,\"stageNo\":8,\"stagePlanNo\":\"AS2023010510000101207\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":817,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":817,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8784,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8784,\"repaymentDate\":1696435200000,\"stageNo\":9,\"stagePlanNo\":\"AS2023010510000101208\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":620,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":620,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8981,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8981,\"repaymentDate\":1699113600000,\"stageNo\":10,\"stagePlanNo\":\"AS2023010510000101209\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":418,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":418,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":9183,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":9183,\"repaymentDate\":1701705600000,\"stageNo\":11,\"stagePlanNo\":\"AS2023010510000101210\",\"warrantyFee\":0},{\"amount\":9605,\"exceedStatus\":\"M0\",\"fee\":211,\"interest\":0,\"lateFee\":0,\"leftAmount\":9605,\"leftFee\":211,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":9394,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":9394,\"repaymentDate\":1704384000000,\"stageNo\":12,\"stagePlanNo\":\"AS2023010510000101211\",\"warrantyFee\":0}],\"principal\":100000,\"totalStage\":12,\"uid\":\"0896fee4-2295-4136-9035-7124c4e8ad3f\"}",OrderInfoResp.class);
                });

        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.SKZX.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.SKZX.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.SKZX.getChannel());
    }

    @Test
    public void testConvertor() {

        Request request = skzxRepayQueryConvert.convertorToRequest("{\"repayApplyNo\":\"LR63297369460884111111\",\"userId\":\"PUR6329076739687579650\"}");
        System.out.println(JSON.toJSONString(request));

        RepayQueryResponse repayQueryResponse = JSON.parseObject("{\"amount\":9601,\"createTime\":1672901334000,\"fee\":2249,\"innerSerial\":\"0819f8d6-c8ae-4b43-999c-99788c43c97c\",\"interest\":0,\"lateFee\":0,\"periodNos\":\"[1]\",\"prepaymentFee\":0,\"principal\":7352,\"repayApplyResultResp\":{\"bizSerial\":\"0819f8d6-c8ae-4b43-999c-99788c43c97c\",\"createAt\":1672901337000,\"extInfoMap\":{\"assetType\":\"heavyAsset\"},\"failureAmount\":0,\"lockSerial\":\"32918e46-4f15-404a-b5e6-96dbace842de\",\"rebackAmount\":0,\"rebackCardNo\":\"\",\"rebackChannel\":\"\",\"reduceAmount\":0,\"repayAmount\":9601,\"repayApplyNo\":\"32918e46-4f15-404a-b5e6-96dbace842de\",\"repayApplySplit\":false,\"repayDetailList\":[{\"deductDesc\":\"入账成功\",\"deductStatus\":\"RECORD_SUCCESS\",\"earlySettleFee\":0,\"fee\":2249,\"interest\":0,\"lateFee\":0,\"orderNo\":\"AS202301051000010\",\"payChannel\":\"PAYMENT\",\"payType\":\"DEBIT_CARD\",\"principle\":7352,\"repayAmount\":9601,\"repayChannel\":\"BAOFOOPAY\",\"stagePlanNo\":\"AS2023010510000101200\",\"warrantyFee\":0}],\"repayTag\":\"\",\"repayType\":\"BY_STAGE_PLAN\",\"repayWay\":\"MANUAL_REPAY\",\"requestSource\":\"SKZX\",\"stageOrderNoList\":[\"AS202301051000010\"],\"stagePlanItemList\":[{\"amount\":9601,\"stageOrderNo\":\"AS202301051000010\",\"stagePlanNo\":\"AS2023010510000101200\"}],\"stagePlanNoList\":[\"AS2023010510000101200\"],\"standardCodeList\":[],\"status\":\"SUCCESS\",\"successAmount\":9601,\"uid\":\"0896fee4-2295-4136-9035-7124c4e8ad3f\",\"updateAt\":1672901339000},\"repaymentId\":\"LR63297369460884111111\",\"result\":\"S\",\"resultTime\":1672901401000,\"thirdOrderNo\":\"LR6329736946088411136\",\"userId\":\"PUR6329076739687579650\",\"warrantyFee\":0}",RepayQueryResponse.class);

        RepayOrder repayOrder = JSON.parseObject("{\"channel\":\"SKZX\",\"createdAt\":1672901334000,\"cuid\":\"PUR6329076739687579650\",\"extInfo\":\"{\\\"bankCardInfo\\\":{\\\"bankCardNo\\\":\\\"6236691671002049878\\\",\\\"bankCode\\\":\\\"0004\\\",\\\"idCardNo\\\":\\\"450300198410113654\\\",\\\"userMobile\\\":\\\"17866661903\\\",\\\"userName\\\":\\\"金融\\\"},\\\"loanApplyNo\\\":\\\"LR6329736946088411136\\\",\\\"partnerLoanNo\\\":\\\"LR6329736946088411136\\\",\\\"repayAmt\\\":\\\"10.00\\\",\\\"repayApplyNo\\\":\\\"LR63297369460884111111\\\",\\\"repayTime\\\":\\\"20230105110000\\\",\\\"repayType\\\":\\\"1\\\",\\\"userId\\\":\\\"PUR6329076739687579650\\\",\\\"withholdFlag\\\":\\\"Y\\\"}\",\"id\":1259,\"innerSerial\":\"0819f8d6-c8ae-4b43-999c-99788c43c97c\",\"orderNo\":\"AS202301051000010\",\"repayFrom\":\"MANUAL_REPAY\",\"repayType\":\"SINGLE\",\"resultInfo\":\"{\\\"bizSerial\\\":\\\"0819f8d6-c8ae-4b43-999c-99788c43c97c\\\",\\\"createAt\\\":1672901337000,\\\"extInfoMap\\\":{\\\"assetType\\\":\\\"heavyAsset\\\"},\\\"failureAmount\\\":0,\\\"lockSerial\\\":\\\"32918e46-4f15-404a-b5e6-96dbace842de\\\",\\\"rebackAmount\\\":0,\\\"rebackCardNo\\\":\\\"\\\",\\\"rebackChannel\\\":\\\"\\\",\\\"reduceAmount\\\":0,\\\"repayAmount\\\":9601,\\\"repayApplyNo\\\":\\\"32918e46-4f15-404a-b5e6-96dbace842de\\\",\\\"repayApplySplit\\\":false,\\\"repayDetailList\\\":[{\\\"deductDesc\\\":\\\"入账成功\\\",\\\"deductStatus\\\":\\\"RECORD_SUCCESS\\\",\\\"earlySettleFee\\\":0,\\\"fee\\\":2249,\\\"interest\\\":0,\\\"lateFee\\\":0,\\\"orderNo\\\":\\\"AS202301051000010\\\",\\\"payChannel\\\":\\\"PAYMENT\\\",\\\"payType\\\":\\\"DEBIT_CARD\\\",\\\"principle\\\":7352,\\\"repayAmount\\\":9601,\\\"repayChannel\\\":\\\"BAOFOOPAY\\\",\\\"stagePlanNo\\\":\\\"AS2023010510000101200\\\",\\\"warrantyFee\\\":0}],\\\"repayTag\\\":\\\"\\\",\\\"repayType\\\":\\\"BY_STAGE_PLAN\\\",\\\"repayWay\\\":\\\"MANUAL_REPAY\\\",\\\"requestSource\\\":\\\"SKZX\\\",\\\"stageOrderNoList\\\":[\\\"AS202301051000010\\\"],\\\"stagePlanItemList\\\":[{\\\"amount\\\":9601,\\\"stageOrderNo\\\":\\\"AS202301051000010\\\",\\\"stagePlanNo\\\":\\\"AS2023010510000101200\\\"}],\\\"stagePlanNoList\\\":[\\\"AS2023010510000101200\\\"],\\\"standardCodeList\\\":[],\\\"status\\\":\\\"SUCCESS\\\",\\\"successAmount\\\":9601,\\\"uid\\\":\\\"0896fee4-2295-4136-9035-7124c4e8ad3f\\\",\\\"updateAt\\\":1672901339000}\",\"serial\":\"LR63297369460884111111\",\"stages\":\"[1]\",\"status\":\"REPAY_SUCCESS\",\"uid\":\"0896fee4-2295-4136-9035-7124c4e8ad3f\",\"updatedAt\":1672901401000}",RepayOrder.class);
        OrderInfoResp orderInfoResp =JSON.parseObject("{\"accountNo\":\"0131624796392213\",\"annualFeeRate\":26.99000000,\"assetId\":\"FOCUS_LOAN\",\"bank\":\"FOCUS_LOAN\",\"businessType\":\"API_ASSET\",\"cusOrderNo\":\"316247963931543326\",\"discountedEarlySettleFee\":0,\"earlySettleAmount\":0,\"exceedDay\":0,\"exceedStatus\":\"M0\",\"feeRate\":0.02249167,\"firstInterestDate\":1672848000000,\"interestRate\":0.00065500,\"lendCardId\":\"c5eac112-d471-4359-97ed-11f3a0cb2b02\",\"lendStatus\":\"LENDING\",\"lendTime\":1672891504000,\"orderNo\":\"AS202301051000010\",\"orderType\":\"API_ASSET\",\"originalEarlySettleFee\":0,\"plans\":[{\"amount\":9601,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":2249,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":7352,\"repaidAt\":1672382939000,\"repaymentDate\":1675526400000,\"stageNo\":1,\"stagePlanNo\":\"AS2023010510000101200\",\"warrantyFee\":0},{\"amount\":9601,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":2084,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":7517,\"repaidAt\":1672382847000,\"repaymentDate\":1677945600000,\"stageNo\":2,\"stagePlanNo\":\"AS2023010510000101201\",\"warrantyFee\":0},{\"amount\":9601,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":1915,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":7686,\"repaidAt\":1672384743000,\"repaymentDate\":1680624000000,\"stageNo\":3,\"stagePlanNo\":\"AS2023010510000101202\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1742,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1742,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":7859,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":7859,\"repaymentDate\":1683216000000,\"stageNo\":4,\"stagePlanNo\":\"AS2023010510000101203\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1565,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1565,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8036,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8036,\"repaymentDate\":1685894400000,\"stageNo\":5,\"stagePlanNo\":\"AS2023010510000101204\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1384,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1384,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8217,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8217,\"repaymentDate\":1688486400000,\"stageNo\":6,\"stagePlanNo\":\"AS2023010510000101205\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1200,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1200,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8401,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8401,\"repaymentDate\":1691164800000,\"stageNo\":7,\"stagePlanNo\":\"AS2023010510000101206\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1011,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1011,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8590,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8590,\"repaymentDate\":1693843200000,\"stageNo\":8,\"stagePlanNo\":\"AS2023010510000101207\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":817,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":817,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8784,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8784,\"repaymentDate\":1696435200000,\"stageNo\":9,\"stagePlanNo\":\"AS2023010510000101208\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":620,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":620,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8981,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8981,\"repaymentDate\":1699113600000,\"stageNo\":10,\"stagePlanNo\":\"AS2023010510000101209\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":418,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":418,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":9183,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":9183,\"repaymentDate\":1701705600000,\"stageNo\":11,\"stagePlanNo\":\"AS2023010510000101210\",\"warrantyFee\":0},{\"amount\":9605,\"exceedStatus\":\"M0\",\"fee\":211,\"interest\":0,\"lateFee\":0,\"leftAmount\":9605,\"leftFee\":211,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":9394,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":9394,\"repaymentDate\":1704384000000,\"stageNo\":12,\"stagePlanNo\":\"AS2023010510000101211\",\"warrantyFee\":0}],\"principal\":100000,\"totalStage\":12,\"uid\":\"0896fee4-2295-4136-9035-7124c4e8ad3f\"}",OrderInfoResp.class);
        LendOrder lendOrder = JSON.parseObject("{\"amount\":100000,\"auditStatus\":\"audited\",\"bankCardNo\":\"6236691671002049878\",\"bankName\":\"CCB\",\"channel\":\"SKZX\",\"createdAt\":1672891216000,\"cuid\":\"PUR6329076739687579650\",\"id\":2139,\"lendDate\":1672848000000,\"lentTime\":1672891506000,\"loanStatus\":\"LEND_SUCCESS\",\"message\":\"已放款\",\"orderNo\":\"AS202301051000010\",\"purpose\":\"支付其他消费款\",\"serial\":\"LR6329736946088411136\",\"stage\":12,\"uid\":\"0896fee4-2295-4136-9035-7124c4e8ad3f\",\"updatedAt\":1672891506000}",LendOrder.class);
        HttpReqContextLocal.get().refreshArgument("serviceDataRepayOrder", repayOrder);
        HttpReqContextLocal.get().refreshArgument("serviceDataOrderPlan", orderInfoResp);
        HttpReqContextLocal.get().refreshArgument("serviceDataLendOrder", lendOrder);

        Response response = skzxRepayQueryConvert.convertToDto(repayQueryResponse);
        System.out.println(JSON.toJSONString(response));

    }

    @Test
    public void testConvertToDto_RepaySuccess() {
        RepayQueryResponse repayQueryResponse = buildRepayQueryResponse(9601);
        RepayOrder repayOrder = buildRepayOrder("REPAY_SUCCESS");
        OrderInfoResp orderInfoResp = buildOrderInfoResp();
        LendOrder lendOrder = buildLendOrder();

        setupHttpContext(repayOrder, orderInfoResp, lendOrder);

        Response response = skzxRepayQueryConvert.convertToDto(repayQueryResponse);

        System.out.println(JSON.toJSONString(response));
    }

    @Test
    public void testConvertToDto_SubmitFail_WithSuccessAmount() {
        RepayQueryResponse repayQueryResponse = buildRepayQueryResponse(5000);
        RepayOrder repayOrder = buildRepayOrder("SUBMIT_FAIL");
        OrderInfoResp orderInfoResp = buildOrderInfoResp();
        LendOrder lendOrder = buildLendOrder();

        setupHttpContext(repayOrder, orderInfoResp, lendOrder);

        Response response = skzxRepayQueryConvert.convertToDto(repayQueryResponse);

        System.out.println(JSON.toJSONString(response));
    }

    @Test
    public void testConvertToDto_SubmitFail_WithZeroSuccessAmount() {
        RepayQueryResponse repayQueryResponse = buildRepayQueryResponse(0);
        RepayOrder repayOrder = buildRepayOrder("SUBMIT_FAIL");
        OrderInfoResp orderInfoResp = buildOrderInfoResp();
        LendOrder lendOrder = buildLendOrder();

        setupHttpContext(repayOrder, orderInfoResp, lendOrder);

        Response response = skzxRepayQueryConvert.convertToDto(repayQueryResponse);

        System.out.println(JSON.toJSONString(response));
    }

    @Test
    public void testConvertToDto_SubmitFail_WithNullSuccessAmount() {
        RepayQueryResponse repayQueryResponse = buildRepayQueryResponse(null);
        RepayOrder repayOrder = buildRepayOrder("SUBMIT_FAIL");
        OrderInfoResp orderInfoResp = buildOrderInfoResp();
        LendOrder lendOrder = buildLendOrder();

        setupHttpContext(repayOrder, orderInfoResp, lendOrder);

        Response response = skzxRepayQueryConvert.convertToDto(repayQueryResponse);

        System.out.println(JSON.toJSONString(response));
    }

    @Test
    public void testConvertToDto_RepayFail_WithSuccessAmount() {
        RepayQueryResponse repayQueryResponse = buildRepayQueryResponse(3000);
        RepayOrder repayOrder = buildRepayOrder("REPAY_FAIL");
        OrderInfoResp orderInfoResp = buildOrderInfoResp();
        LendOrder lendOrder = buildLendOrder();

        setupHttpContext(repayOrder, orderInfoResp, lendOrder);

        Response response = skzxRepayQueryConvert.convertToDto(repayQueryResponse);

        System.out.println(JSON.toJSONString(response));
    }

    @Test
    public void testConvertToDto_RepayFail_WithZeroSuccessAmount() {
        RepayQueryResponse repayQueryResponse = buildRepayQueryResponse(0);
        RepayOrder repayOrder = buildRepayOrder("REPAY_FAIL");
        OrderInfoResp orderInfoResp = buildOrderInfoResp();
        LendOrder lendOrder = buildLendOrder();

        setupHttpContext(repayOrder, orderInfoResp, lendOrder);

        Response response = skzxRepayQueryConvert.convertToDto(repayQueryResponse);

        System.out.println(JSON.toJSONString(response));
    }

    @Test
    public void testConvertToDto_Processing() {
        RepayQueryResponse repayQueryResponse = buildRepayQueryResponse(9601);
        RepayOrder repayOrder = buildRepayOrder("PROCESSING");
        OrderInfoResp orderInfoResp = buildOrderInfoResp();
        LendOrder lendOrder = buildLendOrder();

        setupHttpContext(repayOrder, orderInfoResp, lendOrder);

        Response response = skzxRepayQueryConvert.convertToDto(repayQueryResponse);

        System.out.println(JSON.toJSONString(response));
    }

    @Test
    public void testConvertToDto_Created() {
        RepayQueryResponse repayQueryResponse = buildRepayQueryResponse(9601);
        RepayOrder repayOrder = buildRepayOrder("CREATED");
        OrderInfoResp orderInfoResp = buildOrderInfoResp();
        LendOrder lendOrder = buildLendOrder();

        setupHttpContext(repayOrder, orderInfoResp, lendOrder);

        Response response = skzxRepayQueryConvert.convertToDto(repayQueryResponse);

        System.out.println(JSON.toJSONString(response));
    }

    private RepayQueryResponse buildRepayQueryResponse(Integer successAmount) {
        String template = "{\"amount\":9601,\"createTime\":1672901334000,\"fee\":2249,\"innerSerial\":\"0819f8d6-c8ae-4b43-999c-99788c43c97c\",\"interest\":0,\"lateFee\":0,\"periodNos\":\"[1]\",\"prepaymentFee\":0,\"principal\":7352,\"repayApplyResultResp\":{\"bizSerial\":\"0819f8d6-c8ae-4b43-999c-99788c43c97c\",\"createAt\":1672901337000,\"extInfoMap\":{\"assetType\":\"heavyAsset\"},\"failureAmount\":0,\"lockSerial\":\"32918e46-4f15-404a-b5e6-96dbace842de\",\"rebackAmount\":0,\"rebackCardNo\":\"\",\"rebackChannel\":\"\",\"reduceAmount\":0,\"repayAmount\":9601,\"repayApplyNo\":\"32918e46-4f15-404a-b5e6-96dbace842de\",\"repayApplySplit\":false,\"repayDetailList\":[{\"deductDesc\":\"入账成功\",\"deductStatus\":\"RECORD_SUCCESS\",\"earlySettleFee\":0,\"fee\":2249,\"interest\":0,\"lateFee\":0,\"orderNo\":\"AS202301051000010\",\"payChannel\":\"PAYMENT\",\"payType\":\"DEBIT_CARD\",\"principle\":7352,\"repayAmount\":9601,\"repayChannel\":\"BAOFOOPAY\",\"stagePlanNo\":\"AS2023010510000101200\",\"warrantyFee\":0}],\"repayTag\":\"\",\"repayType\":\"BY_STAGE_PLAN\",\"repayWay\":\"MANUAL_REPAY\",\"requestSource\":\"SKZX\",\"stageOrderNoList\":[\"AS202301051000010\"],\"stagePlanItemList\":[{\"amount\":9601,\"stageOrderNo\":\"AS202301051000010\",\"stagePlanNo\":\"AS2023010510000101200\"}],\"stagePlanNoList\":[\"AS2023010510000101200\"],\"standardCodeList\":[],\"status\":\"SUCCESS\",\"successAmount\":9601,\"uid\":\"0896fee4-2295-4136-9035-7124c4e8ad3f\",\"updateAt\":1672901339000},\"repaymentId\":\"LR63297369460884111111\",\"result\":\"S\",\"resultTime\":1672901401000,\"thirdOrderNo\":\"LR6329736946088411136\",\"userId\":\"PUR6329076739687579650\",\"warrantyFee\":0}";
        RepayQueryResponse response = JSON.parseObject(template, RepayQueryResponse.class);
        if (response.getRepayApplyResultResp() != null) {
            response.getRepayApplyResultResp().setSuccessAmount(successAmount);
        }
        return response;
    }

    private RepayOrder buildRepayOrder(String status) {
        String template = "{\"channel\":\"SKZX\",\"createdAt\":1672901334000,\"cuid\":\"PUR6329076739687579650\",\"extInfo\":\"{\\\"bankCardInfo\\\":{\\\"bankCardNo\\\":\\\"6236691671002049878\\\",\\\"bankCode\\\":\\\"0004\\\",\\\"idCardNo\\\":\\\"450300198410113654\\\",\\\"userMobile\\\":\\\"17866661903\\\",\\\"userName\\\":\\\"金融\\\"},\\\"loanApplyNo\\\":\\\"LR6329736946088411136\\\",\\\"partnerLoanNo\\\":\\\"LR6329736946088411136\\\",\\\"repayAmt\\\":\\\"10.00\\\",\\\"repayApplyNo\\\":\\\"LR63297369460884111111\\\",\\\"repayTime\\\":\\\"20230105110000\\\",\\\"repayType\\\":\\\"1\\\",\\\"userId\\\":\\\"PUR6329076739687579650\\\",\\\"withholdFlag\\\":\\\"Y\\\"}\",\"id\":1259,\"innerSerial\":\"0819f8d6-c8ae-4b43-999c-99788c43c97c\",\"orderNo\":\"AS202301051000010\",\"repayFrom\":\"MANUAL_REPAY\",\"repayType\":\"SINGLE\",\"resultInfo\":\"{\\\"bizSerial\\\":\\\"0819f8d6-c8ae-4b43-999c-99788c43c97c\\\",\\\"createAt\\\":1672901337000,\\\"extInfoMap\\\":{\\\"assetType\\\":\\\"heavyAsset\\\"},\\\"failureAmount\\\":0,\\\"lockSerial\\\":\\\"32918e46-4f15-404a-b5e6-96dbace842de\\\",\\\"rebackAmount\\\":0,\\\"rebackCardNo\\\":\\\"\\\",\\\"rebackChannel\\\":\\\"\\\",\\\"reduceAmount\\\":0,\\\"repayAmount\\\":9601,\\\"repayApplyNo\\\":\\\"32918e46-4f15-404a-b5e6-96dbace842de\\\",\\\"repayApplySplit\\\":false,\\\"repayDetailList\\\":[{\\\"deductDesc\\\":\\\"入账成功\\\",\\\"deductStatus\\\":\\\"RECORD_SUCCESS\\\",\\\"earlySettleFee\\\":0,\\\"fee\\\":2249,\\\"interest\\\":0,\\\"lateFee\\\":0,\\\"orderNo\\\":\\\"AS202301051000010\\\",\\\"payChannel\\\":\\\"PAYMENT\\\",\\\"payType\\\":\\\"DEBIT_CARD\\\",\\\"principle\\\":7352,\\\"repayAmount\\\":9601,\\\"repayChannel\\\":\\\"BAOFOOPAY\\\",\\\"stagePlanNo\\\":\\\"AS2023010510000101200\\\",\\\"warrantyFee\\\":0}],\\\"repayTag\\\":\\\"\\\",\\\"repayType\\\":\\\"BY_STAGE_PLAN\\\",\\\"repayWay\\\":\\\"MANUAL_REPAY\\\",\\\"requestSource\\\":\\\"SKZX\\\",\\\"stageOrderNoList\\\":[\\\"AS202301051000010\\\"],\\\"stagePlanItemList\\\":[{\\\"amount\\\":9601,\\\"stageOrderNo\\\":\\\"AS202301051000010\\\",\\\"stagePlanNo\\\":\\\"AS2023010510000101200\\\"}],\\\"stagePlanNoList\\\":[\\\"AS2023010510000101200\\\"],\\\"standardCodeList\\\":[],\\\"status\\\":\\\"SUCCESS\\\",\\\"successAmount\\\":9601,\\\"uid\\\":\\\"0896fee4-2295-4136-9035-7124c4e8ad3f\\\",\\\"updateAt\\\":1672901339000}\",\"serial\":\"LR63297369460884111111\",\"stages\":\"[1]\",\"status\":\"REPAY_SUCCESS\",\"uid\":\"0896fee4-2295-4136-9035-7124c4e8ad3f\",\"updatedAt\":1672901401000}";
        RepayOrder repayOrder = JSON.parseObject(template, RepayOrder.class);
        repayOrder.setStatus(status);
        return repayOrder;
    }

    private OrderInfoResp buildOrderInfoResp() {
        return JSON.parseObject("{\"accountNo\":\"0131624796392213\",\"annualFeeRate\":26.99000000,\"assetId\":\"FOCUS_LOAN\",\"bank\":\"FOCUS_LOAN\",\"businessType\":\"API_ASSET\",\"cusOrderNo\":\"316247963931543326\",\"discountedEarlySettleFee\":0,\"earlySettleAmount\":0,\"exceedDay\":0,\"exceedStatus\":\"M0\",\"feeRate\":0.02249167,\"firstInterestDate\":1672848000000,\"interestRate\":0.00065500,\"lendCardId\":\"c5eac112-d471-4359-97ed-11f3a0cb2b02\",\"lendStatus\":\"LENDING\",\"lendTime\":1672891504000,\"orderNo\":\"AS202301051000010\",\"orderType\":\"API_ASSET\",\"originalEarlySettleFee\":0,\"plans\":[{\"amount\":9601,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":2249,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":7352,\"repaidAt\":1672382939000,\"repaymentDate\":1675526400000,\"stageNo\":1,\"stagePlanNo\":\"AS2023010510000101200\",\"warrantyFee\":0},{\"amount\":9601,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":2084,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":7517,\"repaidAt\":1672382847000,\"repaymentDate\":1677945600000,\"stageNo\":2,\"stagePlanNo\":\"AS2023010510000101201\",\"warrantyFee\":0},{\"amount\":9601,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":1915,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":7686,\"repaidAt\":1672384743000,\"repaymentDate\":1680624000000,\"stageNo\":3,\"stagePlanNo\":\"AS2023010510000101202\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1742,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1742,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":7859,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":7859,\"repaymentDate\":1683216000000,\"stageNo\":4,\"stagePlanNo\":\"AS2023010510000101203\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1565,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1565,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8036,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8036,\"repaymentDate\":1685894400000,\"stageNo\":5,\"stagePlanNo\":\"AS2023010510000101204\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1384,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1384,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8217,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8217,\"repaymentDate\":1688486400000,\"stageNo\":6,\"stagePlanNo\":\"AS2023010510000101205\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1200,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1200,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8401,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8401,\"repaymentDate\":1691164800000,\"stageNo\":7,\"stagePlanNo\":\"AS2023010510000101206\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1011,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1011,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8590,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8590,\"repaymentDate\":1693843200000,\"stageNo\":8,\"stagePlanNo\":\"AS2023010510000101207\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":817,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":817,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8784,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8784,\"repaymentDate\":1696435200000,\"stageNo\":9,\"stagePlanNo\":\"AS2023010510000101208\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":620,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":620,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8981,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8981,\"repaymentDate\":1699113600000,\"stageNo\":10,\"stagePlanNo\":\"AS2023010510000101209\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":418,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":418,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":9183,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":9183,\"repaymentDate\":1701705600000,\"stageNo\":11,\"stagePlanNo\":\"AS2023010510000101210\",\"warrantyFee\":0},{\"amount\":9605,\"exceedStatus\":\"M0\",\"fee\":211,\"interest\":0,\"lateFee\":0,\"leftAmount\":9605,\"leftFee\":211,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":9394,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":9394,\"repaymentDate\":1704384000000,\"stageNo\":12,\"stagePlanNo\":\"AS2023010510000101211\",\"warrantyFee\":0}],\"principal\":100000,\"totalStage\":12,\"uid\":\"0896fee4-2295-4136-9035-7124c4e8ad3f\"}", OrderInfoResp.class);
    }

    private LendOrder buildLendOrder() {
        return JSON.parseObject("{\"amount\":100000,\"auditStatus\":\"audited\",\"bankCardNo\":\"6236691671002049878\",\"bankName\":\"CCB\",\"channel\":\"SKZX\",\"createdAt\":1672891216000,\"cuid\":\"PUR6329076739687579650\",\"id\":2139,\"lendDate\":1672848000000,\"lentTime\":1672891506000,\"loanStatus\":\"LEND_SUCCESS\",\"message\":\"已放款\",\"orderNo\":\"AS202301051000010\",\"purpose\":\"支付其他消费款\",\"serial\":\"LR6329736946088411136\",\"stage\":12,\"uid\":\"0896fee4-2295-4136-9035-7124c4e8ad3f\",\"updatedAt\":1672891506000}", LendOrder.class);
    }

    private void setupHttpContext(RepayOrder repayOrder, OrderInfoResp orderInfoResp, LendOrder lendOrder) {
        HttpReqContextLocal.get().refreshArgument("serviceDataRepayOrder", repayOrder);
        HttpReqContextLocal.get().refreshArgument("serviceDataOrderPlan", orderInfoResp);
        HttpReqContextLocal.get().refreshArgument("serviceDataLendOrder", lendOrder);
    }
}