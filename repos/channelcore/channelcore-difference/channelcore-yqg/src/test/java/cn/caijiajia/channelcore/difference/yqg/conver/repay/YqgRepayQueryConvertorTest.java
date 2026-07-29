package cn.caijiajia.channelcore.difference.yqg.conver.repay;

import cn.caijiajia.channelcore.config.constants.ParamTypeEnum;
import cn.caijiajia.channelcore.config.conver.CommonConvertor;
import cn.caijiajia.channelcore.config.conver.ConfigConvert;
import cn.caijiajia.channelcore.config.conver.repay.RepayQueryConvertor;
import cn.caijiajia.channelcore.config.service.InterfaceService;
import cn.caijiajia.channelcore.config.service.ParamsMapService;
import cn.caijiajia.channelcore.config.service.ServiceFetchCommon;
import cn.caijiajia.channelcore.config.service.ValidateHandleService;
import cn.caijiajia.channelcore.config.service.convert.ParamHandleService;
import cn.caijiajia.channelcore.config.service.convert.ParamMapServiceImpl;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.config.service.handle.*;
import cn.caijiajia.channelcore.config.service.validate.*;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.ParamsMapConfigWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.InterfaceConfig;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.ParamsMapConfig;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgMethods;
import cn.caijiajia.channelcore.difference.yqg.service.repay.YqgRepayQueryConvertServiceImpl;
import cn.caijiajia.channelcore.difference.yqg.service.repay.YqgRepayResultService;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.dict.ApiLendPurposeDictService;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;

import static cn.caijiajia.channelcore.config.constants.Constants.BIZ_REQUEST_METHOD;
import static cn.caijiajia.channelcore.config.constants.Constants.BIZ_REQUEST_SERVICE_ID;
import static cn.caijiajia.channelcore.enums.ParamConfigChannel.YQG;

/**
 * @author wuxiaoxing
 * @date 2023/5/31 14:00
 */
public class YqgRepayQueryConvertorTest {

    @InjectMocks
    private ConfigConvert configConvert;
    @Spy
    private ParamHandleService paramHandleService;
    @Mock
    private InterfaceService interfaceService;
    @Spy
    private ParamsMapService paramsMapService;
    @Spy
    private ParamMapServiceImpl paramMapService;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private ParamsMapConfigWrapMapper paramsMapConfigWrapMapper;
    @Spy
    private ServiceFetchCommon serviceFetchCommon;
    @Spy
    private RangeValidateService rangeValidateService;
    @Spy
    private EnumValidateService enumValidateService;
    @Spy
    private NotEmptyValidateService notEmptyValidateService;
    @Spy
    private NotNullValidateService notNullValidateService;
    @Spy
    private AmountFieldHandleService amountFieldHandleService;
    @Spy
    private RepayFieldHandleService repayFieldHandleService;
    @Spy
    private BankFieldHandleService bankFieldHandleService;
    @Spy
    private LendFieldHandleService lendFieldHandleService;
    @Spy
    private RepayQueryConvertor repayQueryConvertor;
    @Spy
    private YqgRepayQueryConvertServiceImpl yqgRepayQueryConvertService;
    @Spy
    private ValidateHandleService validateHandleService;
    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private ApiLendPurposeDictService apiLendPurposeDictService;
    @Spy
    private YqgRepayResultService yqgRepayResultService;
    @Mock
    private IRepayBasicService repayBasicService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        ReflectionTestUtils.setField(yqgRepayQueryConvertService, "yqgRepayResultService", yqgRepayResultService);

        ReflectionTestUtils.setField(lendFieldHandleService, "lendBasicService", lendBasicService);
        ReflectionTestUtils.setField(lendFieldHandleService, "apiLendPurposeDictService", apiLendPurposeDictService);
        ReflectionTestUtils.setField(repayFieldHandleService, "configsUtil", configsUtil);
        ReflectionTestUtils.setField(repayFieldHandleService, "repayBasicService", repayBasicService);

