package cn.caijiajia.channelcore.openapi.convert.dxm.card;

import cn.caijiajia.channelcore.config.constants.ParamTypeEnum;
import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.conver.CommonConvertor;
import cn.caijiajia.channelcore.config.conver.ConfigConvert;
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
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmChangeHotBankCardRequest;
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
import static cn.caijiajia.channelcore.enums.ParamConfigChannel.DXM;

/**
 * @author wuxiaoxing
 * @date 2023/12/5 10:52
 */
public class DxmChangeHotBankCardConvertorTest {

    @InjectMocks
    private ConfigConvert configConvert;
    @Spy
    private DxmChangeHotBankCardConvertor dxmChangeHotBankCardConvertor;
    @Spy
    private ParamHandleService paramHandleService;
    @Spy
    private InterfaceService interfaceService;
    @Spy
    private ParamsMapService paramsMapService;
    @Spy
    private ParamMapServiceImpl paramMapService;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private InterfaceConfigWrapMapper interfaceConfigWrapMapper;
    @Mock
    private ParamsMapConfigWrapMapper paramsMapConfigWrapMapper;
    @Spy
    private ServiceFetchCommon serviceFetchCommon;
    @Spy
    private ValidateHandleService validateHandleService;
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
    private BankFieldHandleService bankFieldHandleService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        Map<String, CommonConvertor> commonConvertorMap = Maps.newHashMap();
        commonConvertorMap.put(RouteKey.QUERY_BANK, dxmChangeHotBankCardConvertor);
        ReflectionTestUtils.setField(configConvert, "commonConvertorMap", commonConvertorMap);
        ReflectionTestUtils.setField(dxmChangeHotBankCardConvertor, "paramHandleService", paramHandleService);
        Map<String, IConvertService> convertServiceMap = Maps.newHashMap();
        ReflectionTestUtils.setField(dxmChangeHotBankCardConvertor, "convertServiceMap", convertServiceMap);

        ReflectionTestUtils.setField(paramHandleService, "paramsMapService", paramsMapService);
        ReflectionTestUtils.setField(paramHandleService, "interfaceService", interfaceService);
        ReflectionTestUtils.setField(paramHandleService, "paramMapService", paramMapService);

        ReflectionTestUtils.setField(interfaceService, "interfaceConfigWrapMapper", interfaceConfigWrapMapper);
        ReflectionTestUtils.setField(interfaceService, "configsUtil", configsUtil);

        ReflectionTestUtils.setField(paramsMapService, "configsUtil", configsUtil);
        ReflectionTestUtils.setField(paramsMapService, "paramsMapConfigWrapMapper", paramsMapConfigWrapMapper);
        ReflectionTestUtils.setField(paramsMapService, "serviceFetchCommon", serviceFetchCommon);

        ReflectionTestUtils.setField(paramMapService, "validateHandleService", validateHandleService);
        ReflectionTestUtils.setField(paramMapService, "serviceFetchCommon", serviceFetchCommon);


        List<IValidateService> validateServiceList = Lists.newArrayList(rangeValidateService, notEmptyValidateService,
                enumValidateService, notNullValidateService);
        ReflectionTestUtils.setField(serviceFetchCommon, "validateServiceList", validateServiceList);

        List<IFieldHandleService> fieldHandleServiceList = Lists.newArrayList(amountFieldHandleService, repayFieldHandleService,
                dateFieldHandleService, bankFieldHandleService, lendFieldHandleService);
        ReflectionTestUtils.setField(serviceFetchCommon, "fieldHandleServiceList", fieldHandleServiceList);

        ReflectionTestUtils.setField(validateHandleService, "serviceFetchCommon", serviceFetchCommon);

        Map<String, IFieldHandleDifferenceService> fieldHandleServiceMap = Maps.newHashMap();
        ReflectionTestUtils.setField(paramMapService, "fieldHandleServiceMap", fieldHandleServiceMap);

