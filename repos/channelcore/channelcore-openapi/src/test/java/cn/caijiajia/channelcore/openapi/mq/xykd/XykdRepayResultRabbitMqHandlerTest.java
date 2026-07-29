package cn.caijiajia.channelcore.openapi.mq.xykd;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.integration.http.feign.repayengine.RepayengineDelegator;
import cn.caijiajia.channelcore.openapi.service.xykd.XykdNotifyService;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;

/**
 * @author wuxiaoxing
 * @date 2023/6/19 15:33
 */
@Ignore
public class XykdRepayResultRabbitMqHandlerTest {

    @InjectMocks
    private XykdRepayResultRabbitMqHandler handler;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private RepayengineDelegator repayengineDelegator;

    @Mock
    private ILendBasicService lendBasicService;

    @Mock
    private IRepayPlanService repayPlanService;

    @Mock
    private IRepayBasicService repayBasicService;

    @Mock
    private XykdNotifyService notifyService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        Mockito.when(configsUtil.fetchChannelConfigGray(Mockito.anyString()))
                .thenAnswer(e->{
                    String param = "{\"accessConfig\":{\"accessFactor\":\"MD5_MOBILE_CERTIFICATE_NO\",\"accessStrategy\":false,\"accessTimeOut\":1500,\"accessTypeList\":[\"AUDIT_CORE\"],\"accessWhiteList\":{},\"checkAccessReject\":false,\"checkAccessRejectDays\":10},\"cardConfig\":{\"cardFunction\":\"YQG\",\"lendBindCardImmediately\":true,\"repayBindCardImmediately\":false,\"signAndLendSubmit\":true,\"signAndRepaySubmit\":false,\"signedAndSendCode\":true},\"channel\":\"YQG\",\"channelBaseConfig\":{\"appBindCardShow\":false,\"appContractShow\":false,\"appId\":\"3020089\",\"appOrderInfoShow\":false,\"businessType\":\"API_ASSET\",\"channelName\":\"洋钱罐\",\"egressAlias\":\"egress_api_yqg\",\"productId\":\"yqgchannel\",\"publicKey\":\"MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCQ6Ur4me0rj9c0PF0SAeDmze8f4X2a1M2BTZM8DzaFVUPCEnktmM8v27D9oMhlE3XZPx1njnMtlfLM702M1viQNGTZ9aVg2AikrETnD45VhxBtf2FIeUYG84nXqJB62p4Mgypn/1JKOga6Io8WzIK5QYJNXiz36KLWEb1R0INjqwIDAQAB\"},\"contractConfig\":{\"bindCard\":\"b\",\"contractUrl\":\"https://c.sit.lattebank.com/channelcore\",\"creditApply\":\"a\",\"filterBindCardCode\":\"e\",\"filterCreditApplyCode\":\"d\",\"filterLendCode\":\"f\",\"forcePopupContractList\":{},\"lend\":\"c\",\"sceneCodes\":[\"APPLY_STEP\",\"BINDCARD_STEP\",\"LOAN_STEP\"],\"signUrlPrefix\":\"https://c.sit.lattebank.com\"},\"creditConfig\":{\"apiAssetLightWhiteList\":[],\"applyChannel\":\"YQG\",\"availableQuotaChangeNotify\":\"/yqg/api/v2/credit/limit/feedBack\",\"creditAccessFeatures\":[],\"creditCoreTokenId\":\"f4a089cf-617e-42de-837e-a0c814e534fe\",\"creditResultNotify\":\"/yqg/api/v2/credit/result/feedBack\",\"creditStrategy\":false,\"creditTemplate\":\"YQG_APPLY\",\"fileDownloadNotify\":\"/yqg/api/v2/credit/image/fetch\",\"newContract\":true,\"supplier\":\"TC\"},\"lendConfig\":{\"againRoute\":false,\"lendAgainSubmit\":false,\"lendProduct\":\"API_ASSET_SELF\",\"lendResultNotify\":\"/yqg/api/v2/loan/confirm/feedBack\",\"lendSource\":\"API_YQG\",\"stageList\":[3,6,12]},\"repayConfig\":{\"canPrepay\":1,\"repayPlanNotify\":\"/yqg/api/v1/repayment/updatePlan\",\"repayResultNotify\":\"/yqg/api/v2/repay/result/feedBack\"}}";
                    return JSON.parseObject(param, ChannelConfig.class);
                });