        ReflectionTestUtils.setField(validateHandleService, "serviceFetchCommon", serviceFetchCommon);

        Map<String, IConvertService> convertServiceMap = Maps.newHashMap();
        convertServiceMap.put(Joiner.on("_").join(YQG.getChannel(), yqgRepayQueryConvertService.scene()),yqgRepayQueryConvertService);
        ReflectionTestUtils.setField(repayQueryConvertor, "convertServiceMap", convertServiceMap);

        ReflectionTestUtils.setField(repayQueryConvertor, "paramHandleService", paramHandleService);
        ReflectionTestUtils.setField(repayQueryConvertor, "iConvertService", yqgRepayQueryConvertService);

        Map<String, CommonConvertor> commonConvertorMap = Maps.newHashMap();
        commonConvertorMap.put(YqgMethods.REPAY_RESULT.getRouteKey(), repayQueryConvertor);
        ReflectionTestUtils.setField(configConvert, "commonConvertorMap", commonConvertorMap);

        List<IFieldHandleService> fieldHandleServiceList = Lists.newArrayList(amountFieldHandleService, repayFieldHandleService,
                bankFieldHandleService, lendFieldHandleService);
        ReflectionTestUtils.setField(serviceFetchCommon, "fieldHandleServiceList", fieldHandleServiceList);

        List<IValidateService> validateServiceList = Lists.newArrayList(rangeValidateService, notEmptyValidateService,
                enumValidateService, notNullValidateService);
        ReflectionTestUtils.setField(serviceFetchCommon, "validateServiceList", validateServiceList);

        ReflectionTestUtils.setField(paramMapService, "validateHandleService", validateHandleService);
        ReflectionTestUtils.setField(paramMapService, "serviceFetchCommon", serviceFetchCommon);

        ReflectionTestUtils.setField(paramHandleService, "paramsMapService", paramsMapService);
        ReflectionTestUtils.setField(paramHandleService, "interfaceService", interfaceService);
        ReflectionTestUtils.setField(paramHandleService, "paramMapService", paramMapService);

        ReflectionTestUtils.setField(paramsMapService, "serviceFetchCommon", serviceFetchCommon);
        ReflectionTestUtils.setField(paramsMapService, "configsUtil", configsUtil);
        ReflectionTestUtils.setField(paramsMapService, "paramsMapConfigWrapMapper", paramsMapConfigWrapMapper);

