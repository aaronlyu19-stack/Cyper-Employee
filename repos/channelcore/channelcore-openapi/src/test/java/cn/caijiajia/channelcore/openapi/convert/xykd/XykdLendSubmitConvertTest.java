package cn.caijiajia.channelcore.openapi.convert.xykd;

import cn.caijiajia.channelcore.config.constants.ParamTypeEnum;
import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.conver.CommonConvertor;
import cn.caijiajia.channelcore.config.conver.ConfigConvert;
import cn.caijiajia.channelcore.config.conver.lend.LendSubmitConvertor;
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
import cn.caijiajia.channelcore.dal.mybatis.model.ParamsMapConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.RepayConfig;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.convert.xykd.LendSubmitConvertServiceImpl;
import cn.caijiajia.channelcore.openapi.filedhandle.xykd.LendFieldHandleServiceImpl;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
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
import static cn.caijiajia.channelcore.enums.ParamConfigChannel.XYKD;

/**
 * @author wuxiaoxing
 * @date 2023/6/14 10:18
 */
public class XykdLendSubmitConvertTest {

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
    private LendSubmitConvertor lendSubmitConvertor;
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
    private LendSubmitConvertServiceImpl lendSubmitConvertService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        Map<String, CommonConvertor> commonConvertorMap = Maps.newHashMap();
        commonConvertorMap.put(RouteKey.LEND_SUBMIT, lendSubmitConvertor);
        ReflectionTestUtils.setField(configConvert, "commonConvertorMap", commonConvertorMap);

        ReflectionTestUtils.setField(interfaceService, "interfaceConfigWrapMapper", interfaceConfigWrapMapper);
        ReflectionTestUtils.setField(interfaceService, "configsUtil", configsUtil);

        ReflectionTestUtils.setField(lendSubmitConvertor, "paramHandleService", paramHandleService);
        Map<String, IConvertService> convertServiceMap = Maps.newHashMap();
        convertServiceMap.put(Joiner.on("_").join(XYKD.getChannel(), lendSubmitConvertService.scene()),lendSubmitConvertService);
        ReflectionTestUtils.setField(lendSubmitConvertor, "convertServiceMap", convertServiceMap);
        ReflectionTestUtils.setField(lendSubmitConvertor, "iConvertService", lendSubmitConvertService);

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

