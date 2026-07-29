package cn.caijiajia.channelcore.openapi.convert.xykd;

import cn.caijiajia.channelcore.config.constants.ParamTypeEnum;
import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.conver.CommonConvertor;
import cn.caijiajia.channelcore.config.conver.ConfigConvert;
import cn.caijiajia.channelcore.config.conver.lend.LendQueryConvertor;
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
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.filedhandle.xykd.LendFieldHandleServiceImpl;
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
public class XykdLendQueryConvertTest {

    @InjectMocks
    private ConfigConvert configConvert;
    @Spy
    private LendQueryConvertor lendQueryConvertor;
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
    private NumberFieldHandleService numberFieldHandleService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        Map<String, CommonConvertor> commonConvertorMap = Maps.newHashMap();
        commonConvertorMap.put(RouteKey.LEND_QUERY, lendQueryConvertor);
        ReflectionTestUtils.setField(configConvert, "commonConvertorMap", commonConvertorMap);

        ReflectionTestUtils.setField(interfaceService, "interfaceConfigWrapMapper", interfaceConfigWrapMapper);
        ReflectionTestUtils.setField(interfaceService, "configsUtil", configsUtil);

        ReflectionTestUtils.setField(lendQueryConvertor, "paramHandleService", paramHandleService);
        Map<String, IConvertService> convertServiceMap = Maps.newHashMap();
        ReflectionTestUtils.setField(lendQueryConvertor, "convertServiceMap", convertServiceMap);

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
                dateFieldHandleService, bankFieldHandleService, lendFieldHandleService, numberFieldHandleService);
        ReflectionTestUtils.setField(serviceFetchCommon, "fieldHandleServiceList", fieldHandleServiceList);

        ReflectionTestUtils.setField(repayFieldHandleService, "configsUtil", configsUtil);

        ReflectionTestUtils.setField(bankFieldHandleService, "cardBasicService", cardBasicService);

        ReflectionTestUtils.setField(lendFieldHandleService, "apiLendPurposeDictService", apiLendPurposeDictService);

        Mockito.when(apiLendPurposeDictService.apiLendPurpose(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> "2");

        Mockito.when(cardBasicService.queryByCuidAndChannelAndSerial(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String param = "{\"assetBank\":\"HTBANK\",\"bankCardNo\":\"6212252303562781907\",\"busType\":\"API_ASSET\",\"cardId\":\"ae91dd58-77d5-4b03-91e2-2306be801f0b\",\"cardType\":\"DEBIT\",\"channel\":\"YQG\",\"createdAt\":1685414634000,\"cuid\":\"16402474\",\"id\":2060,\"idNo\":\"420101198707167960\",\"mobile\":\"13333333333\",\"name\":\"毕益辰\",\"serial\":\"ec403a50-89cd-4ab4-b634-276b33aafd2d\",\"signNum\":1,\"signStatus\":\"Y\",\"transSerial\":\"d9f0b967-49f5-4477-aef1-7d1154ac812a\",\"uid\":\"fb7993ad-caa3-4caa-bf5e-1124ef0ff53f\",\"updatedAt\":1685414777000,\"verifySerial\":\"91727815-1e8a-4f35-8217-1fe43937272c\",\"verifyToken\":\"mock-trans-serial1685414634776\"}";
                    BindCard bindCard = JSON.parseObject(param, BindCard.class);
                    bindCard.setBankCode("ICBC");
                    bindCard.setBankName("工商银行");
                    return bindCard;
                });

        Mockito.when(paramsMapConfigWrapMapper.queryByChannelAndInterfaceCodeAndParamType(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String paramType = e.getArgumentAt(2, String.class);
                    String str = "[{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"content\",\"fieldName\":\"加密后的接口参数\",\"id\":2166,\"interfaceCode\":\"lendQuery\",\"level\":0,\"outerFieldPath\":\"$.content\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"flowNo\",\"fieldName\":\"请求流水号\",\"id\":2169,\"interfaceCode\":\"lendQuery\",\"level\":0,\"outerFieldPath\":\"$.flowNo\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"key\",\"fieldName\":\"加密后的密钥\",\"fieldParent\":\"content\",\"id\":2165,\"interfaceCode\":\"lendQuery\",\"level\":0,\"outerFieldPath\":\"$.key\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"loanOrderId\",\"fieldName\":\"借款提现订单号\",\"fieldParent\":\"content\",\"id\":2170,\"innerFieldPath\":\"$.thirdOrderNo\",\"innerFieldType\":\"String\",\"interfaceCode\":\"lendQuery\",\"level\":1,\"outerFieldPath\":\"$.content.loanOrderId\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"sign\",\"fieldName\":\"数据签名\",\"id\":2168,\"interfaceCode\":\"lendQuery\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"timestamp\",\"fieldName\":\"请求时间戳（秒）\",\"id\":2167,\"interfaceCode\":\"lendQuery\",\"level\":0,\"outerFieldPath\":\"$.timestamp\",\"outerFieldType\":\"Integer\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"xyUserId\",\"fieldName\":\"小赢用户标识\",\"fieldParent\":\"content\",\"id\":2171,\"innerFieldPath\":\"$.userId\",\"innerFieldType\":\"String\",\"interfaceCode\":\"lendQuery\",\"level\":1,\"outerFieldPath\":\"$.content.xyUserId\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"}]";
                    if (ParamTypeEnum.RESPONSE.name().equals(paramType)) {
                        str = "[{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"content\",\"fieldName\":\"加密后的返回数据\",\"id\":2173,\"interfaceCode\":\"lendQuery\",\"level\":0,\"outerFieldPath\":\"$.content\",\"outerFieldType\":\"Object\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"data\",\"fieldName\":\"返回数据\",\"fieldParent\":\"content\",\"id\":2179,\"interfaceCode\":\"lendQuery\",\"level\":1,\"outerFieldPath\":\"$.content.data\",\"outerFieldType\":\"Object\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"configValue\":\"0\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"errCode\",\"fieldName\":\"错误码\",\"fieldParent\":\"content\",\"id\":2177,\"interfaceCode\":\"lendQuery\",\"level\":1,\"outerFieldPath\":\"$.content.errCode\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"configValue\":\"ok\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"errStr\",\"fieldName\":\"错误信息\",\"fieldParent\":\"content\",\"id\":2178,\"interfaceCode\":\"lendQuery\",\"level\":1,\"outerFieldPath\":\"$.content.errStr\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"key\",\"fieldName\":\"加密后的密钥\",\"id\":2172,\"interfaceCode\":\"lendQuery\",\"level\":0,\"outerFieldPath\":\"$.key\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"loanAmount\",\"fieldName\":\"放款金额\",\"fieldParent\":\"data\",\"id\":2183,\"innerFieldPath\":\"$.amount\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"lendQuery\",\"level\":2,\"outerFieldPath\":\"$.content.data.loanAmount\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"loanSuccessTime\",\"fieldName\":\"放款成功的时间\",\"fieldParent\":\"data\",\"id\":2182,\"innerFieldPath\":\"$.resultTime\",\"innerFieldType\":\"Long\",\"interfaceCode\":\"lendQuery\",\"level\":2,\"outerFieldPath\":\"$.content.data.loanSuccessTime\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"msg\",\"fieldName\":\"失败或者拒绝的原因\",\"fieldParent\":\"data\",\"id\":2181,\"innerFieldPath\":\"$.message\",\"innerFieldType\":\"String\",\"interfaceCode\":\"lendQuery\",\"level\":2,\"outerFieldPath\":\"$.content.data.msg\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"orderNo\",\"fieldName\":\"合作方提现借据号\",\"fieldParent\":\"data\",\"id\":2184,\"innerFieldPath\":\"$.thirdOrderNo\",\"innerFieldType\":\"String\",\"interfaceCode\":\"lendQuery\",\"level\":2,\"outerFieldPath\":\"$.content.data.orderNo\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"configValue\":\"LEXIANGJIE\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"referralKey\",\"fieldName\":\"分配的产品id\",\"id\":2176,\"interfaceCode\":\"lendQuery\",\"level\":0,\"outerFieldPath\":\"$.referralKey\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"sign\",\"fieldName\":\"数据签名\",\"id\":2175,\"interfaceCode\":\"lendQuery\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"XYKD_LEND\\\",\\\"method\\\":\\\"lendStatusConvert\\\",\\\"handleParam\\\":{\\\"loanStatus\\\":\\\"$.loanStatus\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.LendFieldHandleVo\\\"}\\r\\n\",\"fieldKey\":\"status\",\"fieldName\":\"借款审核结果\",\"fieldParent\":\"data\",\"id\":2180,\"innerFieldPath\":\"$.loanStatus\",\"innerFieldType\":\"String\",\"interfaceCode\":\"lendQuery\",\"level\":2,\"outerFieldPath\":\"$.content.data.status\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"DATE\\\",\\\"method\\\":\\\"date2SecondInteger\\\",\\\"handleParam\\\":{},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.DateFieldHandleVo\\\"}\",\"fieldKey\":\"timestamp\",\"fieldName\":\"请求时间戳（秒）\",\"id\":2174,\"interfaceCode\":\"lendQuery\",\"level\":0,\"outerFieldPath\":\"$.timestamp\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"NUMBER\\\",\\\"method\\\":\\\"division\\\",\\\"handleParam\\\":{\\\"dividend\\\":\\\"$.annualFeeRate\\\",\\\"divisor\\\":100,\\\"reserve\\\":4,\\\"roundingMode\\\":\\\"HALF_UP\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.NumberFieldHandleVo\\\"}\\r\\n\",\"fieldKey\":\"yearRate\",\"fieldName\":\"年化利率\",\"fieldParent\":\"data\",\"id\":2185,\"innerFieldPath\":\"$.annualFeeRate\",\"innerFieldType\":\"BigDecimal\",\"interfaceCode\":\"lendQuery\",\"level\":2,\"outerFieldPath\":\"$.content.data.yearRate\",\"outerFieldType\":\"BigDecimal\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"}]";
                    }
                    return JSON.parseArray(str, ParamsMapConfig.class);
                });

        Mockito.when(interfaceConfigWrapMapper.queryByChannelAndInterfaceTypeAndMethodValue(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"id\":56,\"interfaceCode\":\"lendQuery\",\"interfaceName\":\"借款结果\",\"interfaceType\":\"HTTP_IN\",\"methodField\":\"$.method\",\"methodValue\":\"lendQuery\",\"serviceType\":\"lendQuery\",\"updateBy\":\"SYSTEM\",\"useConfig\":true}";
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
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, RouteKey.LEND_QUERY);
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, RouteKey.LEND_QUERY);
        String requestStr = "{\"key\":\"11111\",\"content\":{\"loanOrderId\":\"1111\",\"xyUserId\":\"3123213\"},\"timestamp\":1686289592,\"sign\":\"416ca85bd22ac2a3c8ad7bf4acaf09ec\",\"referralKey\":\"LEXIANGJIE\",\"flowNo\":\"111111\"}";
        Request request = configConvert.convertorToRequest(requestStr, LendQueryRequest.class);
        System.out.println(JSON.toJSONString(request));
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, XYKD.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, RouteKey.LEND_QUERY);
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, RouteKey.LEND_QUERY);
        String resp = "{\"amount\":100000,\"annualFeeRate\":35.99000000,\"loanStatus\":\"PAY_OFF\",\"message\":\"已还清\",\"result\":\"S\",\"resultTime\":1685687389000,\"thirdOrderNo\":\"164587660038\",\"userId\":\"16402474\"}";
        Object o = configConvert.convertToDto(JSON.parseObject(resp, LendQueryResponse.class));
        System.out.println(JSON.toJSONString(o));
    }

}