        Mockito.when(repayBasicService.queryBySerialAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e->{
                    String param = "{\"channel\":\"YQG\",\"createdAt\":1685436184000,\"cuid\":\"16402474\",\"extInfo\":\"{\\\"cardNo\\\":\\\"6212252303562781907\\\",\\\"certificateNo\\\":\\\"420101198707167960\\\",\\\"mobile\\\":\\\"13333333333\\\",\\\"periodNos\\\":\\\"1\\\",\\\"repayFrom\\\":\\\"MANUAL_REPAY\\\",\\\"repaymentId\\\":\\\"Hghsagshga1\\\",\\\"thirdOrderNo\\\":\\\"164587660038\\\",\\\"userId\\\":\\\"16402474\\\",\\\"userName\\\":\\\"毕益辰\\\"}\",\"id\":1551,\"innerSerial\":\"6812e6e7-fd5c-4d07-be5f-30c782d27af4\",\"orderNo\":\"AS202305301000014\",\"repayFrom\":\"MANUAL_REPAY\",\"repayType\":\"SINGLE\",\"resultInfo\":\"{\\\"bizSerial\\\":\\\"6812e6e7-fd5c-4d07-be5f-30c782d27af4\\\",\\\"createAt\\\":1685437614000,\\\"extInfoMap\\\":{\\\"assetType\\\":\\\"heavyAsset\\\"},\\\"failureAmount\\\":0,\\\"lockSerial\\\":\\\"6812e6e7-fd5c-4d07-be5f-30c782d27af4\\\",\\\"rebackAmount\\\":0,\\\"rebackCardNo\\\":\\\"\\\",\\\"rebackChannel\\\":\\\"\\\",\\\"reduceAmount\\\":0,\\\"repayAmount\\\":35352,\\\"repayApplyNo\\\":\\\"6812e6e7-fd5c-4d07-be5f-30c782d27af4\\\",\\\"repayApplySplit\\\":true,\\\"repayDetailList\\\":[{\\\"deductDesc\\\":\\\"入账成功\\\",\\\"deductStatus\\\":\\\"RECORD_SUCCESS\\\",\\\"earlySettleFee\\\":0,\\\"fee\\\":550,\\\"interest\\\":0,\\\"lateFee\\\":0,\\\"orderNo\\\":\\\"AS202305301000014\\\",\\\"payChannel\\\":\\\"PAYMENT\\\",\\\"payType\\\":\\\"DEBIT_CARD\\\",\\\"principle\\\":33151,\\\"repayAmount\\\":35352,\\\"repayChannel\\\":\\\"BAOFOOPAY\\\",\\\"stagePlanNo\\\":\\\"AS2023053010000140300\\\",\\\"warrantyFee\\\":1651}],\\\"repayTag\\\":\\\"\\\",\\\"repayType\\\":\\\"BY_STAGE_PLAN\\\",\\\"repayWay\\\":\\\"MANUAL_REPAY\\\",\\\"requestSource\\\":\\\"YQG\\\",\\\"stageOrderNoList\\\":[\\\"AS202305301000014\\\"],\\\"stagePlanItemList\\\":[{\\\"amount\\\":35352,\\\"stageOrderNo\\\":\\\"AS202305301000014\\\",\\\"stagePlanNo\\\":\\\"AS2023053010000140300\\\"}],\\\"stagePlanNoList\\\":[\\\"AS2023053010000140300\\\"],\\\"standardCodeList\\\":[],\\\"status\\\":\\\"SUCCESS\\\",\\\"successAmount\\\":35352,\\\"uid\\\":\\\"fb7993ad-caa3-4caa-bf5e-1124ef0ff53f\\\",\\\"updateAt\\\":1685437616000}\",\"serial\":\"Hghsagshga1\",\"stages\":\"[1]\",\"status\":\"REPAY_SUCCESS\",\"uid\":\"fb7993ad-caa3-4caa-bf5e-1124ef0ff53f\",\"updatedAt\":1685437629000}";
                    return JSON.parseObject(param, RepayOrder.class);
                });

        Mockito.when(lendBasicService.queryBySerialAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e->{
                    String param = "{\"amount\":100000,\"bankCardNo\":\"6212252303562781907\",\"channel\":\"YQG\",\"createdAt\":1685414782000,\"cuid\":\"16402474\",\"id\":2684,\"lendDate\":1685376000000,\"lentTime\":1685416695000,\"loanStatus\":\"LEND_SUCCESS\",\"message\":\"已放款\",\"orderNo\":\"AS202305301000014\",\"purpose\":\"1\",\"serial\":\"164587660038\",\"stage\":3,\"uid\":\"fb7993ad-caa3-4caa-bf5e-1124ef0ff53f\",\"updatedAt\":1685416695000}";
                    return JSON.parseObject(param, LendOrder.class);
                });

        Mockito.when(interfaceService.loadInterfaceConfig(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"channel\":\"YQG\",\"createAt\":1685417729000,\"createBy\":\"SYSTEM\",\"id\":44,\"interfaceCode\":\"repayQuery\",\"interfaceName\":\"还款结果\",\"interfaceType\":\"HTTP_IN\",\"methodField\":\"$.method\",\"methodValue\":\"/yqg/api/v2/repay/result\",\"serviceType\":\"repayQuery\",\"updateAt\":1685417729000,\"updateBy\":\"SYSTEM\",\"useConfig\":true}";
                    return JSON.parseObject(str, InterfaceConfig.class);
                });

