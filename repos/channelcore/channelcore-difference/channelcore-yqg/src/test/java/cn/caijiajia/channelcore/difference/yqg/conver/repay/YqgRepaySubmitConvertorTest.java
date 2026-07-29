package cn.caijiajia.channelcore.difference.yqg.conver.repay;

import cn.caijiajia.channelcore.config.constants.ParamTypeEnum;
import cn.caijiajia.channelcore.config.conver.CommonConvertor;
import cn.caijiajia.channelcore.config.conver.ConfigConvert;
import cn.caijiajia.channelcore.config.conver.repay.RepaySubmitConvertor;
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
import cn.caijiajia.channelcore.difference.yqg.constants.YqgMethods;
import cn.caijiajia.channelcore.difference.yqg.service.repay.YqgRepaySubmitConvertServiceImpl;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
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
public class YqgRepaySubmitConvertorTest {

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
    private RepaySubmitConvertor repaySubmitConvertor;
    @Spy
    private YqgRepaySubmitConvertServiceImpl yqgRepaySubmitConvertService;
    @Spy
    private ValidateHandleService validateHandleService;
    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private ApiLendPurposeDictService apiLendPurposeDictService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        ReflectionTestUtils.setField(lendFieldHandleService, "lendBasicService", lendBasicService);
        ReflectionTestUtils.setField(lendFieldHandleService, "apiLendPurposeDictService", apiLendPurposeDictService);
        ReflectionTestUtils.setField(repayFieldHandleService, "configsUtil", configsUtil);

        ReflectionTestUtils.setField(validateHandleService, "serviceFetchCommon", serviceFetchCommon);

        Map<String, IConvertService> convertServiceMap = Maps.newHashMap();
        convertServiceMap.put(Joiner.on("_").join(YQG.getChannel(), yqgRepaySubmitConvertService.scene()),yqgRepaySubmitConvertService);
        ReflectionTestUtils.setField(repaySubmitConvertor, "convertServiceMap", convertServiceMap);

        ReflectionTestUtils.setField(repaySubmitConvertor, "paramHandleService", paramHandleService);
        ReflectionTestUtils.setField(repaySubmitConvertor, "iConvertService", yqgRepaySubmitConvertService);

        Map<String, CommonConvertor> commonConvertorMap = Maps.newHashMap();
        commonConvertorMap.put(YqgMethods.REPAY_SUBMIT.getRouteKey(), repaySubmitConvertor);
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

        Mockito.when(lendBasicService.queryBySerialAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e->{
                    String param = "{\"amount\":100000,\"bankCardNo\":\"6212252303562781907\",\"channel\":\"YQG\",\"createdAt\":1685414782000,\"cuid\":\"16402474\",\"id\":2684,\"lendDate\":1685376000000,\"lentTime\":1685416695000,\"loanStatus\":\"LEND_SUCCESS\",\"message\":\"已放款\",\"orderNo\":\"AS202305301000014\",\"purpose\":\"1\",\"serial\":\"164587660038\",\"stage\":3,\"uid\":\"fb7993ad-caa3-4caa-bf5e-1124ef0ff53f\",\"updatedAt\":1685416695000}";
                    return JSON.parseObject(param, LendOrder.class);
                });

        Mockito.when(interfaceService.loadInterfaceConfig(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"channel\":\"YQG\",\"createAt\":1685417729000,\"createBy\":\"SYSTEM\",\"id\":43,\"interfaceCode\":\"repaySubmit\",\"interfaceName\":\"还款提交\",\"interfaceType\":\"HTTP_IN\",\"methodField\":\"$.method\",\"methodValue\":\"/yqg/api/v2/repay\",\"serviceType\":\"repaySubmit\",\"updateAt\":1685417729000,\"updateBy\":\"SYSTEM\",\"useConfig\":true}";
                    return JSON.parseObject(str, InterfaceConfig.class);
                });

