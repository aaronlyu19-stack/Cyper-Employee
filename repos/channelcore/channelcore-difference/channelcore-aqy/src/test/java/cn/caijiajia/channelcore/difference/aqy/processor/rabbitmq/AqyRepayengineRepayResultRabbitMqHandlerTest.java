package cn.caijiajia.channelcore.difference.aqy.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.aqy.service.repay.AqyRepayPlanService;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.integration.http.feign.repayengine.RepayengineDelegator;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;

/**
 * @author wuxiaoxing
 * @date 2023/2/15 14:21
 */

public class AqyRepayengineRepayResultRabbitMqHandlerTest {

    @InjectMocks
    private AqyRepayengineRepayResultRabbitMqHandler aqyRepayengineRepayResultRabbitMqHandler;

    @Mock
    private ILendBasicService lendBasicService;

    @Mock
    private IRepayPlanService repayPlanService;

    @Mock
    private RepayengineDelegator repayengineDelegator;

    @Mock
    private AqyRepayPlanService aqyRepayPlanService;

    @Mock
    private IRepayBasicService repayBasicService;

    @Mock
    private CommonService commonService;


    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void handle() {

        Mockito.when(repayPlanService.getRepayPlan(Mockito.any()))
                .thenAnswer((Answer<OrderInfoResp>) invocationOnMock -> JSON.parseObject("{\"accountNo\":\"0131624796392213\",\"annualFeeRate\":26.99000000,\"assetId\":\"FOCUS_LOAN\",\"bank\":\"FOCUS_LOAN\",\"businessType\":\"API_ASSET\",\"cusOrderNo\":\"316247963931543326\",\"discountedEarlySettleFee\":0,\"earlySettleAmount\":0,\"exceedDay\":0,\"exceedStatus\":\"M0\",\"feeRate\":0.02249167,\"firstInterestDate\":1672848000000,\"interestRate\":0.00065500,\"lendCardId\":\"c5eac112-d471-4359-97ed-11f3a0cb2b02\",\"lendStatus\":\"LENDING\",\"lendTime\":1672891504000,\"orderNo\":\"AS202301051000010\",\"orderType\":\"API_ASSET\",\"originalEarlySettleFee\":0,\"plans\":[{\"amount\":9601,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":2249,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":7352,\"repaidAt\":1672382939000,\"repaymentDate\":1675526400000,\"stageNo\":1,\"stagePlanNo\":\"AS2023010510000101200\",\"warrantyFee\":0},{\"amount\":9601,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":2084,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":7517,\"repaidAt\":1672382847000,\"repaymentDate\":1677945600000,\"stageNo\":2,\"stagePlanNo\":\"AS2023010510000101201\",\"warrantyFee\":0},{\"amount\":9601,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":1915,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":7686,\"repaidAt\":1672384743000,\"repaymentDate\":1680624000000,\"stageNo\":3,\"stagePlanNo\":\"AS2023010510000101202\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1742,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1742,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":7859,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":7859,\"repaymentDate\":1683216000000,\"stageNo\":4,\"stagePlanNo\":\"AS2023010510000101203\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1565,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1565,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8036,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8036,\"repaymentDate\":1685894400000,\"stageNo\":5,\"stagePlanNo\":\"AS2023010510000101204\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1384,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1384,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8217,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8217,\"repaymentDate\":1688486400000,\"stageNo\":6,\"stagePlanNo\":\"AS2023010510000101205\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1200,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1200,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8401,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8401,\"repaymentDate\":1691164800000,\"stageNo\":7,\"stagePlanNo\":\"AS2023010510000101206\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1011,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1011,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8590,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8590,\"repaymentDate\":1693843200000,\"stageNo\":8,\"stagePlanNo\":\"AS2023010510000101207\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":817,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":817,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8784,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8784,\"repaymentDate\":1696435200000,\"stageNo\":9,\"stagePlanNo\":\"AS2023010510000101208\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":620,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":620,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8981,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8981,\"repaymentDate\":1699113600000,\"stageNo\":10,\"stagePlanNo\":\"AS2023010510000101209\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":418,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":418,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":9183,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":9183,\"repaymentDate\":1701705600000,\"stageNo\":11,\"stagePlanNo\":\"AS2023010510000101210\",\"warrantyFee\":0},{\"amount\":9605,\"exceedStatus\":\"M0\",\"fee\":211,\"interest\":0,\"lateFee\":0,\"leftAmount\":9605,\"leftFee\":211,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":9394,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":9394,\"repaymentDate\":1704384000000,\"stageNo\":12,\"stagePlanNo\":\"AS2023010510000101211\",\"warrantyFee\":0}],\"principal\":100000,\"totalStage\":12,\"uid\":\"0896fee4-2295-4136-9035-7124c4e8ad3f\"}", OrderInfoResp.class));

        Mockito.when(repayBasicService.queryBySerialAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(JSON.parseObject("{\"channel\":\"SKZX\",\"createdAt\":1673405008000,\"cuid\":\"PUR6329076492450136065\",\"extInfo\":\"{\\\"bankCardInfo\\\":{\\\"bankCardNo\\\":\\\"6200601671002048693\\\",\\\"bankCode\\\":\\\"0004\\\",\\\"idCardNo\\\":\\\"632200198701039474\\\",\\\"userMobile\\\":\\\"17866661902\\\",\\\"userName\\\":\\\"金融\\\"},\\\"loanApplyNo\\\":\\\"LR6329842854818742272\\\",\\\"partnerLoanNo\\\":\\\"LR6329842854818742272\\\",\\\"repayAmt\\\":\\\"0.00\\\",\\\"repayApplyNo\\\":\\\"RA6331925723124862976\\\",\\\"repayTime\\\":\\\"20230111104328\\\",\\\"repayType\\\":\\\"1\\\",\\\"userId\\\":\\\"PUR6329076492450136065\\\",\\\"withholdFlag\\\":\\\"Y\\\"}\",\"id\":1271,\"innerSerial\":\"e4f6740b-9aee-43ea-8e14-e32cd301e498\",\"message\":\"啊啊啊1\",\"orderNo\":\"AS202301051000029\",\"repayFrom\":\"MANUAL_REPAY\",\"repayType\":\"SINGLE\",\"resultInfo\":\"{\\\"bizSerial\\\":\\\"e4f6740b-9aee-43ea-8e14-e32cd301e498\\\",\\\"createAt\\\":1673405009000,\\\"extInfoMap\\\":{\\\"assetType\\\":\\\"heavyAsset\\\"},\\\"failureAmount\\\":46363,\\\"lockSerial\\\":\\\"b475f94a-02d4-483d-89e9-8eafba8dd9a7\\\",\\\"message\\\":\\\"啊啊啊1\\\",\\\"rebackAmount\\\":0,\\\"rebackCardNo\\\":\\\"\\\",\\\"rebackChannel\\\":\\\"\\\",\\\"reduceAmount\\\":0,\\\"repayAmount\\\":96363,\\\"repayApplyNo\\\":\\\"b475f94a-02d4-483d-89e9-8eafba8dd9a7\\\",\\\"repayApplySplit\\\":true,\\\"repayDetailList\\\":[{\\\"deductDesc\\\":\\\"入账成功\\\",\\\"deductStatus\\\":\\\"RECORD_SUCCESS\\\",\\\"earlySettleFee\\\":0,\\\"fee\\\":0,\\\"interest\\\":0,\\\"lateFee\\\":0,\\\"orderNo\\\":\\\"AS202301051000029\\\",\\\"payChannel\\\":\\\"PAYMENT\\\",\\\"payType\\\":\\\"DEBIT_CARD\\\",\\\"principle\\\":50000,\\\"repayAmount\\\":50000,\\\"repayChannel\\\":\\\"ALLINPAY\\\",\\\"stagePlanNo\\\":\\\"AS2023010510000291202\\\",\\\"warrantyFee\\\":0}],\\\"repayTag\\\":\\\"\\\",\\\"repayType\\\":\\\"BY_STAGE_PLAN\\\",\\\"repayWay\\\":\\\"MANUAL_REPAY\\\",\\\"requestSource\\\":\\\"SKZX\\\",\\\"stageOrderNoList\\\":[\\\"AS202301051000029\\\"],\\\"stagePlanItemList\\\":[{\\\"amount\\\":96363,\\\"stageOrderNo\\\":\\\"AS202301051000029\\\",\\\"stagePlanNo\\\":\\\"AS2023010510000291202\\\"}],\\\"stagePlanNoList\\\":[\\\"AS2023010510000291202\\\"],\\\"standardCodeList\\\":[\\\"P100034\\\"],\\\"status\\\":\\\"PART_SUCCESS\\\",\\\"successAmount\\\":50000,\\\"uid\\\":\\\"b254d635-108f-4b70-8709-a8650c879172\\\",\\\"updateAt\\\":1673405403000}\",\"serial\":\"RA6331925723124862976\",\"stages\":\"[3]\",\"status\":\"REPAY_FAIL\",\"uid\":\"b254d635-108f-4b70-8709-a8650c879172\",\"updatedAt\":1673408576000}",
                        RepayOrder.class));

        Mockito.when(repayengineDelegator.queryApplyResult(Mockito.any()))
                .thenReturn(JSON.parseObject("{\"bizSerial\":\"33cad3f5-84e2-4fad-b667-9131c8e5fb28\",\"createAt\":1676539340000,\"extInfoMap\":{\"assetType\":\"heavyAsset\"},\"failureAmount\":0,\"lockSerial\":\"b6246953-acd8-4fe5-a949-2d3701d2762f\",\"rebackAmount\":0,\"rebackCardNo\":\"\",\"rebackChannel\":\"\",\"reduceAmount\":0,\"repayAmount\":34501,\"repayApplyNo\":\"b6246953-acd8-4fe5-a949-2d3701d2762f\",\"repayApplySplit\":true,\"repayDetailList\":[{\"deductDesc\":\"入账成功\",\"deductStatus\":\"RECORD_SUCCESS\",\"earlySettleFee\":0,\"fee\":1772,\"interest\":0,\"lateFee\":0,\"orderNo\":\"AS202302161000016\",\"payChannel\":\"PAYMENT\",\"payType\":\"DEBIT_CARD\",\"principle\":32729,\"repayAmount\":34501,\"repayChannel\":\"BAOFOOPAY\",\"stagePlanNo\":\"AS2023021610000160300\",\"warrantyFee\":0}],\"repayTag\":\"\",\"repayType\":\"BY_STAGE_PLAN\",\"repayWay\":\"MANUAL_REPAY\",\"requestSource\":\"AQY\",\"stageOrderNoList\":[\"AS202302161000016\"],\"stagePlanItemList\":[{\"amount\":34501,\"stageOrderNo\":\"AS202302161000016\",\"stagePlanNo\":\"AS2023021610000160300\"}],\"stagePlanNoList\":[\"AS2023021610000160300\"],\"standardCodeList\":[],\"status\":\"SUCCESS\",\"successAmount\":34501,\"uid\":\"a09f9d99-9e3e-4aaf-bbad-2397fe6da76a\",\"updateAt\":1676539342000}",
                        RepayApplyResultResp.class));

        RepayApplyResultMsg request = JSONObject.parseObject("{\"uid\":\"a09f9d99-9e3e-4aaf-bbad-2397fe6da76a\",\"bizSerial\":\"33cad3f5-84e2-4fad-b667-9131c8e5fb28\",\"repayApplyNo\":\"b6246953-acd8-4fe5-a949-2d3701d2762f\",\"repayType\":\"BY_STAGE_PLAN\",\"repayCategory\":null,\"repayWay\":\"MANUAL_REPAY\",\"repayTag\":\"\",\"requestSource\":\"AQY\",\"lockSerial\":\"b6246953-acd8-4fe5-a949-2d3701d2762f\",\"successAmount\":34501,\"failureAmount\":0,\"status\":\"SUCCESS\",\"repayApplySplit\":true,\"finishedTime\":1676539342000,\"stageOrderNoList\":[\"AS202302161000016\"],\"stagePlanNoList\":[\"AS2023021610000160300\"],\"standardCodeList\":[],\"payResultItemList\":[{\"payType\":\"DEBIT_CARD\",\"successAmount\":34501,\"failureAmount\":0,\"message\":\"\",\"repayChannel\":\"\",\"payInstrumentNo\":\"6214***37\"}],\"repayDetailList\":[{\"orderNo\":\"AS202302161000016\",\"stagePlanNo\":\"AS2023021610000160300\",\"billNo\":null,\"repayChannel\":\"BAOFOOPAY\",\"customerNo\":\"013162480536\",\"customerName\":null,\"uid\":\"a09f9d99-9e3e-4aaf-bbad-2397fe6da76a\",\"deductBillNo\":\"21fb2a8c-bd0e-4cbf-a65b-f194af19e387\",\"payChannel\":\"PAYMENT\",\"payType\":\"DEBIT_CARD\",\"deductStatus\":\"RECORD_SUCCESS\",\"deductDesc\":\"入账成功\",\"repayAmount\":34501,\"principle\":32729,\"fee\":1772,\"lateFee\":0,\"interest\":0,\"warrantyFee\":0,\"earlySettleFee\":0,\"compoundInterest\":0,\"deductCreatedAt\":1676539342000,\"deductStartedAt\":1676539342286,\"deductEndedAt\":1676539342288,\"recordStartedAt\":1676539342806,\"recordEndedAt\":1676539343355}],\"repayEnhanceDetailList\":[{\"uid\":\"a09f9d99-9e3e-4aaf-bbad-2397fe6da76a\",\"orderNo\":\"AS202302161000016\",\"stagePlanNo\":\"AS2023021610000160300\",\"stage\":1,\"bank\":\"HTBANK\",\"assetId\":\"HTBANK\",\"accountNo\":\"0131624805362214\",\"orderStatus\":\"LENDING\",\"planStatus\":\"PAY_OFF\",\"planExceedStatus\":\"M0\",\"annualFeeRate\":21.99000000,\"productCd\":\"API_ASSET_SELF\",\"supportAnyRepayInd\":\"N\",\"businessType\":\"API_ASSET\",\"amount\":34501,\"principal\":32729,\"fee\":1772,\"warrantyFee\":0,\"interest\":0,\"lateFee\":0,\"compoundInterest\":null,\"earlySettleFee\":0,\"deductType\":\"MANUAL_REPAY\",\"repaymentAmount\":34501,\"repaymentPrincipal\":32729,\"repaymentFee\":1772,\"repaymentWarrantyFee\":0,\"repaymentInterest\":0,\"repaymentLateFee\":0,\"repaymentCompoundInterest\":0,\"repaymentEarlySettleFee\":0,\"leftAmount\":0,\"leftPrincipal\":0,\"leftFee\":0,\"leftWarrantyFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftCompoundInterest\":null,\"leftEarlySettleFee\":0}],\"message\":\"\",\"reduceAmount\":0,\"rebackAmount\":0,\"rebackChannel\":\"\",\"rebackCardNo\":null,\"repayChannel\":\"\",\"sceneCode\":null,\"extInfoMap\":{\"assetType\":\"heavyAsset\"}}",
                RepayApplyResultMsg.class);
        final ChannelConfig channelConfig = new ChannelConfig();
        channelConfig.setChannel("AQY");
        final LendOrder lendOrder = new LendOrder();
        lendOrder.setLoanStatus(LendOrderStatusEnum.LEND_SUCCESS.name());
        Mockito.when(lendBasicService.queryByOrderNoAndChannel(Mockito.anyString(), Mockito.anyString())).thenReturn(lendOrder);
        aqyRepayengineRepayResultRabbitMqHandler.verifyParameter(request);
        aqyRepayengineRepayResultRabbitMqHandler.handle(request);
        aqyRepayengineRepayResultRabbitMqHandler.convertToDo(request);
        aqyRepayengineRepayResultRabbitMqHandler.convertToDto(request);
    }
}