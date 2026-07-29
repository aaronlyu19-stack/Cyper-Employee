package cn.caijiajia.channelcore.openapi.convert.xykd;

import cn.caijiajia.channelcore.config.constants.ParamTypeEnum;
import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.conver.CommonConvertor;
import cn.caijiajia.channelcore.config.conver.ConfigConvert;
import cn.caijiajia.channelcore.config.conver.repay.RepayPlanConvertor;
import cn.caijiajia.channelcore.config.service.InterfaceService;
import cn.caijiajia.channelcore.config.service.ParamsMapService;
import cn.caijiajia.channelcore.config.service.ServiceFetchCommon;
import cn.caijiajia.channelcore.config.service.ValidateHandleService;
import cn.caijiajia.channelcore.config.service.convert.ParamHandleService;
import cn.caijiajia.channelcore.config.service.convert.ParamMapServiceImpl;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.*;
import cn.caijiajia.channelcore.config.service.validate.*;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.InterfaceConfigWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.ParamsMapConfigWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.InterfaceConfig;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.ParamsMapConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.RepayConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.filedhandle.xykd.LendFieldHandleServiceImpl;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.dict.ApiLendPurposeDictService;
import com.alibaba.fastjson.JSON;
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
import static cn.caijiajia.channelcore.enums.ParamConfigChannel.XYKD;

/**
 * @author wuxiaoxing
 * @date 2023/6/14 10:18
 */
public class XykdRepayPlanConvertTest {

    @InjectMocks
    private ConfigConvert configConvert;
    @Spy
    private ParamHandleService paramHandleService;
    @Spy
    private InterfaceService interfaceService;
    @Spy
    private ParamsMapService paramsMapService;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private InterfaceConfigWrapMapper interfaceConfigWrapMapper;
    @Mock
    private ParamsMapConfigWrapMapper paramsMapConfigWrapMapper;
    @Spy
    private RepayPlanConvertor repayPlanConvertor;
    @Spy
    private ParamMapServiceImpl paramMapService;
    @Spy
    private ValidateHandleService validateHandleService;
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
    private DateFieldHandleService dateFieldHandleService;
    @Spy
    private RepayFieldHandleService repayFieldHandleService;
    @Spy
    private LendFieldHandleService lendFieldHandleService;
    @Spy
    private LendFieldHandleServiceImpl lendFieldHandleServiceImpl;
    @Spy
    private BankFieldHandleService bankFieldHandleService;
    @Mock
    private ICardBasicService cardBasicService;
    @Mock
    private ApiLendPurposeDictService apiLendPurposeDictService;
    @Spy
    private RepayPlanConvertServiceImpl repayPlanConvertService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        Map<String, CommonConvertor> commonConvertorMap = Maps.newHashMap();
        commonConvertorMap.put(RouteKey.REPAY_PLAN, repayPlanConvertor);
        ReflectionTestUtils.setField(configConvert, "commonConvertorMap", commonConvertorMap);

        ReflectionTestUtils.setField(interfaceService, "interfaceConfigWrapMapper", interfaceConfigWrapMapper);
        ReflectionTestUtils.setField(interfaceService, "configsUtil", configsUtil);

        ReflectionTestUtils.setField(repayPlanConvertor, "paramHandleService", paramHandleService);
        Map<String, IConvertService> convertServiceMap = Maps.newHashMap();
        ReflectionTestUtils.setField(repayPlanConvertor, "convertServiceMap", convertServiceMap);
        ReflectionTestUtils.setField(repayPlanConvertor, "iConvertService", repayPlanConvertService);

        ReflectionTestUtils.setField(repayPlanConvertService, "configsUtil", configsUtil);

        ReflectionTestUtils.setField(paramHandleService, "paramsMapService", paramsMapService);
        ReflectionTestUtils.setField(paramHandleService, "interfaceService", interfaceService);
        ReflectionTestUtils.setField(paramHandleService, "paramMapService", paramMapService);

        ReflectionTestUtils.setField(paramsMapService, "configsUtil", configsUtil);
        ReflectionTestUtils.setField(paramsMapService, "paramsMapConfigWrapMapper", paramsMapConfigWrapMapper);
        ReflectionTestUtils.setField(paramsMapService, "serviceFetchCommon", serviceFetchCommon);

