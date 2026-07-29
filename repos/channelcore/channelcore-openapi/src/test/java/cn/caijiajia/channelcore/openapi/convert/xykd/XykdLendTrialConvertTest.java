package cn.caijiajia.channelcore.openapi.convert.xykd;

import cn.caijiajia.channelcore.config.constants.ParamTypeEnum;
import cn.caijiajia.channelcore.config.conver.CommonConvertor;
import cn.caijiajia.channelcore.config.conver.ConfigConvert;
import cn.caijiajia.channelcore.config.conver.lend.LendTrialConvertor;
import cn.caijiajia.channelcore.config.service.InterfaceService;
import cn.caijiajia.channelcore.config.service.ParamsMapService;
import cn.caijiajia.channelcore.config.service.ServiceFetchCommon;
import cn.caijiajia.channelcore.config.service.ValidateHandleService;
import cn.caijiajia.channelcore.config.service.convert.ParamHandleService;
import cn.caijiajia.channelcore.config.service.convert.ParamMapServiceImpl;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.AmountFieldHandleService;
import cn.caijiajia.channelcore.config.service.handle.DateFieldHandleService;
import cn.caijiajia.channelcore.config.service.handle.IFieldHandleService;
import cn.caijiajia.channelcore.config.service.handle.RepayFieldHandleService;
import cn.caijiajia.channelcore.config.service.validate.*;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.InterfaceConfigWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.ParamsMapConfigWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.InterfaceConfig;
import cn.caijiajia.channelcore.dal.mybatis.model.ParamsMapConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.RepayConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.filedhandle.xykd.LendFieldHandleServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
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
public class XykdLendTrialConvertTest {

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
    private LendTrialConvertor lendTrialConvertor;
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
    private LendFieldHandleServiceImpl lendFieldHandleService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        Map<String, CommonConvertor> commonConvertorMap = Maps.newHashMap();
        commonConvertorMap.put("lendTrial",lendTrialConvertor);
        ReflectionTestUtils.setField(configConvert, "commonConvertorMap", commonConvertorMap);

        ReflectionTestUtils.setField(interfaceService, "interfaceConfigWrapMapper", interfaceConfigWrapMapper);
        ReflectionTestUtils.setField(interfaceService, "configsUtil", configsUtil);

        ReflectionTestUtils.setField(lendTrialConvertor, "paramHandleService", paramHandleService);
        Map<String, IConvertService> convertServiceMap = Maps.newHashMap();
        ReflectionTestUtils.setField(lendTrialConvertor, "convertServiceMap", convertServiceMap);

        ReflectionTestUtils.setField(paramHandleService, "paramsMapService", paramsMapService);
        ReflectionTestUtils.setField(paramHandleService, "interfaceService", interfaceService);
        ReflectionTestUtils.setField(paramHandleService, "paramMapService", paramMapService);

        ReflectionTestUtils.setField(paramsMapService, "configsUtil", configsUtil);
        ReflectionTestUtils.setField(paramsMapService, "paramsMapConfigWrapMapper", paramsMapConfigWrapMapper);
        ReflectionTestUtils.setField(paramsMapService, "serviceFetchCommon", serviceFetchCommon);

        ReflectionTestUtils.setField(paramMapService, "validateHandleService", validateHandleService);
        ReflectionTestUtils.setField(paramMapService, "serviceFetchCommon", serviceFetchCommon);
        Map<String, IFieldHandleDifferenceService> fieldHandleServiceMap = Maps.newHashMap();
        fieldHandleServiceMap.put(lendFieldHandleService.channel()+"_"+lendFieldHandleService.getHandleType(),lendFieldHandleService);
        ReflectionTestUtils.setField(paramMapService, "fieldHandleServiceMap", fieldHandleServiceMap);

        ReflectionTestUtils.setField(validateHandleService, "serviceFetchCommon", serviceFetchCommon);