        LendSubmitRequest lendSubmitRequest = LendSubmitRequest.builder().thirdOrderNo("11111").build();
        ReflectionTestUtils.setField(lendSubmitConvertor, "request", lendSubmitRequest);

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
                    String str = "[{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"bankCardId\",\"fieldName\":\"卡id\",\"fieldParent\":\"content\",\"id\":2148,\"interfaceCode\":\"lendSubmit\",\"level\":1,\"outerFieldPath\":\"$.content.bankCardId\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"BANK\\\",\\\"method\\\":\\\"queryBankBySerial\\\",\\\"handleParam\\\":{\\\"channel\\\":\\\"XYKD\\\",\\\"serial\\\":\\\"$.content.bankCardId\\\",\\\"cuid\\\":\\\"$.content.xyUserId\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.BankFieldHandleVo\\\"}\",\"fieldHandleValue\":\"$.bankCode\",\"fieldKey\":\"bankCode\",\"fieldName\":\"银行机构号\",\"fieldParent\":\"content\",\"id\":2154,\"innerFieldPath\":\"$.bankCode\",\"innerFieldType\":\"String\",\"interfaceCode\":\"lendSubmit\",\"level\":1,\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"BANK\\\",\\\"method\\\":\\\"queryBankBySerial\\\",\\\"handleParam\\\":{\\\"channel\\\":\\\"XYKD\\\",\\\"serial\\\":\\\"$.content.bankCardId\\\",\\\"cuid\\\":\\\"$.content.xyUserId\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.BankFieldHandleVo\\\"}\",\"fieldHandleValue\":\"$.bankName\",\"fieldKey\":\"bankName\",\"fieldName\":\"银行名称\",\"fieldParent\":\"content\",\"id\":2155,\"innerFieldPath\":\"$.bankName\",\"innerFieldType\":\"String\",\"interfaceCode\":\"lendSubmit\",\"level\":1,\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"BANK\\\",\\\"method\\\":\\\"queryBankBySerial\\\",\\\"handleParam\\\":{\\\"channel\\\":\\\"XYKD\\\",\\\"serial\\\":\\\"$.content.bankCardId\\\",\\\"cuid\\\":\\\"$.content.xyUserId\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.BankFieldHandleVo\\\"}\",\"fieldHandleValue\":\"$.bankCardNo\",\"fieldKey\":\"bank_card\",\"fieldName\":\"银行卡号\",\"fieldParent\":\"content\",\"id\":2150,\"innerFieldPath\":\"$.bankCard\",\"innerFieldType\":\"String\",\"interfaceCode\":\"lendSubmit\",\"level\":1,\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"BANK\\\",\\\"method\\\":\\\"queryBankBySerial\\\",\\\"handleParam\\\":{\\\"channel\\\":\\\"XYKD\\\",\\\"serial\\\":\\\"$.content.bankCardId\\\",\\\"cuid\\\":\\\"$.content.xyUserId\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.BankFieldHandleVo\\\"}\",\"fieldHandleValue\":\"$.idNo\",\"fieldKey\":\"certificateNo\",\"fieldName\":\"身份证号码\",\"fieldParent\":\"content\",\"id\":2152,\"innerFieldPath\":\"$.certificateNo\",\"innerFieldType\":\"String\",\"interfaceCode\":\"lendSubmit\",\"level\":1,\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"content\",\"fieldName\":\"加密后的接口参数\",\"id\":2140,\"interfaceCode\":\"lendSubmit\",\"level\":0,\"outerFieldPath\":\"$.content\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"flowNo\",\"fieldName\":\"请求流水号\",\"id\":2143,\"interfaceCode\":\"lendSubmit\",\"level\":0,\"outerFieldPath\":\"$.flowNo\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"key\",\"fieldName\":\"加密后的密钥\",\"id\":2139,\"interfaceCode\":\"lendSubmit\",\"level\":0,\"outerFieldPath\":\"$.key\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"loanAmount\",\"fieldName\":\"借款金额\",\"fieldParent\":\"content\",\"id\":2146,\"innerFieldPath\":\"$.amount\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"lendSubmit\",\"level\":1,\"outerFieldPath\":\"$.content.loanAmount\",\"outerFieldType\":\"Long\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"LEND\\\",\\\"method\\\":\\\"apiLendPurpose\\\",\\\"handleParam\\\":{\\\"channel\\\":\\\"XYKD\\\",\\\"loanPurpose\\\":\\\"$.content.loanIntention\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.LendFieldHandleVo\\\"}\",\"fieldKey\":\"loanIntention\",\"fieldName\":\"借款用途\",\"fieldParent\":\"content\",\"id\":2149,\"innerFieldPath\":\"$.loanPurpose\",\"innerFieldType\":\"String\",\"interfaceCode\":\"lendSubmit\",\"level\":1,\"outerFieldPath\":\"$.content.loanIntention\",\"outerFieldType\":\"Integer\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"loanOrderId\",\"fieldName\":\"借款提现订单号\",\"fieldParent\":\"content\",\"id\":2144,\"innerFieldPath\":\"$.thirdOrderNo\",\"innerFieldType\":\"String\",\"interfaceCode\":\"lendSubmit\",\"level\":1,\"outerFieldPath\":\"$.content.loanOrderId\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"loanPeriod\",\"fieldName\":\"借款期数\",\"fieldParent\":\"content\",\"id\":2147,\"innerFieldPath\":\"$.stage\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"lendSubmit\",\"level\":1,\"outerFieldPath\":\"$.content.loanPeriod\",\"outerFieldType\":\"Integer\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"BANK\\\",\\\"method\\\":\\\"queryBankBySerial\\\",\\\"handleParam\\\":{\\\"channel\\\":\\\"XYKD\\\",\\\"serial\\\":\\\"$.content.bankCardId\\\",\\\"cuid\\\":\\\"$.content.xyUserId\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.BankFieldHandleVo\\\"}\",\"fieldHandleValue\":\"$.mobile\",\"fieldKey\":\"mobile\",\"fieldName\":\"手机号码\",\"fieldParent\":\"content\",\"id\":2151,\"innerFieldPath\":\"$.mobile\",\"innerFieldType\":\"String\",\"interfaceCode\":\"lendSubmit\",\"level\":1,\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"BANK\\\",\\\"method\\\":\\\"queryBankBySerial\\\",\\\"handleParam\\\":{\\\"channel\\\":\\\"XYKD\\\",\\\"serial\\\":\\\"$.content.bankCardId\\\",\\\"cuid\\\":\\\"$.content.xyUserId\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.BankFieldHandleVo\\\"}\",\"fieldHandleValue\":\"$.name\",\"fieldKey\":\"name\",\"fieldName\":\"姓名\",\"fieldParent\":\"content\",\"id\":2153,\"innerFieldPath\":\"$.name\",\"innerFieldType\":\"String\",\"interfaceCode\":\"lendSubmit\",\"level\":1,\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"referralKey\",\"fieldName\":\"分配的产品id\",\"id\":2138,\"interfaceCode\":\"lendSubmit\",\"level\":0,\"outerFieldPath\":\"$.referralKey\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"sign\",\"fieldName\":\"数据签名\",\"id\":2142,\"interfaceCode\":\"lendSubmit\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"timestamp\",\"fieldName\":\"请求时间戳（秒）\",\"id\":2141,\"interfaceCode\":\"lendSubmit\",\"level\":0,\"outerFieldPath\":\"$.timestamp\",\"outerFieldType\":\"Integer\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"xyUserId\",\"fieldName\":\"小赢用户标识\",\"fieldParent\":\"content\",\"id\":2145,\"innerFieldPath\":\"$.userId\",\"innerFieldType\":\"String\",\"interfaceCode\":\"lendSubmit\",\"level\":1,\"outerFieldPath\":\"$.content.xyUserId\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"}]";
                    if (ParamTypeEnum.RESPONSE.name().equals(paramType)) {
                        str = "[{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"content\",\"fieldName\":\"加密后的返回数据\",\"id\":2157,\"interfaceCode\":\"lendSubmit\",\"level\":0,\"outerFieldPath\":\"$.content\",\"outerFieldType\":\"Object\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"data\",\"fieldName\":\"返回数据\",\"fieldParent\":\"content\",\"id\":2163,\"interfaceCode\":\"lendSubmit\",\"level\":1,\"outerFieldPath\":\"$.content.data\",\"outerFieldType\":\"Object\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"configValue\":\"0\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"errCode\",\"fieldName\":\"错误码\",\"fieldParent\":\"content\",\"id\":2161,\"interfaceCode\":\"lendSubmit\",\"level\":1,\"outerFieldPath\":\"$.content.errCode\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"configValue\":\"ok\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"errStr\",\"fieldName\":\"错误信息\",\"fieldParent\":\"content\",\"id\":2162,\"interfaceCode\":\"lendSubmit\",\"level\":1,\"outerFieldPath\":\"$.content.errStr\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"key\",\"fieldName\":\"加密后的密钥\",\"id\":2156,\"interfaceCode\":\"lendSubmit\",\"level\":0,\"outerFieldPath\":\"$.key\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"orderNo\",\"fieldName\":\"合作方提现借据号\",\"fieldParent\":\"data\",\"id\":2164,\"interfaceCode\":\"lendSubmit\",\"level\":2,\"outerFieldPath\":\"$.content.data.orderNo\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"configValue\":\"LEXIANGJIE\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"referralKey\",\"fieldName\":\"分配的产品id\",\"id\":2160,\"interfaceCode\":\"lendSubmit\",\"level\":0,\"outerFieldPath\":\"$.referralKey\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"sign\",\"fieldName\":\"数据签名\",\"id\":2159,\"interfaceCode\":\"lendSubmit\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"DATE\\\",\\\"method\\\":\\\"date2SecondInteger\\\",\\\"handleParam\\\":{},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.DateFieldHandleVo\\\"}\",\"fieldKey\":\"timestamp\",\"fieldName\":\"请求时间戳（秒）\",\"id\":2158,\"interfaceCode\":\"lendSubmit\",\"level\":0,\"outerFieldPath\":\"$.timestamp\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"}]";
                    }
                    return JSON.parseArray(str, ParamsMapConfig.class);
                });

        Mockito.when(interfaceConfigWrapMapper.queryByChannelAndInterfaceTypeAndMethodValue(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"id\":55,\"interfaceCode\":\"lendSubmit\",\"interfaceName\":\"借款提交\",\"interfaceType\":\"HTTP_IN\",\"methodField\":\"$.method\",\"methodValue\":\"lendSubmit\",\"serviceType\":\"lendSubmit\",\"updateBy\":\"SYSTEM\",\"useConfig\":true}";
                    return JSON.parseObject(str, InterfaceConfig.class);
                });

        Mockito.when(configsUtil.configVersion(Mockito.anyString()))
                .thenAnswer(e -> "1");

        Mockito.when(configsUtil.fetchChannelConfigV2(Mockito.anyString()))
                .thenAnswer(e -> {
                    RepayConfig repayConfig = new RepayConfig();
                    repayConfig.setCanPrepay(1);
                    ChannelConfig channelConfig = new ChannelConfig();
                    channelConfig.setRepayConfig(repayConfig);
                    return channelConfig;
                });
    }

    @Test
    public void convertorToRequest() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, XYKD.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, RouteKey.LEND_SUBMIT);
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, RouteKey.LEND_SUBMIT);
        String requestStr = "{\"key\":\"11111\",\"content\":{\"loanOrderId\":\"1111\",\"xyUserId\":\"3123213\",\"loanAmount\":5000000,\"loanPeriod\":12,\"bankCardId\":\"123333\",\"loanIntention\":\"123333\"},\"timestamp\":1686289592,\"sign\":\"416ca85bd22ac2a3c8ad7bf4acaf09ec\",\"referralKey\":\"LEXIANGJIE\",\"flowNo\":\"111111\"}";
        Request request = configConvert.convertorToRequest(requestStr, LendSubmitRequest.class);
        System.out.println(JSON.toJSONString(request));
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, XYKD.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, RouteKey.LEND_SUBMIT);
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, RouteKey.LEND_SUBMIT);
        String resp = "{\"result\":\"S\"}";
        Object o = configConvert.convertToDto(JSON.parseObject(resp, DefaultResponseBody.class));
        System.out.println(JSON.toJSONString(o));
    }

}