        ReflectionTestUtils.setField(paramMapService, "validateHandleService", validateHandleService);
        ReflectionTestUtils.setField(paramMapService, "serviceFetchCommon", serviceFetchCommon);
        Map<String, IFieldHandleDifferenceService> fieldHandleServiceMap = Maps.newHashMap();
        fieldHandleServiceMap.put(lendFieldHandleServiceImpl.channel() + "_" + lendFieldHandleServiceImpl.getHandleType(), lendFieldHandleServiceImpl);
        ReflectionTestUtils.setField(paramMapService, "fieldHandleServiceMap", fieldHandleServiceMap);

        ReflectionTestUtils.setField(validateHandleService, "serviceFetchCommon", serviceFetchCommon);

        List<IValidateService> validateServiceList = Lists.newArrayList(rangeValidateService, notEmptyValidateService,
                enumValidateService, notNullValidateService);
        ReflectionTestUtils.setField(serviceFetchCommon, "validateServiceList", validateServiceList);

        List<IFieldHandleService> fieldHandleServiceList = Lists.newArrayList(amountFieldHandleService, repayFieldHandleService,
                dateFieldHandleService, bankFieldHandleService,lendFieldHandleService);
        ReflectionTestUtils.setField(serviceFetchCommon, "fieldHandleServiceList", fieldHandleServiceList);

        ReflectionTestUtils.setField(repayFieldHandleService, "configsUtil", configsUtil);

        ReflectionTestUtils.setField(bankFieldHandleService, "cardBasicService", cardBasicService);

        ReflectionTestUtils.setField(lendFieldHandleService, "apiLendPurposeDictService", apiLendPurposeDictService);

