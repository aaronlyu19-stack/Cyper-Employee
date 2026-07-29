package cn.caijiajia.channelcore.openapi.convert.dxm.card;

import cn.caijiajia.channelcore.config.constants.ParamTypeEnum;
import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.conver.CommonConvertor;
import cn.caijiajia.channelcore.config.conver.ConfigConvert;
import cn.caijiajia.channelcore.config.conver.card.QueryBankConvertor;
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
import cn.caijiajia.channelcore.dal.mybatis.model.InterfaceConfig;
import cn.caijiajia.channelcore.dal.mybatis.model.ParamsMapConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.RepayConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryBankRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryBankResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.filedhandle.dxm.DxmAccessFieldHandleServiceImpl;
import cn.caijiajia.channelcore.openapi.filedhandle.dxm.DxmQueryCardFieldHandleServiceImpl;
import cn.caijiajia.channelcore.openapi.filedhandle.dxm.DxmSceneAgreeFieldHandleServiceImpl;
import cn.caijiajia.channelcore.openapi.filedhandle.xykd.LendFieldHandleServiceImpl;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.user.impl.UserServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.dict.ApiLendPurposeDictService;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;

import static cn.caijiajia.channelcore.config.constants.Constants.BIZ_REQUEST_METHOD;
import static cn.caijiajia.channelcore.config.constants.Constants.BIZ_REQUEST_SERVICE_ID;
import static cn.caijiajia.channelcore.enums.ParamConfigChannel.DXM;

/**
 * @author wuxiaoxing
 * @date 2023/6/14 10:18
 */
@Ignore
public class DxmQueryBankConvertTest {

    @InjectMocks
    private ConfigConvert configConvert;
    @Spy
    private QueryBankConvertor queryBankConvertor;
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
    private DxmAccessFieldHandleServiceImpl dxmAccessFieldHandleService;
    @Mock
    private UserServiceImpl userService;
    @Mock
    private LendBasicServiceImpl lendBasicService;
    @Spy
    private DxmSceneAgreeFieldHandleServiceImpl dxmSceneAgreeFieldHandleService;
    @Spy
    private DxmQueryCardFieldHandleServiceImpl dxmQueryCardFieldHandleService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        Map<String, CommonConvertor> commonConvertorMap = Maps.newHashMap();
        commonConvertorMap.put(RouteKey.QUERY_BANK, queryBankConvertor);
        ReflectionTestUtils.setField(configConvert, "commonConvertorMap", commonConvertorMap);
        ReflectionTestUtils.setField(queryBankConvertor, "paramHandleService", paramHandleService);
        Map<String, IConvertService> convertServiceMap = Maps.newHashMap();
        ReflectionTestUtils.setField(queryBankConvertor, "convertServiceMap", convertServiceMap);

        ReflectionTestUtils.setField(interfaceService, "interfaceConfigWrapMapper", interfaceConfigWrapMapper);
        ReflectionTestUtils.setField(interfaceService, "configsUtil", configsUtil);

        ReflectionTestUtils.setField(paramHandleService, "paramsMapService", paramsMapService);
        ReflectionTestUtils.setField(paramHandleService, "interfaceService", interfaceService);
        ReflectionTestUtils.setField(paramHandleService, "paramMapService", paramMapService);

        ReflectionTestUtils.setField(paramsMapService, "configsUtil", configsUtil);
        ReflectionTestUtils.setField(paramsMapService, "paramsMapConfigWrapMapper", paramsMapConfigWrapMapper);
        ReflectionTestUtils.setField(paramsMapService, "serviceFetchCommon", serviceFetchCommon);

        ReflectionTestUtils.setField(paramMapService, "validateHandleService", validateHandleService);
        ReflectionTestUtils.setField(paramMapService, "serviceFetchCommon", serviceFetchCommon);

        Map<String, IFieldHandleDifferenceService> fieldHandleServiceMap = Maps.newHashMap();
        fieldHandleServiceMap.put(dxmAccessFieldHandleService.channel() + "_" + dxmAccessFieldHandleService.getHandleType(), dxmAccessFieldHandleService);
        fieldHandleServiceMap.put(dxmSceneAgreeFieldHandleService.channel() + "_" + dxmSceneAgreeFieldHandleService.getHandleType(), dxmSceneAgreeFieldHandleService);
        fieldHandleServiceMap.put(dxmQueryCardFieldHandleService.channel() + "_" + dxmQueryCardFieldHandleService.getHandleType(), dxmQueryCardFieldHandleService);
        ReflectionTestUtils.setField(paramMapService, "fieldHandleServiceMap", fieldHandleServiceMap);