        Mockito.when(repayengineDelegator.queryApplyResult(Mockito.any()))
                .thenAnswer(e->{
                    String param = "{\"bizSerial\":\"6812e6e7-fd5c-4d07-be5f-30c782d27af4\",\"createAt\":1685437614000,\"extInfoMap\":{\"assetType\":\"heavyAsset\"},\"failureAmount\":0,\"lockSerial\":\"6812e6e7-fd5c-4d07-be5f-30c782d27af4\",\"rebackAmount\":0,\"rebackCardNo\":\"\",\"rebackChannel\":\"\",\"reduceAmount\":0,\"repayAmount\":35352,\"repayApplyNo\":\"6812e6e7-fd5c-4d07-be5f-30c782d27af4\",\"repayApplySplit\":true,\"repayDetailList\":[{\"deductDesc\":\"入账成功\",\"deductStatus\":\"RECORD_SUCCESS\",\"earlySettleFee\":0,\"fee\":550,\"interest\":0,\"lateFee\":0,\"orderNo\":\"AS202305301000014\",\"payChannel\":\"PAYMENT\",\"payType\":\"DEBIT_CARD\",\"principle\":33151,\"repayAmount\":35352,\"repayChannel\":\"BAOFOOPAY\",\"stagePlanNo\":\"AS2023053010000140300\",\"warrantyFee\":1651}],\"repayTag\":\"\",\"repayType\":\"BY_STAGE_PLAN\",\"repayWay\":\"MANUAL_REPAY\",\"requestSource\":\"YQG\",\"stageOrderNoList\":[\"AS202305301000014\"],\"stagePlanItemList\":[{\"amount\":35352,\"stageOrderNo\":\"AS202305301000014\",\"stagePlanNo\":\"AS2023053010000140300\"}],\"stagePlanNoList\":[\"AS2023053010000140300\"],\"standardCodeList\":[],\"status\":\"SUCCESS\",\"successAmount\":35352,\"uid\":\"fb7993ad-caa3-4caa-bf5e-1124ef0ff53f\",\"updateAt\":1685437616000}";
                    return JSON.parseObject(param, RepayApplyResultResp.class);
                });

        Mockito.when(lendBasicService.queryByOrderNoAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e->{
                    String param = "{\"amount\":100000,\"bankCardNo\":\"6212252303562781907\",\"channel\":\"YQG\",\"createdAt\":1685414782000,\"cuid\":\"16402474\",\"id\":2684,\"lendDate\":1685376000000,\"lentTime\":1685416695000,\"loanStatus\":\"LEND_SUCCESS\",\"message\":\"已放款\",\"orderNo\":\"AS202305301000014\",\"purpose\":\"1\",\"serial\":\"164587660038\",\"stage\":3,\"uid\":\"fb7993ad-caa3-4caa-bf5e-1124ef0ff53f\",\"updatedAt\":1685416695000}";
                    return JSON.parseObject(param, LendOrder.class);
                });

        Mockito.when(repayPlanService.getRepayPlan(Mockito.any()))
                .thenAnswer(e->{
                    String param = "{\"accountNo\":\"0131624866702216\",\"annualFeeRate\":35.99000000,\"assetId\":\"HTBANK\",\"bank\":\"HTBANK\",\"businessType\":\"API_ASSET\",\"cusOrderNo\":\"316248667035U40611\",\"discountedEarlySettleFee\":0,\"earlySettleAmount\":0,\"exceedDay\":0,\"exceedStatus\":\"M0\",\"feeRate\":0.02999167,\"firstInterestDate\":1682784000000,\"interestRate\":0.00098600,\"lendCardId\":\"ae91dd58-77d5-4b03-91e2-2306be801f0b\",\"lendStatus\":\"LENDING\",\"lendTime\":1685416695000,\"orderNo\":\"AS202305301000014\",\"orderType\":\"API_ASSET\",\"originalEarlySettleFee\":0,\"plans\":[{\"amount\":35352,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":550,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":33151,\"repaidAt\":1681808816000,\"repaymentDate\":1685289600000,\"stageNo\":1,\"stagePlanNo\":\"AS2023053010000140300\",\"warrantyFee\":1651},{\"amount\":35352,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":368,\"interest\":0,\"lateFee\":0,\"leftAmount\":35352,\"leftFee\":368,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":33333,\"leftWarrantyFee\":1651,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":33333,\"repaymentDate\":1687968000000,\"stageNo\":2,\"stagePlanNo\":\"AS2023053010000140301\",\"warrantyFee\":1651},{\"amount\":35353,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":184,\"interest\":0,\"lateFee\":0,\"leftAmount\":35353,\"leftFee\":184,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":33516,\"leftWarrantyFee\":1653,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":33516,\"repaymentDate\":1690560000000,\"stageNo\":3,\"stagePlanNo\":\"AS2023053010000140302\",\"warrantyFee\":1653}],\"principal\":100000,\"totalStage\":3,\"uid\":\"fb7993ad-caa3-4caa-bf5e-1124ef0ff53f\"}";
                    return JSON.parseObject(param, OrderInfoResp.class);
                });