        Mockito.when(paramsMapConfigWrapMapper.queryByChannelAndInterfaceCodeAndParamType(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String paramType = e.getArgumentAt(2, String.class);
                    String str = "[{\"channel\":\"YQG\",\"createAt\":1685417729000,\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"BANK\\\",\\\"method\\\":\\\"queryLastBankByThirdOrderNo\\\",\\\"handleParam\\\":{\\\"channel\\\":\\\"YQG\\\",\\\"thirdOrderNo\\\":\\\"$.data.order_no\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.BankFieldHandleVo\\\"}\",\"fieldHandleValue\":\"$.bankCardNo\",\"fieldKey\":\"cardNo\",\"fieldName\":\"银行卡号\",\"fieldParent\":\"data\",\"id\":1310,\"innerFieldPath\":\"$.cardNo\",\"innerFieldType\":\"String\",\"interfaceCode\":\"repaySubmit\",\"level\":1,\"paramType\":\"REQUEST\",\"updateAt\":1685417729000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685417729000,\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"BANK\\\",\\\"method\\\":\\\"queryLastBankByThirdOrderNo\\\",\\\"handleParam\\\":{\\\"channel\\\":\\\"YQG\\\",\\\"thirdOrderNo\\\":\\\"$.data.order_no\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.BankFieldHandleVo\\\"}\",\"fieldHandleValue\":\"$.idNo\",\"fieldKey\":\"certificateNo\",\"fieldName\":\"身份证号\",\"fieldParent\":\"data\",\"id\":1313,\"innerFieldPath\":\"$.certificateNo\",\"innerFieldType\":\"String\",\"interfaceCode\":\"repaySubmit\",\"level\":1,\"paramType\":\"REQUEST\",\"updateAt\":1685417729000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685417729000,\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"data\",\"fieldName\":\"请求体\",\"id\":1305,\"interfaceCode\":\"repaySubmit\",\"level\":0,\"outerFieldPath\":\"$.data\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateAt\":1685417729000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685417729000,\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"BANK\\\",\\\"method\\\":\\\"queryLastBankByThirdOrderNo\\\",\\\"handleParam\\\":{\\\"channel\\\":\\\"YQG\\\",\\\"thirdOrderNo\\\":\\\"$.data.order_no\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.BankFieldHandleVo\\\"}\",\"fieldHandleValue\":\"$.mobile\",\"fieldKey\":\"mobile\",\"fieldName\":\"银行手机号码\",\"fieldParent\":\"data\",\"id\":1311,\"innerFieldPath\":\"$.mobile\",\"innerFieldType\":\"String\",\"interfaceCode\":\"repaySubmit\",\"level\":1,\"paramType\":\"REQUEST\",\"updateAt\":1685417729000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685417729000,\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"order_no\",\"fieldName\":\"订单编号\",\"fieldParent\":\"data\",\"id\":1306,\"innerFieldPath\":\"$.thirdOrderNo\",\"innerFieldType\":\"String\",\"interfaceCode\":\"repaySubmit\",\"level\":1,\"outerFieldPath\":\"$.data.order_no\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateAt\":1685417729000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685417729000,\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"period_nos\",\"fieldName\":\"期数\",\"fieldParent\":\"data\",\"id\":1308,\"innerFieldPath\":\"$.periodNos\",\"innerFieldType\":\"String\",\"interfaceCode\":\"repaySubmit\",\"level\":1,\"outerFieldPath\":\"$.data.period_nos\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateAt\":1685417729000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685417729000,\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"repay_no\",\"fieldName\":\"还款编号\",\"fieldParent\":\"data\",\"id\":1309,\"innerFieldPath\":\"$.repaymentId\",\"innerFieldType\":\"String\",\"interfaceCode\":\"repaySubmit\",\"level\":1,\"outerFieldPath\":\"$.data.repay_no\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateAt\":1685417729000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685417729000,\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"sign\",\"fieldName\":\"签名\",\"id\":1304,\"interfaceCode\":\"repaySubmit\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateAt\":1685417729000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685417729000,\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"LEND\\\",\\\"method\\\":\\\"queryLendOrderBySerial\\\",\\\"handleParam\\\":{\\\"serial\\\":\\\"$.data.order_no\\\",\\\"channel\\\":\\\"YQG\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.LendFieldHandleVo\\\"}\",\"fieldHandleValue\":\"$.cuid\",\"fieldKey\":\"userId\",\"fieldName\":\"授信编号\",\"fieldParent\":\"data\",\"id\":1307,\"innerFieldPath\":\"$.userId\",\"innerFieldType\":\"String\",\"interfaceCode\":\"repaySubmit\",\"level\":1,\"paramType\":\"REQUEST\",\"updateAt\":1685417729000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685417729000,\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"BANK\\\",\\\"method\\\":\\\"queryLastBankByThirdOrderNo\\\",\\\"handleParam\\\":{\\\"channel\\\":\\\"YQG\\\",\\\"thirdOrderNo\\\":\\\"$.data.order_no\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.BankFieldHandleVo\\\"}\",\"fieldHandleValue\":\"$.name\",\"fieldKey\":\"userName\",\"fieldName\":\"用户名\",\"fieldParent\":\"data\",\"id\":1312,\"innerFieldPath\":\"$.userName\",\"innerFieldType\":\"String\",\"interfaceCode\":\"repaySubmit\",\"level\":1,\"paramType\":\"REQUEST\",\"updateAt\":1685417729000,\"updateBy\":\"SYSTEM\"}]";
                    if (ParamTypeEnum.RESPONSE.name().equals(paramType)) {
                        str = "[{\"channel\":\"YQG\",\"createAt\":1685417729000,\"createBy\":\"SYSTEM\",\"fieldKey\":\"code_verify_no\",\"fieldName\":\"验证码校验编号\",\"id\":1314,\"interfaceCode\":\"repaySubmit\",\"level\":0,\"outerFieldPath\":\"$.code_verify_no\",\"outerFieldType\":\"string\",\"paramType\":\"RESPONSE\",\"updateAt\":1685417729000,\"updateBy\":\"SYSTEM\"}]";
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
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, YqgMethods.REPAY_SUBMIT.getMethod());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, YqgMethods.REPAY_SUBMIT.getRouteKey());
        String requestStr = "{\"data\":{\"order_no\":\"164587660038\",\"repay_no\":\"Hghsagshga\",\"period_nos\":\"1\"},\"method\":\"/yqg/api/v2/repay\",\"profile\":\"111\"}";
        Request request = configConvert.convertorToRequest(requestStr, RepaySubmitRequest.class);
        System.out.println(JSON.toJSONString(request));
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, YQG.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, YqgMethods.REPAY_SUBMIT.getMethod());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, YqgMethods.REPAY_SUBMIT.getRouteKey());
        String resp = "{\"result\":\"S\"}";
        Object o = configConvert.convertToDto(JSON.parseObject(resp, DefaultResponseBody.class));
        System.out.println(JSON.toJSONString(o));
    }

    @Test
    public void exceptionConvert() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, YQG.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, YqgMethods.REPAY_SUBMIT.getMethod());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, YqgMethods.REPAY_SUBMIT.getRouteKey());
        HttpReqContextLocal.getArgs().put("seqNo", "11111111");
        Object o = configConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.BIND_CARD_NEED_SIGN.getCode(), ChannelBusinessErrorEnum.BIND_CARD_NEED_SIGN.getMsg()));
        System.out.println(JSON.toJSONString(o));
    }

}