        ReflectionTestUtils.setField(dxmSceneAgreeFieldHandleService, "configsUtil", configsUtil);

        ReflectionTestUtils.setField(validateHandleService, "serviceFetchCommon", serviceFetchCommon);

        List<IValidateService> validateServiceList = Lists.newArrayList(rangeValidateService, notEmptyValidateService,
                enumValidateService, notNullValidateService);
        ReflectionTestUtils.setField(serviceFetchCommon, "validateServiceList", validateServiceList);

        List<IFieldHandleService> fieldHandleServiceList = Lists.newArrayList(amountFieldHandleService, repayFieldHandleService,
                dateFieldHandleService, bankFieldHandleService, lendFieldHandleService);
        ReflectionTestUtils.setField(serviceFetchCommon, "fieldHandleServiceList", fieldHandleServiceList);

        ReflectionTestUtils.setField(repayFieldHandleService, "configsUtil", configsUtil);
        ReflectionTestUtils.setField(bankFieldHandleService, "cardBasicService", cardBasicService);
        ReflectionTestUtils.setField(lendFieldHandleService, "apiLendPurposeDictService", apiLendPurposeDictService);

        Mockito.when(paramsMapConfigWrapMapper.queryByChannelAndInterfaceCodeAndParamType(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String paramType = e.getArgumentAt(2, String.class);
                    String str = "[{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691392862000,\"fieldKey\":\"alg\",\"fieldName\":\"加密算法\",\"id\":3600,\"interfaceCode\":\"queryBank\",\"level\":0,\"outerFieldPath\":\"$.alg\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691980615000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691392862000,\"fieldKey\":\"bizMsg\",\"fieldName\":\"业务数据\",\"fieldParent\":\"data\",\"id\":3604,\"interfaceCode\":\"queryBank\",\"level\":1,\"outerFieldPath\":\"$.data.bizMsg\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691392862000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691392862000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"bizType\",\"fieldName\":\"具体业务类型\",\"id\":3599,\"interfaceCode\":\"queryBank\",\"level\":0,\"outerFieldPath\":\"$.bizType\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691392862000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691392862000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"data\",\"fieldName\":\"对称加密后的业务数据\",\"id\":3597,\"interfaceCode\":\"queryBank\",\"level\":0,\"outerFieldPath\":\"$.data\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691392862000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691392862000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"icode\",\"fieldName\":\"度小满分配的机构码\",\"id\":3594,\"interfaceCode\":\"queryBank\",\"level\":0,\"outerFieldPath\":\"$.icode\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691392862000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691392862000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"key\",\"fieldName\":\"对称加密密钥\",\"id\":3595,\"interfaceCode\":\"queryBank\",\"level\":0,\"outerFieldPath\":\"$.key\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691392862000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691392862000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"reqSn\",\"fieldName\":\"请求流水号\",\"fieldParent\":\"data\",\"id\":3602,\"interfaceCode\":\"queryBank\",\"level\":1,\"outerFieldPath\":\"$.data.reqSn\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691392862000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691392862000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"salt\",\"fieldName\":\"对称加密 IV\",\"id\":3596,\"interfaceCode\":\"queryBank\",\"level\":0,\"outerFieldPath\":\"$.salt\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691392862000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691392862000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"sign\",\"fieldName\":\"签名\",\"id\":3598,\"interfaceCode\":\"queryBank\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691392862000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691392862000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"timestamp\",\"fieldName\":\"毫秒时间戳\",\"fieldParent\":\"data\",\"id\":3603,\"interfaceCode\":\"queryBank\",\"level\":1,\"outerFieldPath\":\"$.data.timestamp\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691392862000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691392862000,\"fieldKey\":\"userId\",\"fieldName\":\"用户id\",\"fieldParent\":\"data\",\"id\":3605,\"innerFieldPath\":\"$.userId\",\"innerFieldType\":\"String\",\"interfaceCode\":\"queryBank\",\"level\":1,\"outerFieldPath\":\"$.data.reqSn\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691393267000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691392862000,\"fieldKey\":\"version\",\"fieldName\":\"版本\",\"id\":3601,\"interfaceCode\":\"queryBank\",\"level\":0,\"outerFieldPath\":\"$.version\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691392862000}]";
                    if (ParamTypeEnum.RESPONSE.name().equals(paramType)) {
                        str = "[{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691392862000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"QUERY_CARD\\\",\\\"method\\\":\\\"getBankCodeFromInnerCode\\\",\\\"handleParam\\\":{\\\"bankCode\\\":\\\"$.bankNo\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.QueryCardFieldHandleVo\\\"}\",\"fieldKey\":\"bankcode\",\"fieldName\":\"银行编码\",\"fieldParent\":\"bankList\",\"id\":3617,\"interfaceCode\":\"queryBank\",\"level\":3,\"outerFieldPath\":\"$.bankcode\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691393396000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691392862000,\"fieldKey\":\"bankList\",\"fieldName\":\"支持的银行列表\",\"fieldParent\":\"bizMsg\",\"id\":3615,\"innerFieldPath\":\"$.bankList\",\"innerFieldType\":\"List<Object>\",\"interfaceCode\":\"queryBank\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.bankList\",\"outerFieldType\":\"List<Object>\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691392862000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691392862000,\"fieldKey\":\"bankName\",\"fieldName\":\"银行简称\",\"fieldParent\":\"bankList\",\"id\":3616,\"innerFieldPath\":\"$.bankName\",\"innerFieldType\":\"String\",\"interfaceCode\":\"queryBank\",\"level\":3,\"outerFieldPath\":\"$.bankName\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691392862000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691392862000,\"fieldKey\":\"bizMsg\",\"fieldName\":\"业务数据\",\"fieldParent\":\"data\",\"id\":3614,\"interfaceCode\":\"queryBank\",\"level\":1,\"outerFieldPath\":\"$.data.bizMsg\",\"outerFieldType\":\"Object\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691392862000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691392862000,\"fieldKey\":\"data\",\"fieldName\":\"对称加密后的业务数据\",\"id\":3608,\"interfaceCode\":\"queryBank\",\"level\":0,\"outerFieldPath\":\"$.data\",\"outerFieldType\":\"Object\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691392862000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691392862000,\"fieldKey\":\"icode\",\"fieldName\":\"度小满分配的机构码\",\"id\":3610,\"interfaceCode\":\"queryBank\",\"level\":0,\"outerFieldPath\":\"$.icode\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691392862000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691392862000,\"fieldKey\":\"key\",\"fieldName\":\"对称加密密钥\",\"id\":3606,\"interfaceCode\":\"queryBank\",\"level\":0,\"outerFieldPath\":\"$.key\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691392862000},{\"channel\":\"DXM\",\"configValue\":\"-1\",\"createBy\":\"SYSTEM\",\"createdAt\":1691392862000,\"fieldKey\":\"loanDailyLimit\",\"fieldName\":\"通道单日提现限额\",\"fieldParent\":\"bankList\",\"id\":3620,\"interfaceCode\":\"queryBank\",\"level\":3,\"outerFieldPath\":\"$.loanDailyLimit\",\"outerFieldType\":\"Long\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691392862000},{\"channel\":\"DXM\",\"configValue\":\"-1\",\"createBy\":\"SYSTEM\",\"createdAt\":1691392862000,\"fieldKey\":\"loanSingleLimit\",\"fieldName\":\"通道单笔提现限额\",\"fieldParent\":\"bankList\",\"id\":3618,\"interfaceCode\":\"queryBank\",\"level\":3,\"outerFieldPath\":\"$.loanSingleLimit\",\"outerFieldType\":\"Long\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691392862000},{\"channel\":\"DXM\",\"configValue\":\"-1\",\"createBy\":\"SYSTEM\",\"createdAt\":1691392862000,\"fieldKey\":\"repayDailyLimit\",\"fieldName\":\"通道单日还款限额\",\"fieldParent\":\"bankList\",\"id\":3621,\"interfaceCode\":\"queryBank\",\"level\":3,\"outerFieldPath\":\"$.repayDailyLimit\",\"outerFieldType\":\"Long\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691392862000},{\"channel\":\"DXM\",\"configValue\":\"-1\",\"createBy\":\"SYSTEM\",\"createdAt\":1691392862000,\"fieldKey\":\"repaySingleLimit\",\"fieldName\":\"通道单笔还款限额\",\"fieldParent\":\"bankList\",\"id\":3619,\"interfaceCode\":\"queryBank\",\"level\":3,\"outerFieldPath\":\"$.repaySingleLimit\",\"outerFieldType\":\"Long\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691392862000},{\"channel\":\"DXM\",\"configValue\":\"0\",\"createBy\":\"SYSTEM\",\"createdAt\":1691392862000,\"fieldKey\":\"respCode\",\"fieldName\":\"返回码\",\"fieldParent\":\"data\",\"id\":3611,\"interfaceCode\":\"queryBank\",\"level\":1,\"outerFieldPath\":\"$.data.respCode\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691392862000},{\"channel\":\"DXM\",\"configValue\":\"success\",\"createBy\":\"SYSTEM\",\"createdAt\":1691392862000,\"fieldKey\":\"respMsg\",\"fieldName\":\"返回信息\",\"fieldParent\":\"data\",\"id\":3612,\"interfaceCode\":\"queryBank\",\"level\":1,\"outerFieldPath\":\"$.data.respMsg\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691392862000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691392862000,\"fieldKey\":\"salt\",\"fieldName\":\"对称加密 IV\",\"id\":3607,\"interfaceCode\":\"queryBank\",\"level\":0,\"outerFieldPath\":\"$.salt\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691392862000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691392862000,\"fieldKey\":\"sign\",\"fieldName\":\"签名\",\"id\":3609,\"interfaceCode\":\"queryBank\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691392862000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691392862000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"DATE\\\",\\\"method\\\":\\\"currentDate2Long\\\",\\\"handleParam\\\":{},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.DateFieldHandleVo\\\"}\",\"fieldKey\":\"timestamp\",\"fieldName\":\"毫秒时间戳\",\"fieldParent\":\"data\",\"id\":3613,\"interfaceCode\":\"queryBank\",\"level\":1,\"outerFieldPath\":\"$.data.timestamp\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691392862000}]";
                    }
                    return JSON.parseArray(str, ParamsMapConfig.class);
                });

