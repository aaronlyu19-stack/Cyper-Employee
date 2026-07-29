package cn.caijiajia.channelcore.openapi.convert.xykd;

import cn.caijiajia.channelcore.config.constants.ParamTypeEnum;
import cn.caijiajia.channelcore.config.constants.RouteKey;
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
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.*;
import cn.caijiajia.channelcore.config.service.validate.*;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.ParamsMapConfigWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.InterfaceConfig;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.ParamsMapConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.convert.xykd.RepaySubmitConvertServiceImpl;
import cn.caijiajia.channelcore.openapi.filedhandle.xykd.RepayFieldHandleServiceImpl;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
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
import static cn.caijiajia.channelcore.enums.ParamConfigChannel.XYKD;

/**
 * @author wuxiaoxing
 * @date 2023/5/31 14:00
 */
public class XykdRepaySubmitConvertorTest {

    @InjectMocks
    private ConfigConvert configConvert;
    @Spy
    private RepaySubmitConvertor repaySubmitConvertor;
    @Spy
    private RepaySubmitConvertServiceImpl repaySubmitConvertService;
    @Spy
    private RepayFieldHandleServiceImpl repayFieldHandleServiceImpl;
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
    private DateFieldHandleService dateFieldHandleService;
    @Spy
    private ValidateHandleService validateHandleService;
    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private ApiLendPurposeDictService apiLendPurposeDictService;
    @Mock
    private ICardBasicService cardBasicService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        Map<String, CommonConvertor> commonConvertorMap = Maps.newHashMap();
        commonConvertorMap.put(RouteKey.REPAY_SUBMIT, repaySubmitConvertor);
        ReflectionTestUtils.setField(configConvert, "commonConvertorMap", commonConvertorMap);

        Map<String, IConvertService> convertServiceMap = Maps.newHashMap();
        convertServiceMap.put(Joiner.on("_").join(XYKD.getChannel(), repaySubmitConvertService.scene()), repaySubmitConvertService);
        ReflectionTestUtils.setField(repaySubmitConvertor, "convertServiceMap", convertServiceMap);
        ReflectionTestUtils.setField(repaySubmitConvertor, "paramHandleService", paramHandleService);
        ReflectionTestUtils.setField(repaySubmitConvertor, "iConvertService", repaySubmitConvertService);

        Map<String, IFieldHandleDifferenceService> fieldHandleServiceMap = Maps.newHashMap();
        fieldHandleServiceMap.put(repayFieldHandleServiceImpl.channel() + "_" + repayFieldHandleServiceImpl.getHandleType(), repayFieldHandleServiceImpl);
        ReflectionTestUtils.setField(paramMapService, "fieldHandleServiceMap", fieldHandleServiceMap);

        ReflectionTestUtils.setField(lendFieldHandleService, "lendBasicService", lendBasicService);
        ReflectionTestUtils.setField(lendFieldHandleService, "apiLendPurposeDictService", apiLendPurposeDictService);
        ReflectionTestUtils.setField(bankFieldHandleService, "cardBasicService", cardBasicService);
        ReflectionTestUtils.setField(repayFieldHandleService, "configsUtil", configsUtil);

        ReflectionTestUtils.setField(validateHandleService, "serviceFetchCommon", serviceFetchCommon);

        List<IFieldHandleService> fieldHandleServiceList = Lists.newArrayList(amountFieldHandleService, repayFieldHandleService,
                bankFieldHandleService, lendFieldHandleService, dateFieldHandleService);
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
                .thenAnswer(e -> {
                    String param = "{\"amount\":100000,\"bankCardNo\":\"6212252303562781907\",\"channel\":\"YQG\",\"createdAt\":1685414782000,\"cuid\":\"16402474\",\"id\":2684,\"lendDate\":1685376000000,\"lentTime\":1685416695000,\"loanStatus\":\"LEND_SUCCESS\",\"message\":\"已放款\",\"orderNo\":\"AS202305301000014\",\"purpose\":\"1\",\"serial\":\"164587660038\",\"stage\":3,\"uid\":\"fb7993ad-caa3-4caa-bf5e-1124ef0ff53f\",\"updatedAt\":1685416695000}";
                    return JSON.parseObject(param, LendOrder.class);
                });