        Mockito.when(paramsMapConfigWrapMapper.queryByChannelAndInterfaceCodeAndParamType(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String paramType = e.getArgumentAt(2, String.class);
                    String str = "[{\"channel\":\"YQG\",\"createAt\":1685417729000,\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"data\",\"fieldName\":\"请求体\",\"id\":1316,\"interfaceCode\":\"repayQuery\",\"level\":0,\"outerFieldPath\":\"$.data\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateAt\":1685417729000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685417729000,\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"order_no\",\"fieldName\":\"订单编号\",\"fieldParent\":\"data\",\"id\":1317,\"interfaceCode\":\"repayQuery\",\"level\":1,\"outerFieldPath\":\"$.data.order_no\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateAt\":1685417729000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685417729000,\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"repay_no\",\"fieldName\":\"还款编号\",\"fieldParent\":\"data\",\"id\":1318,\"innerFieldPath\":\"$.repaymentId\",\"innerFieldType\":\"String\",\"interfaceCode\":\"repayQuery\",\"level\":1,\"outerFieldPath\":\"$.data.repay_no\",\"paramType\":\"REQUEST\",\"updateAt\":1685417729000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685417729000,\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"sign\",\"fieldName\":\"签名\",\"id\":1315,\"interfaceCode\":\"repayQuery\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateAt\":1685417729000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685417729000,\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"REPAY\\\",\\\"method\\\":\\\"queryRepayOrderBySerial\\\",\\\"handleParam\\\":{\\\"serial\\\":\\\"$.data.repay_no\\\",\\\"channel\\\":\\\"YQG\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.RepayFieldHandleVo\\\"}\",\"fieldHandleValue\":\"$.cuid\",\"fieldKey\":\"userId\",\"fieldName\":\"用户编号\",\"fieldParent\":\"data\",\"id\":1319,\"innerFieldPath\":\"$.userId\",\"innerFieldType\":\"String\",\"interfaceCode\":\"repayQuery\",\"level\":1,\"paramType\":\"REQUEST\",\"updateAt\":1685417729000,\"updateBy\":\"SYSTEM\"}]";
                    if (ParamTypeEnum.RESPONSE.name().equals(paramType)) {
                        str = "[]";
                    }
                    return JSON.parseArray(str, ParamsMapConfig.class);
                });

        Mockito.when(configsUtil.configVersion(Mockito.anyString()))
                .thenAnswer(e -> "1");

