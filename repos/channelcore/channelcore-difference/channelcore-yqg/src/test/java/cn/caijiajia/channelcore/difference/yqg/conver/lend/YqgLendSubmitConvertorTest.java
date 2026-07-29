package cn.caijiajia.channelcore.difference.yqg.conver.lend;

import cn.caijiajia.channelcore.config.constants.ParamTypeEnum;
import cn.caijiajia.channelcore.config.conver.CommonConvertor;
import cn.caijiajia.channelcore.config.conver.ConfigConvert;
import cn.caijiajia.channelcore.config.conver.lend.LendSubmitConvertor;
import cn.caijiajia.channelcore.config.service.InterfaceService;
import cn.caijiajia.channelcore.config.service.ParamsMapService;
import cn.caijiajia.channelcore.config.service.ServiceFetchCommon;
import cn.caijiajia.channelcore.config.service.ValidateHandleService;
import cn.caijiajia.channelcore.config.service.convert.ParamHandleService;
import cn.caijiajia.channelcore.config.service.convert.ParamMapServiceImpl;
import cn.caijiajia.channelcore.config.service.handle.*;
import cn.caijiajia.channelcore.config.service.validate.*;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.ParamsMapConfigWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.InterfaceConfig;
import cn.caijiajia.channelcore.dal.mybatis.model.ParamsMapConfig;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgMethods;
import cn.caijiajia.channelcore.difference.yqg.service.lend.YqgLendSubmitConvertServiceImpl;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.RepayConfig;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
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
import static cn.caijiajia.channelcore.enums.ParamConfigChannel.YQG;

/**
 * @author wuxiaoxing
 * @date 2023/5/24 11:18
 */

public class YqgLendSubmitConvertorTest {

    @InjectMocks
    private ConfigConvert configConvert;
    @Spy
    private ParamHandleService paramHandleService;
    @Mock
    private InterfaceService interfaceService;
    @Spy
    private ParamsMapService paramsMapService;
    @Mock
    private ConfigsUtil configsUtil;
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
    private RepayFieldHandleService repayFieldHandleService;
    @Spy
    private BankFieldHandleService bankFieldHandleService;
    @Spy
    private LendFieldHandleService lendFieldHandleService;
    @Spy
    private LendSubmitConvertor lendSubmitConvertor;
    @Mock
    private ICardBasicService cardBasicService;
    @Mock
    private ApiLendPurposeDictService apiLendPurposeDictService;
    @Spy
    private YqgLendSubmitConvertServiceImpl yqgLendSubmitConvertService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        Map<String, CommonConvertor> commonConvertorMap = Maps.newHashMap();
        commonConvertorMap.put(YqgMethods.LOAN_CONFIRM.getRouteKey(), lendSubmitConvertor);
        ReflectionTestUtils.setField(configConvert, "commonConvertorMap", commonConvertorMap);

        ReflectionTestUtils.setField(paramHandleService, "paramsMapService", paramsMapService);
        ReflectionTestUtils.setField(paramHandleService, "interfaceService", interfaceService);
        ReflectionTestUtils.setField(paramHandleService, "paramMapService", paramMapService);

        ReflectionTestUtils.setField(paramsMapService, "serviceFetchCommon", serviceFetchCommon);
        ReflectionTestUtils.setField(paramsMapService, "configsUtil", configsUtil);
        ReflectionTestUtils.setField(paramsMapService, "paramsMapConfigWrapMapper", paramsMapConfigWrapMapper);

        List<IFieldHandleService> fieldHandleServiceList = Lists.newArrayList(amountFieldHandleService, repayFieldHandleService,
                bankFieldHandleService, lendFieldHandleService);
        ReflectionTestUtils.setField(serviceFetchCommon, "fieldHandleServiceList", fieldHandleServiceList);

        List<IValidateService> validateServiceList = Lists.newArrayList(rangeValidateService, notEmptyValidateService,
                enumValidateService, notNullValidateService);
        ReflectionTestUtils.setField(serviceFetchCommon, "validateServiceList", validateServiceList);

        ReflectionTestUtils.setField(paramMapService, "validateHandleService", validateHandleService);
        ReflectionTestUtils.setField(paramMapService, "serviceFetchCommon", serviceFetchCommon);

        ReflectionTestUtils.setField(bankFieldHandleService, "cardBasicService", cardBasicService);
        ReflectionTestUtils.setField(lendFieldHandleService, "apiLendPurposeDictService", apiLendPurposeDictService);

        ReflectionTestUtils.setField(repayFieldHandleService, "configsUtil", configsUtil);

        ReflectionTestUtils.setField(validateHandleService, "serviceFetchCommon", serviceFetchCommon);

        ReflectionTestUtils.setField(lendSubmitConvertor, "paramHandleService", paramHandleService);
        ReflectionTestUtils.setField(lendSubmitConvertor, "iConvertService", yqgLendSubmitConvertService);
        LendSubmitRequest lendSubmitRequest = LendSubmitRequest.builder().thirdOrderNo("11111").build();
        ReflectionTestUtils.setField(lendSubmitConvertor, "request", lendSubmitRequest);