        List<IValidateService> validateServiceList= Lists.newArrayList(rangeValidateService,notEmptyValidateService,
                enumValidateService,notNullValidateService);
        ReflectionTestUtils.setField(serviceFetchCommon, "validateServiceList", validateServiceList);

        List<IFieldHandleService> fieldHandleServiceList = Lists.newArrayList(amountFieldHandleService,repayFieldHandleService,
                dateFieldHandleService);
        ReflectionTestUtils.setField(serviceFetchCommon, "fieldHandleServiceList", fieldHandleServiceList);

        ReflectionTestUtils.setField(repayFieldHandleService, "configsUtil", configsUtil);

        Mockito.when(paramsMapConfigWrapMapper.queryByChannelAndInterfaceCodeAndParamType(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String paramType = e.getArgumentAt(2, String.class);
                    String str = "[{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"applyNo\",\"fieldName\":\"授信订单号\",\"fieldParent\":\"content\",\"id\":2007,\"interfaceCode\":\"lendTrial\",\"level\":1,\"outerFieldPath\":\"$.content.applyNo\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"content\",\"fieldName\":\"加密后的接口参数\",\"id\":2003,\"interfaceCode\":\"lendTrial\",\"level\":0,\"outerFieldPath\":\"$.content\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"flowNo\",\"fieldName\":\"请求流水号\",\"id\":2006,\"interfaceCode\":\"lendTrial\",\"level\":0,\"outerFieldPath\":\"$.flowNo\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"key\",\"fieldName\":\"加密后的密钥\",\"id\":2002,\"interfaceCode\":\"lendTrial\",\"level\":0,\"outerFieldPath\":\"$.key\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"loanAmount\",\"fieldName\":\"借款金额\",\"fieldParent\":\"content\",\"id\":2009,\"innerFieldPath\":\"$.amount\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"lendTrial\",\"level\":1,\"outerFieldPath\":\"$.content.loanAmount\",\"outerFieldType\":\"Long\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"loanPeriod\",\"fieldName\":\"借款期数\",\"fieldParent\":\"content\",\"id\":2010,\"innerFieldPath\":\"$.stage\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"lendTrial\",\"level\":1,\"outerFieldPath\":\"$.content.loanPeriod\",\"outerFieldType\":\"Integer\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"referralKey\",\"fieldName\":\"分配的产品id\",\"id\":2001,\"interfaceCode\":\"lendTrial\",\"level\":0,\"outerFieldPath\":\"$.referralKey\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"sign\",\"fieldName\":\"数据签名\",\"id\":2005,\"interfaceCode\":\"lendTrial\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"timestamp\",\"fieldName\":\"请求时间戳（秒）\",\"id\":2004,\"interfaceCode\":\"lendTrial\",\"level\":0,\"outerFieldPath\":\"$.timestamp\",\"outerFieldType\":\"Integer\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"xyUserId\",\"fieldName\":\"小赢用户标识\",\"fieldParent\":\"content\",\"id\":2008,\"innerFieldPath\":\"$.userId\",\"innerFieldType\":\"String\",\"interfaceCode\":\"lendTrial\",\"level\":1,\"outerFieldPath\":\"$.content.xyUserId\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\"}]";
                    if(ParamTypeEnum.RESPONSE.name().equals(paramType)){
                        str = "[{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"content\",\"fieldName\":\"加密后的返回数据\",\"id\":2012,\"interfaceCode\":\"lendTrial\",\"level\":0,\"outerFieldPath\":\"$.content\",\"outerFieldType\":\"Object\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"data\",\"fieldName\":\"返回数据\",\"fieldParent\":\"content\",\"id\":2018,\"interfaceCode\":\"lendTrial\",\"level\":1,\"outerFieldPath\":\"$.content.data\",\"outerFieldType\":\"Object\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"configValue\":\"0\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"errCode\",\"fieldName\":\"错误码\",\"fieldParent\":\"content\",\"id\":2016,\"interfaceCode\":\"lendTrial\",\"level\":1,\"outerFieldPath\":\"$.content.errCode\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"configValue\":\"ok\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"errStr\",\"fieldName\":\"错误信息\",\"fieldParent\":\"content\",\"id\":2017,\"interfaceCode\":\"lendTrial\",\"level\":1,\"outerFieldPath\":\"$.content.errStr\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"key\",\"fieldName\":\"加密后的密钥\",\"id\":2011,\"interfaceCode\":\"lendTrial\",\"level\":0,\"outerFieldPath\":\"$.key\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"period\",\"fieldName\":\"期数\",\"fieldParent\":\"repayPlanItems\",\"id\":2024,\"innerFieldPath\":\"$.periodNo\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"lendTrial\",\"level\":3,\"outerFieldPath\":\"$.period\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"planRepayAmount\",\"fieldName\":\"本期应还款总额\",\"fieldParent\":\"repayPlanItems\",\"id\":2026,\"innerFieldPath\":\"$.amount\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"lendTrial\",\"level\":3,\"outerFieldPath\":\"$.planRepayAmount\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"planRepayInterest\",\"fieldName\":\"本期应还息费\",\"fieldParent\":\"repayPlanItems\",\"id\":2028,\"innerFieldPath\":\"$.fee\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"lendTrial\",\"level\":3,\"outerFieldPath\":\"$.planRepayInterest\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"planRepayOtherFeeTotal\",\"fieldName\":\"本期应还其他费用\",\"fieldParent\":\"repayPlanItems\",\"id\":2029,\"innerFieldPath\":\"$.warrantyFee\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"lendTrial\",\"level\":3,\"outerFieldPath\":\"$.planRepayOtherFeeTotal\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"planRepayPrincipal\",\"fieldName\":\"本期应还本金金额\",\"fieldParent\":\"repayPlanItems\",\"id\":2027,\"innerFieldPath\":\"$.principal\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"lendTrial\",\"level\":3,\"outerFieldPath\":\"$.planRepayPrincipal\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"configValue\":\"LEXIANGJIE\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"referralKey\",\"fieldName\":\"分配的产品id\",\"id\":2015,\"interfaceCode\":\"lendTrial\",\"level\":0,\"outerFieldPath\":\"$.referralKey\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"DATE\\\",\\\"method\\\":\\\"long2Str\\\",\\\"handleParam\\\":{\\\"longDate\\\":\\\"$.dueTime\\\",\\\"format\\\":\\\"yyyyMMdd\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.DateFieldHandleVo\\\"}\",\"fieldKey\":\"repayDate\",\"fieldName\":\"本期应还款日期\",\"fieldParent\":\"repayPlanItems\",\"id\":2025,\"interfaceCode\":\"lendTrial\",\"level\":3,\"outerFieldPath\":\"$.repayDate\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"repayPlanItems\",\"fieldName\":\"还款计划列表\",\"fieldParent\":\"data\",\"id\":2023,\"innerFieldPath\":\"$.repayPlans\",\"innerFieldType\":\"List<Object>\",\"interfaceCode\":\"lendTrial\",\"level\":2,\"outerFieldPath\":\"$.content.data.repayPlanItems\",\"outerFieldType\":\"List<Object>\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"shouldRepayAmount\",\"fieldName\":\"应还总额\",\"fieldParent\":\"data\",\"id\":2019,\"innerFieldPath\":\"$.repayAmount\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"lendTrial\",\"level\":2,\"outerFieldPath\":\"$.content.data.shouldRepayAmount\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"shouldRepayInterest\",\"fieldName\":\"应还利息总额\",\"fieldParent\":\"data\",\"id\":2021,\"innerFieldPath\":\"$.fee\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"lendTrial\",\"level\":2,\"outerFieldPath\":\"$.content.data.shouldRepayInterest\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"shouldRepayOtherFee\",\"fieldName\":\"应还其他费用总额\",\"fieldParent\":\"data\",\"id\":2022,\"innerFieldPath\":\"$.warrantyFee\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"lendTrial\",\"level\":2,\"outerFieldPath\":\"$.content.data.shouldRepayOtherFee\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"shouldRepayPrincipal\",\"fieldName\":\"应还本金总额\",\"fieldParent\":\"data\",\"id\":2020,\"innerFieldPath\":\"$.principal\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"lendTrial\",\"level\":2,\"outerFieldPath\":\"$.content.data.shouldRepayPrin\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldKey\":\"sign\",\"fieldName\":\"数据签名\",\"id\":2014,\"interfaceCode\":\"lendTrial\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"},{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"DATE\\\",\\\"method\\\":\\\"date2SecondInteger\\\",\\\"handleParam\\\":{},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.DateFieldHandleVo\\\"}\",\"fieldKey\":\"timestamp\",\"fieldName\":\"请求时间戳（秒）\",\"id\":2013,\"interfaceCode\":\"lendTrial\",\"level\":0,\"outerFieldPath\":\"$.timestamp\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\"}]";
                    }
                    return JSON.parseArray(str, ParamsMapConfig.class);
                });