        Mockito.when(configsUtil.fetchChannelConfigV2(Mockito.anyString()))
                .thenAnswer(e -> {
                    String param = "{\"accessConfig\":{\"accessFactor\":\"MD5_MOBILE_CERTIFICATE_NO\",\"accessStrategy\":false,\"accessTimeOut\":1500,\"accessTypeList\":[\"AUDIT_CORE\"],\"accessWhiteList\":{},\"checkAccessReject\":false,\"checkAccessRejectDays\":10},\"cardConfig\":{\"cardFunction\":\"YQG\",\"lendBindCardImmediately\":true,\"repayBindCardImmediately\":false,\"signAndLendSubmit\":true,\"signAndRepaySubmit\":false,\"signedAndSendCode\":true},\"channel\":\"YQG\",\"channelBaseConfig\":{\"appBindCardShow\":false,\"appContractShow\":false,\"appId\":\"3020089\",\"appOrderInfoShow\":false,\"businessType\":\"API_ASSET\",\"channelName\":\"洋钱罐\",\"egressAlias\":\"egress_api_yqg\",\"productId\":\"yqgchannel\",\"publicKey\":\"MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCQ6Ur4me0rj9c0PF0SAeDmze8f4X2a1M2BTZM8DzaFVUPCEnktmM8v27D9oMhlE3XZPx1njnMtlfLM702M1viQNGTZ9aVg2AikrETnD45VhxBtf2FIeUYG84nXqJB62p4Mgypn/1JKOga6Io8WzIK5QYJNXiz36KLWEb1R0INjqwIDAQAB\"},\"contractConfig\":{\"bindCard\":\"b\",\"contractUrl\":\"https://c.sit.lattebank.com/channelcore\",\"creditApply\":\"a\",\"filterBindCardCode\":\"e\",\"filterCreditApplyCode\":\"d\",\"filterLendCode\":\"f\",\"forcePopupContractList\":{},\"lend\":\"c\",\"sceneCodes\":[\"APPLY_STEP\",\"BINDCARD_STEP\",\"LOAN_STEP\"],\"signUrlPrefix\":\"https://c.sit.lattebank.com\"},\"creditConfig\":{\"apiAssetLightWhiteList\":[],\"applyChannel\":\"YQG\",\"availableQuotaChangeNotify\":\"/yqg/api/v2/credit/limit/feedBack\",\"creditAccessFeatures\":[],\"creditCoreTokenId\":\"f4a089cf-617e-42de-837e-a0c814e534fe\",\"creditResultNotify\":\"/yqg/api/v2/credit/result/feedBack\",\"creditStrategy\":false,\"creditTemplate\":\"YQG_APPLY\",\"fileDownloadNotify\":\"/yqg/api/v2/credit/image/fetch\",\"newContract\":true,\"supplier\":\"TC\"},\"lendConfig\":{\"againRoute\":false,\"lendAgainSubmit\":false,\"lendProduct\":\"API_ASSET_SELF\",\"lendResultNotify\":\"/yqg/api/v2/loan/confirm/feedBack\",\"lendSource\":\"API_YQG\",\"stageList\":[3,6,12]},\"repayConfig\":{\"canPrepay\":1,\"repayPlanNotify\":\"/yqg/api/v1/repayment/updatePlan\",\"repayResultNotify\":\"/yqg/api/v2/repay/result/feedBack\"}}";
                    return JSON.parseObject(param, ChannelConfig.class);
                });

    }

    @Test
    public void convertorToRequest() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, YQG.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, YqgMethods.REPAY_RESULT.getMethod());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, YqgMethods.REPAY_RESULT.getRouteKey());
        String requestStr = "{\"data\":{\"order_no\":\"164587660038\",\"repay_no\":\"Hghsagshga1\"},\"method\":\"/yqg/api/v2/repay/result\",\"profile\":\"111\"}";
        Request request = configConvert.convertorToRequest(requestStr, RepayQueryRequest.class);
        System.out.println(JSON.toJSONString(request));
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, YQG.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, YqgMethods.REPAY_RESULT.getMethod());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, YqgMethods.REPAY_RESULT.getRouteKey());
        OrderInfoResp orderInfoResp = JSON.parseObject("{\"accountNo\":\"0131624866702216\",\"annualFeeRate\":35.99000000,\"assetId\":\"HTBANK\",\"bank\":\"HTBANK\",\"businessType\":\"API_ASSET\",\"cusOrderNo\":\"316248667035U40611\",\"discountedEarlySettleFee\":0,\"earlySettleAmount\":0,\"exceedDay\":0,\"exceedStatus\":\"M0\",\"feeRate\":0.02999167,\"firstInterestDate\":1682784000000,\"interestRate\":0.00098600,\"lendCardId\":\"ae91dd58-77d5-4b03-91e2-2306be801f0b\",\"lendStatus\":\"LENDING\",\"lendTime\":1685416695000,\"orderNo\":\"AS202305301000014\",\"orderType\":\"API_ASSET\",\"originalEarlySettleFee\":0,\"plans\":[{\"amount\":35352,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":550,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":33151,\"repaidAt\":1681808816000,\"repaymentDate\":1685289600000,\"stageNo\":1,\"stagePlanNo\":\"AS2023053010000140300\",\"warrantyFee\":1651},{\"amount\":35352,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":368,\"interest\":0,\"lateFee\":0,\"leftAmount\":35352,\"leftFee\":368,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":33333,\"leftWarrantyFee\":1651,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":33333,\"repaymentDate\":1687968000000,\"stageNo\":2,\"stagePlanNo\":\"AS2023053010000140301\",\"warrantyFee\":1651},{\"amount\":35353,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":184,\"interest\":0,\"lateFee\":0,\"leftAmount\":35353,\"leftFee\":184,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":33516,\"leftWarrantyFee\":1653,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":33516,\"repaymentDate\":1690560000000,\"stageNo\":3,\"stagePlanNo\":\"AS2023053010000140302\",\"warrantyFee\":1653}],\"principal\":100000,\"totalStage\":3,\"uid\":\"fb7993ad-caa3-4caa-bf5e-1124ef0ff53f\"}",OrderInfoResp.class);
        HttpReqContextLocal.getArgs().put("serviceDataOrderPlan", orderInfoResp);
        RepayOrder repayOrder = JSON.parseObject("{\"channel\":\"YQG\",\"createdAt\":1685436184000,\"cuid\":\"16402474\",\"extInfo\":\"{\\\"cardNo\\\":\\\"6212252303562781907\\\",\\\"certificateNo\\\":\\\"420101198707167960\\\",\\\"mobile\\\":\\\"13333333333\\\",\\\"periodNos\\\":\\\"1\\\",\\\"repayFrom\\\":\\\"MANUAL_REPAY\\\",\\\"repaymentId\\\":\\\"Hghsagshga1\\\",\\\"thirdOrderNo\\\":\\\"164587660038\\\",\\\"userId\\\":\\\"16402474\\\",\\\"userName\\\":\\\"毕益辰\\\"}\",\"id\":1551,\"innerSerial\":\"6812e6e7-fd5c-4d07-be5f-30c782d27af4\",\"orderNo\":\"AS202305301000014\",\"repayFrom\":\"MANUAL_REPAY\",\"repayType\":\"SINGLE\",\"resultInfo\":\"{\\\"bizSerial\\\":\\\"6812e6e7-fd5c-4d07-be5f-30c782d27af4\\\",\\\"createAt\\\":1685437614000,\\\"extInfoMap\\\":{\\\"assetType\\\":\\\"heavyAsset\\\"},\\\"failureAmount\\\":0,\\\"lockSerial\\\":\\\"6812e6e7-fd5c-4d07-be5f-30c782d27af4\\\",\\\"rebackAmount\\\":0,\\\"rebackCardNo\\\":\\\"\\\",\\\"rebackChannel\\\":\\\"\\\",\\\"reduceAmount\\\":0,\\\"repayAmount\\\":35352,\\\"repayApplyNo\\\":\\\"6812e6e7-fd5c-4d07-be5f-30c782d27af4\\\",\\\"repayApplySplit\\\":true,\\\"repayDetailList\\\":[{\\\"deductDesc\\\":\\\"入账成功\\\",\\\"deductStatus\\\":\\\"RECORD_SUCCESS\\\",\\\"earlySettleFee\\\":0,\\\"fee\\\":550,\\\"interest\\\":0,\\\"lateFee\\\":0,\\\"orderNo\\\":\\\"AS202305301000014\\\",\\\"payChannel\\\":\\\"PAYMENT\\\",\\\"payType\\\":\\\"DEBIT_CARD\\\",\\\"principle\\\":33151,\\\"repayAmount\\\":35352,\\\"repayChannel\\\":\\\"BAOFOOPAY\\\",\\\"stagePlanNo\\\":\\\"AS2023053010000140300\\\",\\\"warrantyFee\\\":1651}],\\\"repayTag\\\":\\\"\\\",\\\"repayType\\\":\\\"BY_STAGE_PLAN\\\",\\\"repayWay\\\":\\\"MANUAL_REPAY\\\",\\\"requestSource\\\":\\\"YQG\\\",\\\"stageOrderNoList\\\":[\\\"AS202305301000014\\\"],\\\"stagePlanItemList\\\":[{\\\"amount\\\":35352,\\\"stageOrderNo\\\":\\\"AS202305301000014\\\",\\\"stagePlanNo\\\":\\\"AS2023053010000140300\\\"}],\\\"stagePlanNoList\\\":[\\\"AS2023053010000140300\\\"],\\\"standardCodeList\\\":[],\\\"status\\\":\\\"SUCCESS\\\",\\\"successAmount\\\":35352,\\\"uid\\\":\\\"fb7993ad-caa3-4caa-bf5e-1124ef0ff53f\\\",\\\"updateAt\\\":1685437616000}\",\"serial\":\"Hghsagshga1\",\"stages\":\"[1]\",\"status\":\"REPAY_SUCCESS\",\"uid\":\"fb7993ad-caa3-4caa-bf5e-1124ef0ff53f\",\"updatedAt\":1685437629000}",RepayOrder.class);
        HttpReqContextLocal.getArgs().put("serviceDataRepayOrder", repayOrder);
        String requestStr = "{\"amount\":35352,\"createTime\":1685436184000,\"fee\":550,\"innerSerial\":\"6812e6e7-fd5c-4d07-be5f-30c782d27af4\",\"interest\":0,\"lateFee\":0,\"periodNos\":\"[1]\",\"prepaymentFee\":0,\"principal\":33151,\"repayApplyResultResp\":{\"bizSerial\":\"6812e6e7-fd5c-4d07-be5f-30c782d27af4\",\"createAt\":1685437614000,\"extInfoMap\":{\"assetType\":\"heavyAsset\"},\"failureAmount\":0,\"lockSerial\":\"6812e6e7-fd5c-4d07-be5f-30c782d27af4\",\"rebackAmount\":0,\"rebackCardNo\":\"\",\"rebackChannel\":\"\",\"reduceAmount\":0,\"repayAmount\":35352,\"repayApplyNo\":\"6812e6e7-fd5c-4d07-be5f-30c782d27af4\",\"repayApplySplit\":true,\"repayDetailList\":[{\"deductDesc\":\"入账成功\",\"deductStatus\":\"RECORD_SUCCESS\",\"earlySettleFee\":0,\"fee\":550,\"interest\":0,\"lateFee\":0,\"orderNo\":\"AS202305301000014\",\"payChannel\":\"PAYMENT\",\"payType\":\"DEBIT_CARD\",\"principle\":33151,\"repayAmount\":35352,\"repayChannel\":\"BAOFOOPAY\",\"stagePlanNo\":\"AS2023053010000140300\",\"warrantyFee\":1651}],\"repayTag\":\"\",\"repayType\":\"BY_STAGE_PLAN\",\"repayWay\":\"MANUAL_REPAY\",\"requestSource\":\"YQG\",\"stageOrderNoList\":[\"AS202305301000014\"],\"stagePlanItemList\":[{\"amount\":35352,\"stageOrderNo\":\"AS202305301000014\",\"stagePlanNo\":\"AS2023053010000140300\"}],\"stagePlanNoList\":[\"AS2023053010000140300\"],\"standardCodeList\":[],\"status\":\"SUCCESS\",\"successAmount\":35352,\"uid\":\"fb7993ad-caa3-4caa-bf5e-1124ef0ff53f\",\"updateAt\":1685437616000},\"repaymentId\":\"Hghsagshga1\",\"result\":\"S\",\"resultTime\":1685437629000,\"thirdOrderNo\":\"164587660038\",\"userId\":\"16402474\",\"warrantyFee\":1651}";
        Object o = configConvert.convertToDto(JSON.parseObject(requestStr, RepayQueryResponse.class));
        System.out.println(JSON.toJSONString(o));
    }
}