        Mockito.when(apiLendPurposeDictService.apiLendPurpose(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e-> "2");

        Mockito.when(cardBasicService.queryByCuidAndChannelAndSerial( Mockito.anyString(), Mockito.anyString(),Mockito.anyString()))
                .thenAnswer(e->{
                    String param = "{\"assetBank\":\"HTBANK\",\"bankCardNo\":\"6212252303562781907\",\"busType\":\"API_ASSET\",\"cardId\":\"ae91dd58-77d5-4b03-91e2-2306be801f0b\",\"cardType\":\"DEBIT\",\"channel\":\"YQG\",\"createdAt\":1685414634000,\"cuid\":\"16402474\",\"id\":2060,\"idNo\":\"420101198707167960\",\"mobile\":\"13333333333\",\"name\":\"毕益辰\",\"serial\":\"ec403a50-89cd-4ab4-b634-276b33aafd2d\",\"signNum\":1,\"signStatus\":\"Y\",\"transSerial\":\"d9f0b967-49f5-4477-aef1-7d1154ac812a\",\"uid\":\"fb7993ad-caa3-4caa-bf5e-1124ef0ff53f\",\"updatedAt\":1685414777000,\"verifySerial\":\"91727815-1e8a-4f35-8217-1fe43937272c\",\"verifyToken\":\"mock-trans-serial1685414634776\"}";
                    BindCard bindCard = JSON.parseObject(param, BindCard.class);
                    bindCard.setBankCode("ICBC");
                    bindCard.setBankName("工商银行");
                    return bindCard;
                });

        Mockito.when(paramsMapConfigWrapMapper.queryByChannelAndInterfaceCodeAndParamType(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String paramType = e.getArgumentAt(2, String.class);
                    String str = "[{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"content\",\"fieldName\":\"加密后的接口参数\",\"id\":2187,\"interfaceCode\":\"repayPlan\",\"level\":0,\"outerFieldPath\":\"$.content\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"flowNo\",\"fieldName\":\"请求流水号\",\"id\":2190,\"interfaceCode\":\"repayPlan\",\"level\":0,\"outerFieldPath\":\"$.flowNo\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"key\",\"fieldName\":\"加密后的密钥\",\"fieldParent\":\"data\",\"id\":2186,\"interfaceCode\":\"repayPlan\",\"level\":0,\"outerFieldPath\":\"$.key\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"loanOrderId\",\"fieldName\":\"借款提现订单号\",\"id\":2191,\"interfaceCode\":\"repayPlan\",\"level\":1,\"outerFieldPath\":\"$.content.loanOrderId\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"orderNo\",\"fieldName\":\"合作方提现借据号\",\"fieldParent\":\"content\",\"id\":2193,\"innerFieldPath\":\"$.thirdOrderNo\",\"innerFieldType\":\"String\",\"interfaceCode\":\"repayPlan\",\"level\":1,\"outerFieldPath\":\"$.content.orderNo\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"sign\",\"fieldName\":\"数据签名\",\"id\":2189,\"interfaceCode\":\"repayPlan\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"timestamp\",\"fieldName\":\"请求时间戳（秒）\",\"id\":2188,\"interfaceCode\":\"repayPlan\",\"level\":0,\"outerFieldPath\":\"$.timestamp\",\"outerFieldType\":\"Integer\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"xyUserId\",\"fieldName\":\"小赢用户标识\",\"fieldParent\":\"content\",\"id\":2192,\"innerFieldPath\":\"$.userId\",\"innerFieldType\":\"String\",\"interfaceCode\":\"repayPlan\",\"level\":1,\"outerFieldPath\":\"$.content.xyUserId\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"}]";
                    if (ParamTypeEnum.RESPONSE.name().equals(paramType)) {
                        str = "[]";
                    }
                    return JSON.parseArray(str, ParamsMapConfig.class);
                });

        Mockito.when(interfaceConfigWrapMapper.queryByChannelAndInterfaceTypeAndMethodValue(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"id\":57,\"interfaceCode\":\"repayPlan\",\"interfaceName\":\"还款计划\",\"interfaceType\":\"HTTP_IN\",\"methodField\":\"$.method\",\"methodValue\":\"repayPlan\",\"serviceType\":\"repayPlan\",\"updateBy\":\"SYSTEM\",\"useConfig\":true}";
                    return JSON.parseObject(str, InterfaceConfig.class);
                });

        Mockito.when(configsUtil.configVersion(Mockito.anyString()))
                .thenAnswer(e -> "1");

        Mockito.when(configsUtil.fetchChannelConfigGray(Mockito.anyString()))
                .thenAnswer(e -> {
                    RepayConfig repayConfig = new RepayConfig();
                    repayConfig.setCanPrepay(1);
                    repayConfig.setExpireRepay(true);
                    repayConfig.setEarlyRepay(true);
                    repayConfig.setExceedRepay(true);
                    ChannelConfig channelConfig = new ChannelConfig();
                    channelConfig.setRepayConfig(repayConfig);
                    return channelConfig;
                });
    }

    @Test
    public void convertorToRequest() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME,XYKD.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, RouteKey.REPAY_PLAN);
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID,RouteKey.REPAY_PLAN);
        String requestStr = "{\"key\":\"11111\",\"content\":{\"loanOrderId\":\"1111\",\"xyUserId\":\"3123213\",\"orderNo\":\"1111\"},\"timestamp\":1686289592,\"sign\":\"416ca85bd22ac2a3c8ad7bf4acaf09ec\",\"referralKey\":\"LEXIANGJIE\",\"flowNo\":\"111111\"}";
        Request request = configConvert.convertorToRequest(requestStr, LendTrialRequest.class);
        System.out.println(JSON.toJSONString(request));
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME,XYKD.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD,RouteKey.REPAY_PLAN);
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID,RouteKey.REPAY_PLAN);
        HttpReqContextLocal.getArgs().put("serviceData", JSON.parseObject("{\"accountNo\":\"0131624866702216\",\"annualFeeRate\":35.99000000,\"assetId\":\"HTBANK\",\"bank\":\"HTBANK\",\"businessType\":\"API_ASSET\",\"cusOrderNo\":\"316248667035U40611\",\"discountedEarlySettleFee\":0,\"earlySettleAmount\":0,\"exceedDay\":0,\"exceedStatus\":\"M0\",\"feeRate\":0.02999167,\"firstInterestDate\":1682784000000,\"interestRate\":0.00098600,\"lendCardId\":\"ae91dd58-77d5-4b03-91e2-2306be801f0b\",\"lendStatus\":\"LENDING\",\"lendTime\":1685416695000,\"orderNo\":\"AS202305301000014\",\"orderType\":\"API_ASSET\",\"originalEarlySettleFee\":0,\"plans\":[{\"amount\":35352,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":550,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":33151,\"repaidAt\":1681808816000,\"repaymentDate\":1685289600000,\"stageNo\":1,\"stagePlanNo\":\"AS2023053010000140300\",\"warrantyFee\":1651},{\"amount\":35352,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":368,\"interest\":0,\"lateFee\":0,\"leftAmount\":35352,\"leftFee\":368,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":33333,\"leftWarrantyFee\":1651,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":33333,\"repaymentDate\":1687968000000,\"stageNo\":2,\"stagePlanNo\":\"AS2023053010000140301\",\"warrantyFee\":1651},{\"amount\":35353,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":184,\"interest\":0,\"lateFee\":0,\"leftAmount\":35353,\"leftFee\":184,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":33516,\"leftWarrantyFee\":1653,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":33516,\"repaymentDate\":1690560000000,\"stageNo\":3,\"stagePlanNo\":\"AS2023053010000140302\",\"warrantyFee\":1653}],\"principal\":100000,\"totalStage\":3,\"uid\":\"fb7993ad-caa3-4caa-bf5e-1124ef0ff53f\"}", OrderInfoResp.class));
        HttpReqContextLocal.getArgs().put("serviceDataOrder", JSON.parseObject("{\"amount\":100000,\"bankCardNo\":\"6212252303562781907\",\"channel\":\"YQG\",\"createdAt\":1685414782000,\"cuid\":\"16402474\",\"id\":2684,\"lendDate\":1685376000000,\"lentTime\":1685416695000,\"loanStatus\":\"LEND_SUCCESS\",\"message\":\"已放款\",\"orderNo\":\"AS202305301000014\",\"purpose\":\"1\",\"serial\":\"164587660038\",\"stage\":3,\"uid\":\"fb7993ad-caa3-4caa-bf5e-1124ef0ff53f\",\"updatedAt\":1685416695000}", LendOrder.class));
        String requestStr = "{\"canPrepayTime\":1685416695000,\"cardNo\":\"6212252303562781907\",\"repayPlans\":[{\"actAmount\":35352,\"actFee\":550,\"actInterest\":0,\"actLateFee\":0,\"actPrepaymentFee\":0,\"actPrincipal\":33151,\"actWarrantyFee\":1651,\"amount\":35352,\"billStatus\":2,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"dueTime\":1685289600000,\"fee\":550,\"interest\":0,\"lateFee\":0,\"payOffTime\":1681808816000,\"payType\":\"MANUAL_REPAY\",\"periodNo\":1,\"prepaymentFee\":0,\"principal\":33151,\"remark\":\"当期已还清，已还款353.52元\",\"startTime\":1682784000000,\"warrantyFee\":1651},{\"actAmount\":0,\"actFee\":0,\"actInterest\":0,\"actLateFee\":0,\"actPrepaymentFee\":0,\"actPrincipal\":0,\"actWarrantyFee\":0,\"amount\":35352,\"billStatus\":1,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"dueTime\":1687968000000,\"fee\":368,\"interest\":0,\"lateFee\":0,\"periodNo\":2,\"prepaymentFee\":0,\"principal\":33333,\"remark\":\"含本金333.33元，手续费20.19元\",\"startTime\":1685376000000,\"warrantyFee\":1651},{\"actAmount\":0,\"actFee\":0,\"actInterest\":0,\"actLateFee\":0,\"actPrepaymentFee\":0,\"actPrincipal\":0,\"actWarrantyFee\":0,\"amount\":35353,\"billStatus\":1,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"dueTime\":1690560000000,\"fee\":184,\"interest\":0,\"lateFee\":0,\"periodNo\":3,\"prepaymentFee\":0,\"principal\":33516,\"remark\":\"含本金335.16元，手续费18.37元\",\"startTime\":1688054400000,\"warrantyFee\":1653}],\"result\":\"S\",\"thirdOrderNo\":\"164587660038\",\"userId\":\"16402474\"}";
        RepayPlanResponse repayPlanResponse = JSON.parseObject(requestStr, RepayPlanResponse.class);
        repayPlanResponse.setCanPrepay(0);
        Object o = configConvert.convertToDto(repayPlanResponse);
        System.out.println(JSON.toJSONString(o));

    }

}