        Mockito.when(interfaceConfigWrapMapper.queryByChannelAndInterfaceTypeAndMethodValue(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691390680000,\"id\":83,\"interfaceCode\":\"queryBank\",\"interfaceName\":\"查询支持的银行列表\",\"interfaceType\":\"HTTP_IN\",\"methodField\":\"$.method\",\"methodValue\":\"queryBank\",\"serviceType\":\"queryBank\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691390680000,\"useConfig\":true}";
                    return JSON.parseObject(str, InterfaceConfig.class);
                });

        Mockito.when(configsUtil.contractCodeMapping(Mockito.anyString(),Mockito.anyString()))
                .thenAnswer(e -> "3007");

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
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, DXM.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, RouteKey.QUERY_BANK);
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, RouteKey.QUERY_BANK);
        String requestStr = "{\"data\":{\"reqSn\":\"11111\",\"timestamp\":\"22222\",\"bizMsg\":{}}}";
        Request request = configConvert.convertorToRequest(requestStr, QueryBankRequest.class);
        System.out.println(JSON.toJSONString(request));
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, DXM.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, RouteKey.QUERY_BANK);
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, RouteKey.QUERY_BANK);
        String str = "{\"bankList\":[{\"bankName\":\"光大银行\",\"bankNo\":\"CEB\"},{\"bankName\":\"邮储银行\",\"bankNo\":\"PSBC\"},{\"bankName\":\"农业银行\",\"bankNo\":\"ABC\"},{\"bankName\":\"建设银行\",\"bankNo\":\"CCB\"},{\"bankName\":\"广发银行\",\"bankNo\":\"GDB\"},{\"bankName\":\"上海银行\",\"bankNo\":\"BOS\"},{\"bankName\":\"交通银行\",\"bankNo\":\"BOCOM\"},{\"bankName\":\"华夏银行\",\"bankNo\":\"HXB\"},{\"bankName\":\"平安银行\",\"bankNo\":\"PINGAN\"},{\"bankName\":\"民生银行\",\"bankNo\":\"CMBC\"},{\"bankName\":\"中国银行\",\"bankNo\":\"BOC\"},{\"bankName\":\"工商银行\",\"bankNo\":\"ICBC\"},{\"bankName\":\"招商银行\",\"bankNo\":\"CMB\"},{\"bankName\":\"中信银行\",\"bankNo\":\"CITIC\"},{\"bankName\":\"兴业银行\",\"bankNo\":\"CIB\"},{\"bankName\":\"浦发银行\",\"bankNo\":\"SPDB\"},{\"bankName\":\"北京银行\",\"bankNo\":\"BCCB\"}],\"userId\":\"11111\"}";
        Object o = configConvert.convertToDto(JSON.parseObject(str, QueryBankResponse.class));
        System.out.println(JSON.toJSONString(o));
    }

}