        Mockito.when(interfaceConfigWrapMapper.queryByChannelAndInterfaceTypeAndMethodValue(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"channel\":\"XYKD\",\"createBy\":\"SYSTEM\",\"id\":54,\"interfaceCode\":\"lendTrial\",\"interfaceName\":\"借款试算\",\"interfaceType\":\"HTTP_IN\",\"methodField\":\"$.method\",\"methodValue\":\"lendTrial\",\"serviceType\":\"lendTrial\",\"updateBy\":\"SYSTEM\",\"useConfig\":true}";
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
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME,XYKD.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD,"lendTrial");
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID,"lendTrial");
        String requestStr = "{\"key\":\"11111\",\"content\":{\"applyNo\":\"1111\",\"xyUserId\":\"3123213\",\"loanAmount\":5000000,\"loanPeriod\":12},\"timestamp\":1686289592,\"sign\":\"416ca85bd22ac2a3c8ad7bf4acaf09ec\",\"referralKey\":\"LEXIANGJIE\",\"flowNo\":\"111111\"}";
        Request request = configConvert.convertorToRequest(requestStr, LendTrialRequest.class);
        System.out.println(JSON.toJSONString(request));
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME,XYKD.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD,"lendTrial");
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID,"lendTrial");
        LendTrialResponse lendTrialResponse = JSON.parseObject("{\"actualAmount\":100000,\"assetBank\":\"HTBANK\",\"bank\":\"HTBANK\",\"bankAreas\":[\"福建省/厦门市\",\"福建省/福州市\",\"福建市/泉州市\",\"福建其他城市\",\"以上都不是\"],\"customerIRR\":35.99000,\"fee\":1102,\"principal\":100000,\"rateDesc\":\"您的核批月利率为2.02%，每月等额本息还款。\",\"remark\":\"本金1000.0元，利息11.02元\",\"repayAmount\":106057,\"repayPlans\":[{\"amount\":35352,\"dueTime\":1687968000000,\"fee\":550,\"periodNo\":1,\"principal\":33151,\"warrantyFee\":1651},{\"amount\":35352,\"dueTime\":1690646400000,\"fee\":368,\"periodNo\":2,\"principal\":33333,\"warrantyFee\":1651},{\"amount\":35353,\"dueTime\":1693324800000,\"fee\":184,\"periodNo\":3,\"principal\":33516,\"warrantyFee\":1653}],\"requestNo\":\"e30fff54b2dc42bcb76d769c0ce9e389\",\"result\":\"S\",\"userId\":\"16402474\",\"warrantyFee\":4955}", LendTrialResponse.class);
        Object o = configConvert.convertToDto(lendTrialResponse);
        System.out.println(JSON.toJSONString(o));

    }

}