        PowerMockito.doNothing().when(lendBasicService).payOffByOrderNo(Mockito.anyString(),Mockito.any());
        PowerMockito.doNothing().when(notifyService).notify(Mockito.anyString(),Mockito.anyString(),Mockito.anyString(),Mockito.anyString(),Mockito.anyString(),Mockito.any());

        Mockito.when(repayBasicService.queryByInnerSerial(Mockito.anyString()))
                .thenAnswer(e->{
                    String param = "{\"channel\":\"YQG\",\"createdAt\":1685436184000,\"cuid\":\"16402474\",\"extInfo\":\"{\\\"cardNo\\\":\\\"6212252303562781907\\\",\\\"certificateNo\\\":\\\"420101198707167960\\\",\\\"mobile\\\":\\\"13333333333\\\",\\\"periodNos\\\":\\\"1\\\",\\\"repayFrom\\\":\\\"MANUAL_REPAY\\\",\\\"repaymentId\\\":\\\"Hghsagshga1\\\",\\\"thirdOrderNo\\\":\\\"164587660038\\\",\\\"userId\\\":\\\"16402474\\\",\\\"userName\\\":\\\"毕益辰\\\"}\",\"id\":1551,\"innerSerial\":\"6812e6e7-fd5c-4d07-be5f-30c782d27af4\",\"orderNo\":\"AS202305301000014\",\"repayFrom\":\"MANUAL_REPAY\",\"repayType\":\"SINGLE\",\"resultInfo\":\"{\\\"bizSerial\\\":\\\"6812e6e7-fd5c-4d07-be5f-30c782d27af4\\\",\\\"createAt\\\":1685437614000,\\\"extInfoMap\\\":{\\\"assetType\\\":\\\"heavyAsset\\\"},\\\"failureAmount\\\":0,\\\"lockSerial\\\":\\\"6812e6e7-fd5c-4d07-be5f-30c782d27af4\\\",\\\"rebackAmount\\\":0,\\\"rebackCardNo\\\":\\\"\\\",\\\"rebackChannel\\\":\\\"\\\",\\\"reduceAmount\\\":0,\\\"repayAmount\\\":35352,\\\"repayApplyNo\\\":\\\"6812e6e7-fd5c-4d07-be5f-30c782d27af4\\\",\\\"repayApplySplit\\\":true,\\\"repayDetailList\\\":[{\\\"deductDesc\\\":\\\"入账成功\\\",\\\"deductStatus\\\":\\\"RECORD_SUCCESS\\\",\\\"earlySettleFee\\\":0,\\\"fee\\\":550,\\\"interest\\\":0,\\\"lateFee\\\":0,\\\"orderNo\\\":\\\"AS202305301000014\\\",\\\"payChannel\\\":\\\"PAYMENT\\\",\\\"payType\\\":\\\"DEBIT_CARD\\\",\\\"principle\\\":33151,\\\"repayAmount\\\":35352,\\\"repayChannel\\\":\\\"BAOFOOPAY\\\",\\\"stagePlanNo\\\":\\\"AS2023053010000140300\\\",\\\"warrantyFee\\\":1651}],\\\"repayTag\\\":\\\"\\\",\\\"repayType\\\":\\\"BY_STAGE_PLAN\\\",\\\"repayWay\\\":\\\"MANUAL_REPAY\\\",\\\"requestSource\\\":\\\"YQG\\\",\\\"stageOrderNoList\\\":[\\\"AS202305301000014\\\"],\\\"stagePlanItemList\\\":[{\\\"amount\\\":35352,\\\"stageOrderNo\\\":\\\"AS202305301000014\\\",\\\"stagePlanNo\\\":\\\"AS2023053010000140300\\\"}],\\\"stagePlanNoList\\\":[\\\"AS2023053010000140300\\\"],\\\"standardCodeList\\\":[],\\\"status\\\":\\\"SUCCESS\\\",\\\"successAmount\\\":35352,\\\"uid\\\":\\\"fb7993ad-caa3-4caa-bf5e-1124ef0ff53f\\\",\\\"updateAt\\\":1685437616000}\",\"serial\":\"Hghsagshga1\",\"stages\":\"[1]\",\"status\":\"REPAY_SUCCESS\",\"uid\":\"fb7993ad-caa3-4caa-bf5e-1124ef0ff53f\",\"updatedAt\":1685437629000}";
                    return JSON.parseObject(param, RepayOrder.class);
                });
    }

    @Test
    public void handle() {
        String param = "{\"payResultItemList\":[{\"payType\":\"DEBIT_CARD\",\"payInstrumentNo\":\"6222***77\",\"repayChannel\":\"ALLINPAY\",\"failureAmount\":7884,\"message\":\"余额不足\",\"successAmount\":10000}],\"reduceAmount\":0,\"bizSerial\":\"2caa430b-557a-4d20-af29-2589a13f949a\",\"stageOrderNoList\":[\"AS202306271000030\"],\"failureAmount\":7884,\"repayTag\":\"\",\"mq_request_id\":\"73b132f0-05e5-452c-8419-74e62778408e\",\"repayType\":\"BY_STAGE_PLAN\",\"uid\":\"38dc00ab-c5a4-4687-8c69-ff9e10cdd5f1\",\"repayWay\":\"MANUAL_REPAY\",\"repayEnhanceDetailList\":[{\"repaymentAmount\":10000,\"deductType\":\"MANUAL_REPAY\",\"warrantyFee\":809,\"fee\":431,\"orderStatus\":\"EXCEED\",\"planStatus\":\"LENDING\",\"leftLateFee\":0,\"repaymentWarrantyFee\":0,\"repaymentInterest\":0,\"principal\":16612,\"uid\":\"38dc00ab-c5a4-4687-8c69-ff9e10cdd5f1\",\"bank\":\"HTBANK\",\"leftPrincipal\":6612,\"interest\":32,\"assetId\":\"HTBANK\",\"accountNo\":\"0131624874782217\",\"leftAmount\":7884,\"leftInterest\":32,\"repaymentPrincipal\":10000,\"repaymentCompoundInterest\":0,\"supportAnyRepayInd\":\"N\",\"amount\":17884,\"orderNo\":\"AS202306271000030\",\"planExceedStatus\":\"M1\",\"annualFeeRate\":23.99000000,\"repaymentLateFee\":0,\"repaymentEarlySettleFee\":0,\"repaymentFee\":0,\"stagePlanNo\":\"AS2023062710000300602\",\"leftFee\":431,\"stage\":3,\"earlySettleFee\":0,\"lateFee\":0,\"businessType\":\"API_ASSET\",\"leftEarlySettleFee\":0,\"leftWarrantyFee\":809,\"productCd\":\"API_ASSET_SELF\"}],\"standardCodeList\":[\"P100261\"],\"rebackAmount\":0,\"rebackChannel\":\"\",\"lockSerial\":\"2caa430b-557a-4d20-af29-2589a13f949a\",\"requestSource\":\"XYKD\",\"message\":\"余额不足|\",\"successAmount\":10000,\"repayApplySplit\":true,\"extInfoMap\":{\"assetType\":\"heavyAsset\"},\"stagePlanNoList\":[\"AS2023062710000300602\"],\"repayChannel\":\"ALLINPAY|\",\"finishedTime\":1687956961000,\"repayApplyNo\":\"2caa430b-557a-4d20-af29-2589a13f949a\",\"repayDetailList\":[{\"principle\":10000,\"warrantyFee\":0,\"fee\":0,\"compoundInterest\":0,\"repayAmount\":10000,\"deductStartedAt\":1687956722013,\"uid\":\"38dc00ab-c5a4-4687-8c69-ff9e10cdd5f1\",\"deductCreatedAt\":1687956721000,\"payType\":\"DEBIT_CARD\",\"deductEndedAt\":1687956841120,\"interest\":0,\"deductBillNo\":\"044faa45-e523-4f5c-8b99-81a40a3c1475\",\"orderNo\":\"AS202306271000030\",\"deductDesc\":\"入账成功\",\"recordEndedAt\":1687956962614,\"stagePlanNo\":\"AS2023062710000300602\",\"repayChannel\":\"ALLINPAY\",\"earlySettleFee\":0,\"lateFee\":0,\"deductStatus\":\"RECORD_SUCCESS\",\"payChannel\":\"PAYMENT\",\"recordStartedAt\":1687956961510,\"customerNo\":\"013162487478\"}],\"status\":\"PART_SUCCESS\"}";
        handler.handle(JSON.parseObject(param, RepayApplyResultMsg.class));
    }



}