        Mockito.when(interfaceConfigWrapMapper.queryByChannelAndInterfaceTypeAndMethodValue(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691408381000,\"id\":88,\"interfaceCode\":\"changeHotBankCard\",\"interfaceName\":\"更新最近使用卡\",\"interfaceType\":\"HTTP_IN\",\"methodField\":\"$.method\",\"methodValue\":\"changeHotBankCard\",\"serviceType\":\"changeHotBankCard\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691408381000,\"useConfig\":true}";
                    return JSON.parseObject(str, InterfaceConfig.class);
                });

        Mockito.when(paramsMapConfigWrapMapper.queryByChannelAndInterfaceCodeAndParamType(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String paramType = e.getArgumentAt(2, String.class);
                    String str = "[{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691408381000,\"fieldKey\":\"alg\",\"fieldName\":\"加密算法\",\"id\":3854,\"interfaceCode\":\"changeHotBankCard\",\"level\":0,\"outerFieldPath\":\"$.alg\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691980614000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691408381000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"bankcard\",\"fieldName\":\"银行卡号\",\"fieldParent\":\"bizMsg\",\"id\":3861,\"innerFieldPath\":\"$.bankCard\",\"innerFieldType\":\"String\",\"interfaceCode\":\"changeHotBankCard\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.bankcard\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691408381000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691408381000,\"fieldKey\":\"bizMsg\",\"fieldName\":\"业务数据\",\"fieldParent\":\"data\",\"id\":3858,\"interfaceCode\":\"changeHotBankCard\",\"level\":1,\"outerFieldPath\":\"$.data.bizMsg\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691408381000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691408381000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"bizType\",\"fieldName\":\"具体业务类型\",\"id\":3853,\"interfaceCode\":\"changeHotBankCard\",\"level\":0,\"outerFieldPath\":\"$.bizType\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691408381000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691408381000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"customerId\",\"fieldName\":\"客户 ID\",\"fieldParent\":\"bizMsg\",\"id\":3859,\"innerFieldPath\":\"$.userId\",\"innerFieldType\":\"String\",\"interfaceCode\":\"changeHotBankCard\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.customerId\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691408381000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691408381000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"data\",\"fieldName\":\"对称加密后的业务数据\",\"id\":3851,\"interfaceCode\":\"changeHotBankCard\",\"level\":0,\"outerFieldPath\":\"$.data\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691408381000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691408381000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"icode\",\"fieldName\":\"度小满分配的机构码\",\"id\":3848,\"interfaceCode\":\"changeHotBankCard\",\"level\":0,\"outerFieldPath\":\"$.icode\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691408381000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691408381000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"key\",\"fieldName\":\"对称加密密钥\",\"id\":3849,\"interfaceCode\":\"changeHotBankCard\",\"level\":0,\"outerFieldPath\":\"$.key\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691408381000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691408381000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"prcid\",\"fieldName\":\"身份证号\",\"fieldParent\":\"bizMsg\",\"id\":3860,\"innerFieldPath\":\"$.idNumber\",\"innerFieldType\":\"String\",\"interfaceCode\":\"changeHotBankCard\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.prcid\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691408381000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691408381000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"reqSn\",\"fieldName\":\"请求流水号\",\"fieldParent\":\"data\",\"id\":3856,\"interfaceCode\":\"changeHotBankCard\",\"level\":1,\"outerFieldPath\":\"$.data.reqSn\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691408381000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691408381000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"salt\",\"fieldName\":\"对称加密 IV\",\"id\":3850,\"interfaceCode\":\"changeHotBankCard\",\"level\":0,\"outerFieldPath\":\"$.salt\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691408381000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691408381000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"sign\",\"fieldName\":\"签名\",\"id\":3852,\"interfaceCode\":\"changeHotBankCard\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691408381000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691408381000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"timestamp\",\"fieldName\":\"毫秒时间戳\",\"fieldParent\":\"data\",\"id\":3857,\"interfaceCode\":\"changeHotBankCard\",\"level\":1,\"outerFieldPath\":\"$.data.timestamp\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691408381000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691408381000,\"fieldKey\":\"version\",\"fieldName\":\"版本\",\"id\":3855,\"interfaceCode\":\"changeHotBankCard\",\"level\":0,\"outerFieldPath\":\"$.version\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691408381000}]";
                    if (ParamTypeEnum.RESPONSE.name().equals(paramType)) {
                        str = "[{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691408381000,\"fieldKey\":\"data\",\"fieldName\":\"对称加密后的业务数据\",\"id\":3864,\"interfaceCode\":\"changeHotBankCard\",\"level\":0,\"outerFieldPath\":\"$.data\",\"outerFieldType\":\"Object\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691408381000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691408381000,\"fieldKey\":\"icode\",\"fieldName\":\"度小满分配的机构码\",\"id\":3866,\"interfaceCode\":\"changeHotBankCard\",\"level\":0,\"outerFieldPath\":\"$.icode\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691408381000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691408381000,\"fieldKey\":\"key\",\"fieldName\":\"对称加密密钥\",\"id\":3862,\"interfaceCode\":\"changeHotBankCard\",\"level\":0,\"outerFieldPath\":\"$.key\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691408381000},{\"channel\":\"DXM\",\"configValue\":\"0\",\"createBy\":\"SYSTEM\",\"createdAt\":1691408381000,\"fieldKey\":\"respCode\",\"fieldName\":\"返回码\",\"fieldParent\":\"data\",\"id\":3867,\"interfaceCode\":\"changeHotBankCard\",\"level\":1,\"outerFieldPath\":\"$.data.respCode\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691408381000},{\"channel\":\"DXM\",\"configValue\":\"success\",\"createBy\":\"SYSTEM\",\"createdAt\":1691408381000,\"fieldKey\":\"respMsg\",\"fieldName\":\"返回信息\",\"fieldParent\":\"data\",\"id\":3868,\"interfaceCode\":\"changeHotBankCard\",\"level\":1,\"outerFieldPath\":\"$.data.respMsg\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691408381000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691408381000,\"fieldKey\":\"salt\",\"fieldName\":\"对称加密 IV\",\"id\":3863,\"interfaceCode\":\"changeHotBankCard\",\"level\":0,\"outerFieldPath\":\"$.salt\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691408381000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691408381000,\"fieldKey\":\"sign\",\"fieldName\":\"签名\",\"id\":3865,\"interfaceCode\":\"changeHotBankCard\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691408381000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691408381000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"DATE\\\",\\\"method\\\":\\\"currentDate2Long\\\",\\\"handleParam\\\":{},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.DateFieldHandleVo\\\"}\",\"fieldKey\":\"timestamp\",\"fieldName\":\"毫秒时间戳\",\"fieldParent\":\"data\",\"id\":3869,\"interfaceCode\":\"changeHotBankCard\",\"level\":1,\"outerFieldPath\":\"$.data.timestamp\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691408381000}]";
                    }
                    return JSON.parseArray(str, ParamsMapConfig.class);
                });
    }

    @Test
    public void testConvertorToRequest() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, DXM.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, "changeHotBankCard");
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, "changeHotBankCard");
        String requestStr = "{\"data\":{\"reqSn\":\"11111\",\"timestamp\":\"22222\",\"bizMsg\":{\"customerId\":\"123456654214\",\"bankcard\":\"6222023605477761762\",\"prcid\":\"42010119810218205X\"}}}";
        Request request = configConvert.convertorToRequest(requestStr, DxmChangeHotBankCardRequest.class);
        System.out.println(JSON.toJSONString(request));

    }

    @Test
    public void testConvertToDto() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, DXM.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, "changeHotBankCard");
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, "changeHotBankCard");
        String str = "{\"reasonCode\":\"200\",\"reasonMsg\":\"成功\",\"result\":\"S\"}";
        Object o = configConvert.convertToDto(JSON.parseObject(str, DefaultResponseBody.class));
        System.out.println(JSON.toJSONString(o));
    }
}