        Mockito.when(interfaceService.loadInterfaceConfig(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"channel\":\"YQG\",\"createAt\":1684832667000,\"createBy\":\"SYSTEM\",\"id\":11,\"interfaceCode\":\"lendTrial\",\"interfaceName\":\"借款试算\",\"interfaceType\":\"HTTP_IN\",\"methodField\":\"\",\"methodValue\":\"/yqg/api/v2/loan/trial\",\"serviceType\":\"lendTrial\",\"updateAt\":1684832792000,\"updateBy\":\"SYSTEM\",\"useConfig\":true}";
                    return JSON.parseObject(str, InterfaceConfig.class);
                });

        Mockito.when(paramsMapConfigWrapMapper.queryByChannelAndInterfaceCodeAndParamType(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String paramType = e.getArgumentAt(2, String.class);
                    String str = "[{\"channel\":\"YQG\",\"createAt\":1685006003000,\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{},\\\"RANGE\\\":{\\\"min\\\":500}}\",\"fieldKey\":\"amount\",\"fieldName\":\"选择金额\",\"fieldParent\":\"data\",\"id\":912,\"innerFieldPath\":\"$.amount\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"lendSubmit\",\"level\":1,\"outerFieldPath\":\"$.data.amount\",\"outerFieldType\":\"Double\",\"paramType\":\"REQUEST\",\"updateAt\":1685006003000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685006003000,\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"bank_card\",\"fieldName\":\"银行卡号\",\"fieldParent\":\"data\",\"id\":917,\"innerFieldPath\":\"$.bankCard\",\"innerFieldType\":\"String\",\"interfaceCode\":\"lendSubmit\",\"level\":1,\"outerFieldPath\":\"$.data.bank_card\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateAt\":1685006003000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685006003000,\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"BANK\\\",\\\"method\\\":\\\"queryByCuidAndChannelAndCardNo\\\",\\\"handleParam\\\":{\\\"channel\\\":\\\"YQG\\\",\\\"cardNo\\\":\\\"$.data.bank_card\\\",\\\"cuid\\\":\\\"$.data.credit_no\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.BankFieldHandleVo\\\"}\",\"fieldHandleValue\":\"$.idNo\",\"fieldKey\":\"certificateNo\",\"fieldName\":\"身份证号码\",\"fieldParent\":\"data\",\"id\":921,\"innerFieldPath\":\"$.certificateNo\",\"innerFieldType\":\"String\",\"interfaceCode\":\"lendSubmit\",\"level\":1,\"paramType\":\"REQUEST\",\"updateAt\":1685006003000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685006003000,\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"credit_no\",\"fieldName\":\"授信编号\",\"fieldParent\":\"data\",\"id\":910,\"innerFieldPath\":\"$.userId\",\"innerFieldType\":\"String\",\"interfaceCode\":\"lendSubmit\",\"level\":1,\"outerFieldPath\":\"$.data.credit_no\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateAt\":1685006003000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685006003000,\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"data\",\"fieldName\":\"请求体\",\"id\":909,\"interfaceCode\":\"lendSubmit\",\"level\":0,\"outerFieldPath\":\"$.data\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateAt\":1685006003000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685006003000,\"createBy\":\"SYSTEM\",\"fieldKey\":\"extra_info\",\"fieldName\":\"额外信息\",\"fieldParent\":\"data\",\"id\":914,\"interfaceCode\":\"lendSubmit\",\"level\":1,\"outerFieldPath\":\"$.data.extra_info\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateAt\":1685006003000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685006003000,\"createBy\":\"SYSTEM\",\"fieldKey\":\"industry\",\"fieldName\":\"行业\",\"fieldParent\":\"data\",\"id\":916,\"interfaceCode\":\"lendSubmit\",\"level\":1,\"outerFieldPath\":\"$.data.industry\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateAt\":1685006003000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685006003000,\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"LEND\\\",\\\"method\\\":\\\"apiLendPurpose\\\",\\\"handleParam\\\":{\\\"channel\\\":\\\"YQG\\\",\\\"loanPurpose\\\":\\\"$.data.loan_use\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.LendFieldHandleVo\\\"}\",\"fieldKey\":\"loanPurpose\",\"fieldName\":\"借款用途\",\"fieldParent\":\"data\",\"id\":915,\"innerFieldPath\":\"$.loanPurpose\",\"innerFieldType\":\"String\",\"interfaceCode\":\"lendSubmit\",\"level\":1,\"outerFieldPath\":\"$.data.loan_use\",\"outerFieldType\":\"Integer\",\"paramType\":\"REQUEST\",\"updateAt\":1685006003000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685006003000,\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"BANK\\\",\\\"method\\\":\\\"queryByCuidAndChannelAndCardNo\\\",\\\"handleParam\\\":{\\\"channel\\\":\\\"YQG\\\",\\\"cardNo\\\":\\\"$.data.bank_card\\\",\\\"cuid\\\":\\\"$.data.credit_no\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.BankFieldHandleVo\\\"}\",\"fieldHandleValue\":\"$.mobile\",\"fieldKey\":\"mobile\",\"fieldName\":\"手机号码\",\"fieldParent\":\"data\",\"id\":920,\"innerFieldPath\":\"$.mobile\",\"innerFieldType\":\"String\",\"interfaceCode\":\"lendSubmit\",\"level\":1,\"paramType\":\"REQUEST\",\"updateAt\":1685006003000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685006003000,\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"BANK\\\",\\\"method\\\":\\\"queryByCuidAndChannelAndCardNo\\\",\\\"handleParam\\\":{\\\"channel\\\":\\\"YQG\\\",\\\"cardNo\\\":\\\"$.data.bank_card\\\",\\\"cuid\\\":\\\"$.data.credit_no\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.BankFieldHandleVo\\\"}\",\"fieldHandleValue\":\"$.name\",\"fieldKey\":\"name\",\"fieldName\":\"姓名\",\"fieldParent\":\"data\",\"id\":922,\"innerFieldPath\":\"$.name\",\"innerFieldType\":\"String\",\"interfaceCode\":\"lendSubmit\",\"level\":1,\"paramType\":\"REQUEST\",\"updateAt\":1685006003000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685006003000,\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"order_no\",\"fieldName\":\"订单编号\",\"fieldParent\":\"data\",\"id\":911,\"innerFieldPath\":\"$.thirdOrderNo\",\"innerFieldType\":\"String\",\"interfaceCode\":\"lendSubmit\",\"level\":1,\"outerFieldPath\":\"$.data.order_no\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateAt\":1685006003000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685006003000,\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"period\",\"fieldName\":\"选择期限\",\"fieldParent\":\"data\",\"id\":913,\"innerFieldPath\":\"$.stage\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"lendSubmit\",\"level\":1,\"outerFieldPath\":\"$.data.period\",\"outerFieldType\":\"Integer\",\"paramType\":\"REQUEST\",\"updateAt\":1685006003000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685006003000,\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"sign\",\"fieldName\":\"签名\",\"id\":908,\"interfaceCode\":\"lendSubmit\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateAt\":1685006003000,\"updateBy\":\"SYSTEM\"}]";
                    if (ParamTypeEnum.RESPONSE.name().equals(paramType)) {
                        str = "[{\"channel\":\"YQG\",\"createAt\":1685006003000,\"createBy\":\"SYSTEM\",\"fieldKey\":\"agency_order_no\",\"fieldName\":\"机构订单编号\",\"id\":918,\"interfaceCode\":\"lendSubmit\",\"level\":0,\"outerFieldPath\":\"$.agency_orde\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateAt\":1685006003000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685006003000,\"createBy\":\"SYSTEM\",\"fieldKey\":\"code_verify_no\",\"fieldName\":\"验证码校验编号\",\"id\":919,\"interfaceCode\":\"lendSubmit\",\"level\":0,\"outerFieldPath\":\"$.code_verify_no\",\"outerFieldType\":\"string\",\"paramType\":\"RESPONSE\",\"updateAt\":1685006003000,\"updateBy\":\"SYSTEM\"}]";
                    }
                    return JSON.parseArray(str, ParamsMapConfig.class);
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
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, YQG.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, YqgMethods.LOAN_CONFIRM.getMethod());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, YqgMethods.LOAN_CONFIRM.getRouteKey());
        String requestStr = "{\"data\":{\"order_no\":\"164587660037\",\"amount\":1000.00,\"period\":3,\"bank_card\":\"6212252303562781905\",\"credit_no\":\"212323414221\",\"industry\":\"住宿和餐饮业\",\"loan_use\":1},\"method\":\"/yqg/api/v2/loan/confirm\",\"profile\":\"111\"}";
        Request request = configConvert.convertorToRequest(requestStr, LendSubmitRequest.class);
        System.out.println(JSON.toJSONString(request));
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, YQG.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, YqgMethods.LOAN_CONFIRM.getMethod());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, YqgMethods.LOAN_CONFIRM.getRouteKey());
        HttpReqContextLocal.getArgs().put("seqNo", "11111111");
        String resp = "{\"result\":\"S\"}";
        Object o = configConvert.convertToDto(JSON.parseObject(resp, DefaultResponseBody.class));
        System.out.println(JSON.toJSONString(o));

    }

    @Test
    public void exceptionConvert() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, YQG.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, YqgMethods.LOAN_CONFIRM.getMethod());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, YqgMethods.LOAN_CONFIRM.getRouteKey());
        Object o = configConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.BIND_CARD_NEED_SIGN.getCode(), ChannelBusinessErrorEnum.BIND_CARD_NEED_SIGN.getMsg()));
        System.out.println(JSON.toJSONString(o));
    }
}