        Mockito.when(interfaceService.loadInterfaceConfig(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"createdAt\":1686914248000,\"id\":61,\"interfaceCode\":\"repaySubmit\",\"interfaceName\":\"还款提交\",\"interfaceType\":\"HTTP_IN\",\"methodField\":\"$.method\",\"methodValue\":\"repaySubmit\",\"serviceType\":\"repaySubmit\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1686914248000,\"useConfig\":true}";
                    return JSON.parseObject(str, InterfaceConfig.class);
                });

        Mockito.when(paramsMapConfigWrapMapper.queryByChannelAndInterfaceCodeAndParamType(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String paramType = e.getArgumentAt(2, String.class);
                    String str = "[{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"createdAt\":1686914249000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"bankCardId\",\"fieldName\":\"还款卡id\",\"fieldParent\":\"content\",\"id\":2270,\"innerFieldType\":\"String\",\"interfaceCode\":\"repaySubmit\",\"level\":1,\"outerFieldPath\":\"$.content.bankCardId\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1686914249000},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"createdAt\":1686914249000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"BANK\\\",\\\"method\\\":\\\"queryBankBySerial\\\",\\\"handleParam\\\":{\\\"channel\\\":\\\"XYKD\\\",\\\"serial\\\":\\\"$.content.bankCardId\\\",\\\"cuid\\\":\\\"$.content.xyUserId\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.BankFieldHandleVo\\\"}\",\"fieldHandleValue\":\"$.bankCode\",\"fieldKey\":\"bankCode\",\"fieldName\":\"银行机构号\",\"fieldParent\":\"content\",\"id\":2275,\"innerFieldPath\":\"$.bankCode\",\"innerFieldType\":\"String\",\"interfaceCode\":\"repaySubmit\",\"level\":1,\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1686914249000},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"createdAt\":1686914249000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"BANK\\\",\\\"method\\\":\\\"queryBankBySerial\\\",\\\"handleParam\\\":{\\\"channel\\\":\\\"XYKD\\\",\\\"serial\\\":\\\"$.content.bankCardId\\\",\\\"cuid\\\":\\\"$.content.xyUserId\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.BankFieldHandleVo\\\"}\",\"fieldHandleValue\":\"$.bankName\",\"fieldKey\":\"bankName\",\"fieldName\":\"银行名称\",\"fieldParent\":\"content\",\"id\":2276,\"innerFieldPath\":\"$.bankName\",\"innerFieldType\":\"String\",\"interfaceCode\":\"repaySubmit\",\"level\":1,\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1686914249000},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"createdAt\":1686914249000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"BANK\\\",\\\"method\\\":\\\"queryBankBySerial\\\",\\\"handleParam\\\":{\\\"channel\\\":\\\"XYKD\\\",\\\"serial\\\":\\\"$.content.bankCardId\\\",\\\"cuid\\\":\\\"$.content.xyUserId\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.BankFieldHandleVo\\\"}\",\"fieldHandleValue\":\"$.bankCardNo\",\"fieldKey\":\"bank_card\",\"fieldName\":\"银行卡号\",\"fieldParent\":\"content\",\"id\":2271,\"innerFieldPath\":\"$.cardNo\",\"innerFieldType\":\"String\",\"interfaceCode\":\"repaySubmit\",\"level\":1,\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1686914249000},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"createdAt\":1686914249000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"BANK\\\",\\\"method\\\":\\\"queryBankBySerial\\\",\\\"handleParam\\\":{\\\"channel\\\":\\\"XYKD\\\",\\\"serial\\\":\\\"$.content.bankCardId\\\",\\\"cuid\\\":\\\"$.content.xyUserId\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.BankFieldHandleVo\\\"}\",\"fieldHandleValue\":\"$.idNo\",\"fieldKey\":\"certificateNo\",\"fieldName\":\"身份证号码\",\"fieldParent\":\"content\",\"id\":2273,\"innerFieldPath\":\"$.certificateNo\",\"innerFieldType\":\"String\",\"interfaceCode\":\"repaySubmit\",\"level\":1,\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1686914249000},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"createdAt\":1686914249000,\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"content\",\"fieldName\":\"加密后的接口参数\",\"id\":2259,\"interfaceCode\":\"repaySubmit\",\"level\":0,\"outerFieldPath\":\"$.content\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1686914249000},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"createdAt\":1686914249000,\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"flowNo\",\"fieldName\":\"请求流水号\",\"id\":2262,\"interfaceCode\":\"repaySubmit\",\"level\":0,\"outerFieldPath\":\"$.flowNo\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1686914249000},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"createdAt\":1686914249000,\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"key\",\"fieldName\":\"加密后的密钥\",\"fieldParent\":\"data\",\"id\":2258,\"interfaceCode\":\"repaySubmit\",\"level\":0,\"outerFieldPath\":\"$.key\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1686914249000},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"createdAt\":1686914249000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"loanOrderId\",\"fieldName\":\"借款提现订单号\",\"fieldParent\":\"content\",\"id\":2264,\"innerFieldPath\":\"$.thirdOrderNo\",\"innerFieldType\":\"String\",\"interfaceCode\":\"repaySubmit\",\"level\":1,\"outerFieldPath\":\"$.content.loanOrderId\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1686914249000},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"createdAt\":1686914249000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"BANK\\\",\\\"method\\\":\\\"queryBankBySerial\\\",\\\"handleParam\\\":{\\\"channel\\\":\\\"XYKD\\\",\\\"serial\\\":\\\"$.content.bankCardId\\\",\\\"cuid\\\":\\\"$.content.xyUserId\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.BankFieldHandleVo\\\"}\",\"fieldHandleValue\":\"$.mobile\",\"fieldKey\":\"mobile\",\"fieldName\":\"手机号码\",\"fieldParent\":\"content\",\"id\":2272,\"innerFieldPath\":\"$.mobile\",\"innerFieldType\":\"String\",\"interfaceCode\":\"repaySubmit\",\"level\":1,\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1686914249000},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"createdAt\":1686914249000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"BANK\\\",\\\"method\\\":\\\"queryBankBySerial\\\",\\\"handleParam\\\":{\\\"channel\\\":\\\"XYKD\\\",\\\"serial\\\":\\\"$.content.bankCardId\\\",\\\"cuid\\\":\\\"$.content.xyUserId\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.BankFieldHandleVo\\\"}\",\"fieldHandleValue\":\"$.name\",\"fieldKey\":\"name\",\"fieldName\":\"姓名\",\"fieldParent\":\"content\",\"id\":2274,\"innerFieldPath\":\"$.userName\",\"innerFieldType\":\"String\",\"interfaceCode\":\"repaySubmit\",\"level\":1,\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1686914249000},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"createdAt\":1686914249000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"repayOrderId\",\"fieldName\":\"小赢还款订单号\",\"fieldParent\":\"content\",\"id\":2263,\"innerFieldPath\":\"$.repaymentId\",\"innerFieldType\":\"String\",\"interfaceCode\":\"repaySubmit\",\"level\":1,\"outerFieldPath\":\"$.content.repayOrderId\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1686914249000},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"createdAt\":1686914249000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"XYKD_REPAY\\\",\\\"method\\\":\\\"repayPeriodConvert\\\",\\\"handleParam\\\":{\\\"repayPeriod\\\":\\\"$.content.repayPeriod\\\",\\\"repayType\\\":\\\"$.content.repayType\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.RepayFieldHandleVo\\\"}\",\"fieldKey\":\"repayPeriod\",\"fieldName\":\"正常还款的还款期次\",\"fieldParent\":\"content\",\"id\":2269,\"innerFieldPath\":\"$.periodNos\",\"innerFieldType\":\"String\",\"interfaceCode\":\"repaySubmit\",\"level\":1,\"outerFieldPath\":\"$.content.repayPeriod\",\"outerFieldType\":\"Integer\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1686914249000},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"createdAt\":1686914249000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"repayType\",\"fieldName\":\"还款方式\",\"fieldParent\":\"content\",\"id\":2268,\"innerFieldType\":\"String\",\"interfaceCode\":\"repaySubmit\",\"level\":1,\"outerFieldPath\":\"$.content.repayType\",\"outerFieldType\":\"Integer\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1686914249000},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"createdAt\":1686914249000,\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"sign\",\"fieldName\":\"数据签名\",\"id\":2261,\"interfaceCode\":\"repaySubmit\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1686914249000},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"createdAt\":1686914249000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"smsCode\",\"fieldName\":\"还款短信验证码\",\"fieldParent\":\"content\",\"id\":2266,\"innerFieldPath\":\"$.verifyCode\",\"innerFieldType\":\"String\",\"interfaceCode\":\"repaySubmit\",\"level\":1,\"outerFieldPath\":\"$.content.smsCode\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1686914249000},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"createdAt\":1686914249000,\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"timestamp\",\"fieldName\":\"请求时间戳（秒）\",\"id\":2260,\"interfaceCode\":\"repaySubmit\",\"level\":0,\"outerFieldPath\":\"$.timestamp\",\"outerFieldType\":\"Integer\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1686914249000},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"createdAt\":1686914249000,\"fieldKey\":\"totalAmount\",\"fieldName\":\"总还款总额\",\"fieldParent\":\"content\",\"id\":2267,\"innerFieldType\":\"String\",\"interfaceCode\":\"repaySubmit\",\"level\":1,\"outerFieldPath\":\"$.content.totalAmount\",\"outerFieldType\":\"Long\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1686914249000},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"createdAt\":1686914249000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"xyUserId\",\"fieldName\":\"小赢用户标识\",\"fieldParent\":\"content\",\"id\":2265,\"innerFieldPath\":\"$.userId\",\"innerFieldType\":\"String\",\"interfaceCode\":\"repaySubmit\",\"level\":1,\"outerFieldPath\":\"$.content.xyUserId\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1686914249000}]";
                    if (ParamTypeEnum.RESPONSE.name().equals(paramType)) {
                        str = "[{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"createdAt\":1686914249000,\"fieldKey\":\"content\",\"fieldName\":\"加密后的返回数据\",\"id\":2278,\"interfaceCode\":\"repaySubmit\",\"level\":0,\"outerFieldPath\":\"$.content\",\"outerFieldType\":\"Object\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1686914249000},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"createdAt\":1686914249000,\"fieldKey\":\"data\",\"fieldName\":\"返回数据\",\"fieldParent\":\"content\",\"id\":2284,\"interfaceCode\":\"repaySubmit\",\"level\":1,\"outerFieldPath\":\"$.content.data\",\"outerFieldType\":\"Object\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1686914249000},{\"channel\":\"XYKD\",\"configValue\":\"0\",\"createBy\":\"SYSTEM\",\"createdAt\":1686914249000,\"fieldKey\":\"errCode\",\"fieldName\":\"错误码\",\"fieldParent\":\"content\",\"id\":2282,\"interfaceCode\":\"repaySubmit\",\"level\":1,\"outerFieldPath\":\"$.content.errCode\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1686914249000},{\"channel\":\"XYKD\",\"configValue\":\"ok\",\"createBy\":\"SYSTEM\",\"createdAt\":1686914249000,\"fieldKey\":\"errStr\",\"fieldName\":\"错误信息\",\"fieldParent\":\"content\",\"id\":2283,\"interfaceCode\":\"repaySubmit\",\"level\":1,\"outerFieldPath\":\"$.content.errStr\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1686914249000},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"createdAt\":1686914249000,\"fieldKey\":\"key\",\"fieldName\":\"加密后的密钥\",\"id\":2277,\"interfaceCode\":\"repaySubmit\",\"level\":0,\"outerFieldPath\":\"$.key\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1686914249000},{\"channel\":\"XYKD\",\"configValue\":\"LEXIANGJIE\",\"createBy\":\"SYSTEM\",\"createdAt\":1686914249000,\"fieldKey\":\"referralKey\",\"fieldName\":\"分配的产品id\",\"id\":2281,\"interfaceCode\":\"repaySubmit\",\"level\":0,\"outerFieldPath\":\"$.referralKey\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1686914249000},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"createdAt\":1686914249000,\"fieldKey\":\"repayNo\",\"fieldName\":\"合作方还款订单号\",\"fieldParent\":\"data\",\"id\":2285,\"interfaceCode\":\"repaySubmit\",\"level\":2,\"outerFieldPath\":\"$.content.data.repayNo\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1686914249000},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"createdAt\":1686914249000,\"fieldKey\":\"sign\",\"fieldName\":\"数据签名\",\"id\":2280,\"interfaceCode\":\"repaySubmit\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1686914249000},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"createdAt\":1686914249000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"DATE\\\",\\\"method\\\":\\\"date2SecondInteger\\\",\\\"handleParam\\\":{},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.DateFieldHandleVo\\\"}\",\"fieldKey\":\"timestamp\",\"fieldName\":\"请求时间戳（秒）\",\"id\":2279,\"interfaceCode\":\"repaySubmit\",\"level\":0,\"outerFieldPath\":\"$.timestamp\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1686914249000}]";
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

        Mockito.when(cardBasicService.queryByCuidAndChannelAndSerial(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String param = "{\"assetBank\":\"HTBANK\",\"bankCardNo\":\"6212252303562781907\",\"busType\":\"API_ASSET\",\"cardId\":\"ae91dd58-77d5-4b03-91e2-2306be801f0b\",\"cardType\":\"DEBIT\",\"channel\":\"YQG\",\"createdAt\":1685414634000,\"cuid\":\"16402474\",\"id\":2060,\"idNo\":\"420101198707167960\",\"mobile\":\"13333333333\",\"name\":\"毕益辰\",\"serial\":\"ec403a50-89cd-4ab4-b634-276b33aafd2d\",\"signNum\":1,\"signStatus\":\"Y\",\"transSerial\":\"d9f0b967-49f5-4477-aef1-7d1154ac812a\",\"uid\":\"fb7993ad-caa3-4caa-bf5e-1124ef0ff53f\",\"updatedAt\":1685414777000,\"verifySerial\":\"91727815-1e8a-4f35-8217-1fe43937272c\",\"verifyToken\":\"mock-trans-serial1685414634776\"}";
                    BindCard bindCard = JSON.parseObject(param, BindCard.class);
                    bindCard.setBankCode("ICBC");
                    bindCard.setBankName("工商银行");
                    return bindCard;
                });

    }

    @Test
    public void convertorToRequest() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, XYKD.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, RouteKey.REPAY_SUBMIT);
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, RouteKey.REPAY_SUBMIT);
        String requestStr = "{\"key\":\"11111\",\"content\":{\"loanOrderId\":\"1111\",\"xyUserId\":\"3123213\",\"repayOrderId\":\"1111\",\"smsCode\":\"1111\",\"totalAmount\":300000,\"repayType\":2,\"repayPeriod\":\"1,2,3\",\"bankCardId\":\"333333\"},\"timestamp\":1686289592,\"sign\":\"416ca85bd22ac2a3c8ad7bf4acaf09ec\",\"referralKey\":\"LEXIANGJIE\",\"flowNo\":\"111111\"}";
        Request request = configConvert.convertorToRequest(requestStr, RepaySubmitRequest.class);
        System.out.println(JSON.toJSONString(request));
    }

    @Test
    public void convertToDto() {
        RepaySubmitRequest repaySubmitRequest = JSON.parseObject("{\"bankCode\":\"ICBC\",\"bankName\":\"工商银行\",\"cardNo\":\"6212252303562781907\",\"certificateNo\":\"420101198707167960\",\"mobile\":\"13333333333\",\"periodNos\":\"all\",\"repayFrom\":\"MANUAL_REPAY\",\"repaymentId\":\"1111\",\"thirdOrderNo\":\"1111\",\"userId\":\"3123213\",\"userName\":\"毕益辰\",\"verifyCode\":\"1111\"}", RepaySubmitRequest.class);
        ReflectionTestUtils.setField(repaySubmitConvertor, "request", repaySubmitRequest);
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, XYKD.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, RouteKey.REPAY_SUBMIT);
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, RouteKey.REPAY_SUBMIT);
        String resp = "{\"result\":\"S\"}";
        Object o = configConvert.convertToDto(JSON.parseObject(resp, DefaultResponseBody.class));
        System.out.println(JSON.toJSONString(o));
    }

}