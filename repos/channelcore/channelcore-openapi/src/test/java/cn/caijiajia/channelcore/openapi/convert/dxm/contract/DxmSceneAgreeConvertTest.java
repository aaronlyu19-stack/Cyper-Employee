package cn.caijiajia.channelcore.openapi.convert.dxm.contract;

import cn.caijiajia.channelcore.config.constants.ParamTypeEnum;
import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.conver.CommonConvertor;
import cn.caijiajia.channelcore.config.conver.ConfigConvert;
import cn.caijiajia.channelcore.config.conver.contract.SceneAgreeConvertor;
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
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.filedhandle.dxm.DxmAccessFieldHandleServiceImpl;
import cn.caijiajia.channelcore.openapi.filedhandle.dxm.DxmSceneAgreeFieldHandleServiceImpl;
import cn.caijiajia.channelcore.openapi.filedhandle.xykd.LendFieldHandleServiceImpl;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.user.impl.UserServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.dict.ApiLendPurposeDictService;
import cn.caijiajia.contract.common.resp.StaticContractCatalogResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.channelcore.config.constants.Constants.BIZ_REQUEST_METHOD;
import static cn.caijiajia.channelcore.config.constants.Constants.BIZ_REQUEST_SERVICE_ID;
import static cn.caijiajia.channelcore.enums.ParamConfigChannel.DXM;

/**
 * @author wuxiaoxing
 * @date 2023/6/14 10:18
 */
public class DxmSceneAgreeConvertTest {

    @InjectMocks
    private ConfigConvert configConvert;
    @Spy
    private SceneAgreeConvertor sceneAgreeConvertor;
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

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        Map<String, CommonConvertor> commonConvertorMap = Maps.newHashMap();
        commonConvertorMap.put(RouteKey.SCENE_AGREE, sceneAgreeConvertor);
        ReflectionTestUtils.setField(configConvert, "commonConvertorMap", commonConvertorMap);
        ReflectionTestUtils.setField(sceneAgreeConvertor, "paramHandleService", paramHandleService);
        Map<String, IConvertService> convertServiceMap = Maps.newHashMap();
        ReflectionTestUtils.setField(sceneAgreeConvertor, "convertServiceMap", convertServiceMap);
        ReflectionTestUtils.setField(sceneAgreeConvertor, "userService", userService);
        ReflectionTestUtils.setField(sceneAgreeConvertor, "lendBasicService", lendBasicService);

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
                    String str = "[{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412953000,\"fieldKey\":\"alg\",\"fieldName\":\"加密算法\",\"id\":3876,\"interfaceCode\":\"sceneAgree\",\"level\":0,\"outerFieldPath\":\"$.alg\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691980617000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412953000,\"fieldKey\":\"bizMsg\",\"fieldName\":\"业务数据\",\"fieldParent\":\"data\",\"id\":3880,\"interfaceCode\":\"sceneAgree\",\"level\":1,\"outerFieldPath\":\"$.data.bizMsg\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412953000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412953000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"bizType\",\"fieldName\":\"具体业务类型\",\"id\":3875,\"interfaceCode\":\"sceneAgree\",\"level\":0,\"outerFieldPath\":\"$.bizType\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412953000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412953000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"customerId\",\"fieldName\":\"客户 ID\",\"fieldParent\":\"bizMsg\",\"id\":3882,\"innerFieldPath\":\"$.userId\",\"innerFieldType\":\"String\",\"interfaceCode\":\"sceneAgree\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.customerId\",\"outerFieldType\":\"Long\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412953000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412953000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"data\",\"fieldName\":\"对称加密后的业务数据\",\"id\":3873,\"interfaceCode\":\"sceneAgree\",\"level\":0,\"outerFieldPath\":\"$.data\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412953000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412953000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"SCENE_AGREE\\\",\\\"method\\\":\\\"scenesConvert\\\",\\\"handleParam\\\":{\\\"flowType\\\":\\\"$.data.bizMsg.flowType\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.SceneAgreeFieldHandleVo\\\"}\",\"fieldKey\":\"flowType\",\"fieldName\":\"流程节点\",\"fieldParent\":\"bizMsg\",\"id\":3881,\"innerFieldPath\":\"$.scenes\",\"innerFieldType\":\"List<Object>\",\"interfaceCode\":\"sceneAgree\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.flowType\",\"outerFieldType\":\"Integer\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412953000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412953000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"icode\",\"fieldName\":\"度小满分配的机构码\",\"id\":3870,\"interfaceCode\":\"sceneAgree\",\"level\":0,\"outerFieldPath\":\"$.icode\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412953000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412953000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"key\",\"fieldName\":\"对称加密密钥\",\"id\":3871,\"interfaceCode\":\"sceneAgree\",\"level\":0,\"outerFieldPath\":\"$.key\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412953000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412953000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"reqSn\",\"fieldName\":\"请求流水号\",\"fieldParent\":\"data\",\"id\":3878,\"interfaceCode\":\"sceneAgree\",\"level\":1,\"outerFieldPath\":\"$.data.reqSn\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412953000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412953000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"salt\",\"fieldName\":\"对称加密 IV\",\"id\":3872,\"interfaceCode\":\"sceneAgree\",\"level\":0,\"outerFieldPath\":\"$.salt\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412953000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412953000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"sign\",\"fieldName\":\"签名\",\"id\":3874,\"interfaceCode\":\"sceneAgree\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412953000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412953000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"timestamp\",\"fieldName\":\"毫秒时间戳\",\"fieldParent\":\"data\",\"id\":3879,\"interfaceCode\":\"sceneAgree\",\"level\":1,\"outerFieldPath\":\"$.data.timestamp\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412953000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412953000,\"fieldKey\":\"version\",\"fieldName\":\"版本\",\"id\":3877,\"interfaceCode\":\"sceneAgree\",\"level\":0,\"outerFieldPath\":\"$.version\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412953000}]";
                    if (ParamTypeEnum.RESPONSE.name().equals(paramType)) {
                        str = "[{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412953000,\"fieldKey\":\"bizMsg\",\"fieldName\":\"业务数据\",\"fieldParent\":\"data\",\"id\":3891,\"interfaceCode\":\"sceneAgree\",\"level\":1,\"outerFieldPath\":\"$.data.bizMsg\",\"outerFieldType\":\"Object\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412953000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412953000,\"fieldKey\":\"data\",\"fieldName\":\"对称加密后的业务数据\",\"id\":3885,\"interfaceCode\":\"sceneAgree\",\"level\":0,\"outerFieldPath\":\"$.data\",\"outerFieldType\":\"Object\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412953000},{\"channel\":\"DXM\",\"configValue\":\"3\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412953000,\"fieldKey\":\"funderNum\",\"fieldName\":\"协议列表对应资方数\",\"fieldParent\":\"bizMsg\",\"id\":3892,\"interfaceCode\":\"sceneAgree\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.funderNum\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692762104000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412953000,\"fieldKey\":\"icode\",\"fieldName\":\"度小满分配的机构码\",\"id\":3887,\"interfaceCode\":\"sceneAgree\",\"level\":0,\"outerFieldPath\":\"$.icode\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412953000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412953000,\"fieldKey\":\"isForceRead\",\"fieldName\":\"是否强制阅读\",\"fieldParent\":\"protocolList\",\"id\":3897,\"innerFieldPath\":\"$.forcePopup\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"sceneAgree\",\"level\":3,\"outerFieldPath\":\"$.isForceRead\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691459943000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412953000,\"fieldKey\":\"key\",\"fieldName\":\"对称加密密钥\",\"id\":3883,\"interfaceCode\":\"sceneAgree\",\"level\":0,\"outerFieldPath\":\"$.key\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412953000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412953000,\"fieldKey\":\"protocolId\",\"fieldName\":\"协议 id\",\"fieldParent\":\"protocolList\",\"id\":3895,\"innerFieldPath\":\"$.contractId\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"sceneAgree\",\"level\":3,\"outerFieldPath\":\"$.protocolId\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691459943000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412953000,\"fieldKey\":\"protocolList\",\"fieldName\":\"协议列表\",\"fieldParent\":\"bizMsg\",\"id\":3893,\"innerFieldPath\":\"$.sceneAgreementDtos.sceneAgreement.agreementList\",\"innerFieldType\":\"List<Object>\",\"interfaceCode\":\"sceneAgree\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.protocolList\",\"outerFieldType\":\"List<Object>\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691459891000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412953000,\"fieldKey\":\"protocolName\",\"fieldName\":\"协议名称\",\"fieldParent\":\"protocolList\",\"id\":3896,\"innerFieldPath\":\"$.title\",\"innerFieldType\":\"String\",\"interfaceCode\":\"sceneAgree\",\"level\":3,\"outerFieldPath\":\"$.protocolName\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691459943000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412953000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"SCENE_AGREE\\\",\\\"method\\\":\\\"protocolTypeConvert\\\",\\\"handleParam\\\":{\\\"channel\\\":\\\"DXM\\\",\\\"contractCode\\\":\\\"$.code\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.SceneAgreeFieldHandleVo\\\"}\",\"fieldKey\":\"protocolType\",\"fieldName\":\"协议类型\",\"fieldParent\":\"protocolList\",\"id\":3894,\"interfaceCode\":\"sceneAgree\",\"level\":3,\"outerFieldPath\":\"$.protocolType\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692098521000},{\"channel\":\"DXM\",\"configValue\":\"0\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412953000,\"fieldKey\":\"respCode\",\"fieldName\":\"返回码\",\"fieldParent\":\"data\",\"id\":3888,\"interfaceCode\":\"sceneAgree\",\"level\":1,\"outerFieldPath\":\"$.data.respCode\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412953000},{\"channel\":\"DXM\",\"configValue\":\"success\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412953000,\"fieldKey\":\"respMsg\",\"fieldName\":\"返回信息\",\"fieldParent\":\"data\",\"id\":3889,\"interfaceCode\":\"sceneAgree\",\"level\":1,\"outerFieldPath\":\"$.data.respMsg\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412953000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412953000,\"fieldKey\":\"salt\",\"fieldName\":\"对称加密 IV\",\"id\":3884,\"interfaceCode\":\"sceneAgree\",\"level\":0,\"outerFieldPath\":\"$.salt\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412953000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412953000,\"fieldKey\":\"sign\",\"fieldName\":\"签名\",\"id\":3886,\"interfaceCode\":\"sceneAgree\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412953000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412953000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"DATE\\\",\\\"method\\\":\\\"currentDate2Long\\\",\\\"handleParam\\\":{},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.DateFieldHandleVo\\\"}\",\"fieldKey\":\"timestamp\",\"fieldName\":\"毫秒时间戳\",\"fieldParent\":\"data\",\"id\":3890,\"interfaceCode\":\"sceneAgree\",\"level\":1,\"outerFieldPath\":\"$.data.timestamp\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412953000}]";
                    }
                    return JSON.parseArray(str, ParamsMapConfig.class);
                });

        Mockito.when(interfaceConfigWrapMapper.queryByChannelAndInterfaceTypeAndMethodValue(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412953000,\"id\":89,\"interfaceCode\":\"sceneAgree\",\"interfaceName\":\"合同协议查询\",\"interfaceType\":\"HTTP_IN\",\"methodField\":\"$.method\",\"methodValue\":\"sceneAgree\",\"serviceType\":\"sceneAgree\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412953000,\"useConfig\":true}";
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
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, RouteKey.SCENE_AGREE);
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, RouteKey.SCENE_AGREE);
        String requestStr = "{\"data\":{\"reqSn\":\"11111\",\"timestamp\":\"22222\",\"bizMsg\":{\"flowType\":1,\"customerId\":123456654214}}}";
        Request request = configConvert.convertorToRequest(requestStr, SceneAgreeRequest.class);
        System.out.println(JSON.toJSONString(request));
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, DXM.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, RouteKey.SCENE_AGREE);
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, RouteKey.SCENE_AGREE);
        String str = "{\"sceneAgreementDtos\":[{\"sceneAgreement\":{\"agreementList\":[{\"code\":\"hb_yhzcfwxy_zhx\",\"contractId\":4701,\"forcePopup\":0,\"title\":\"用户注册服务协议\",\"url\":\"https://c.sit.lattebank.com/channelcore/contract/DXM/content/4701?userId=123456654214&orderNo=&r_c=api\"},{\"code\":\"hb_yhgrxxbhzc_zhx\",\"contractId\":4537,\"forcePopup\":0,\"title\":\"用户个人信息保护政策\",\"url\":\"https://c.sit.lattebank.com/channelcore/contract/DXM/content/4537?userId=123456654214&orderNo=&r_c=api\"},{\"code\":\"hb_yhgrxxgxsqs_zhx\",\"contractId\":4538,\"forcePopup\":0,\"title\":\"用户个人信息共享授权书\",\"url\":\"https://c.sit.lattebank.com/channelcore/contract/DXM/content/4538?userId=123456654214&orderNo=&r_c=api\"},{\"code\":\"API_FZXD_GRZX\",\"contractId\":3156,\"forcePopup\":1,\"popupTime\":5,\"title\":\"API-分众小贷个人征信业务授权书\",\"url\":\"https://c.sit.lattebank.com/channelcore/contract/DXM/content/3156?userId=123456654214&orderNo=&r_c=api\"},{\"code\":\"hxjdzqmwtxys\",\"contractId\":4264,\"forcePopup\":0,\"title\":\"还享借电子签名授权委托书\",\"url\":\"https://c.sit.lattebank.com/channelcore/contract/DXM/content/4264?userId=123456654214&orderNo=&r_c=api\"},{\"code\":\"API-HBZXJGRXXSYSQS\",\"contractId\":3610,\"forcePopup\":0,\"title\":\"API-还呗征信及个人信息使用授权书\",\"url\":\"https://c.sit.lattebank.com/channelcore/contract/DXM/content/3610?userId=123456654214&orderNo=&r_c=api\"},{\"code\":\"shuhe_cnh\",\"contractId\":3264,\"forcePopup\":0,\"title\":\"还呗 非学生承诺函\",\"url\":\"https://c.sit.lattebank.com/channelcore/contract/DXM/content/3264?userId=123456654214&orderNo=&r_c=api\"},{\"code\":\"hxjyhrlxxsysqs\",\"contractId\":4271,\"forcePopup\":0,\"title\":\"还享借用户人脸信息使用授权书\",\"url\":\"https://c.sit.lattebank.com/channelcore/contract/DXM/content/4271?userId=123456654214&orderNo=&r_c=api\"},{\"code\":\"zhx_zxsqs1\",\"contractId\":3049,\"forcePopup\":0,\"title\":\"中禾信个人征信业务授权书\",\"url\":\"https://c.sit.lattebank.com/channelcore/contract/DXM/content/3049?userId=123456654214&orderNo=&r_c=api\"}],\"isDefaultSelect\":0,\"isShowSelect\":0,\"scene\":\"CREDIT_APPLY\"}}]}";
        Object o = configConvert.convertToDto(JSON.parseObject(str, SceneAgreeResponse.class));
        System.out.println(JSON.toJSONString(o));
    }

    public static void main(String[] args) {
        String json = "{\"hint\":\"列表内展示协议并非最终签署协议。我们将为您优选合适的资金方进行推荐，实际以最终签署的协议为准，如有疑问可联系在线客服\",\"protocols\":[{\"id\":\"5248\",\"label\":\"中禾信个人征信业务授权书\",\"templateCode\":\"zhx_zxsqs\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=zhx_zxsqs&timestamp=1712910502569\"},{\"id\":\"5205\",\"label\":\"重庆市分众小额贷款有限公司个人征信业务授权书\",\"templateCode\":\"people_credit\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=people_credit&timestamp=1712910502589\"},{\"id\":\"4521\",\"label\":\"东营银行不可撤销担保-内部融担20%\",\"templateCode\":\"DYBANK.bkcxdbhnb20\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=DYBANK.bkcxdbhnb20&timestamp=1712910502615\"},{\"id\":\"4522\",\"label\":\"东营银行不可撤销担保-外部融担80%\",\"templateCode\":\"DYBANK.bkcxdbhwb80\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=DYBANK.bkcxdbhwb80&timestamp=1712910502631\"},{\"id\":\"5030\",\"label\":\"宁波通商银行委托担保协议云南锐思24\",\"templateCode\":\"ncbank.wtdbxyynrs24\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=ncbank.wtdbxyynrs24&timestamp=1712910502644\"},{\"id\":\"5041\",\"label\":\"还呗借款信息及技术服务协议\",\"templateCode\":\"jkfwxy\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=jkfwxy&timestamp=1712910502659\"},{\"id\":\"4983\",\"label\":\"华通银行个人消费贷款合同\",\"templateCode\":\"htyh_grxfdkht\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=htyh_grxfdkht&timestamp=1712910502671\"},{\"id\":\"4509\",\"label\":\"华通银行委托担保合同\",\"templateCode\":\"htyh_grwtdbht\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=htyh_grwtdbht&timestamp=1712910502685\"},{\"id\":\"4588\",\"label\":\"华通银行委托担保合同（中黔联）\",\"templateCode\":\"htyh.wtdbhtzqllb\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=htyh.wtdbhtzqllb&timestamp=1712910502701\"},{\"id\":\"3822\",\"label\":\"华通银行委托担保合同（中世普惠）\",\"templateCode\":\"htyh_wtdbhtzsph\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=htyh_wtdbhtzsph&timestamp=1712910502714\"},{\"id\":\"4982\",\"label\":\"华通银行个人征信授权书\",\"templateCode\":\"htyh_gezxsqs\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=htyh_gezxsqs&timestamp=1712910502727\"},{\"id\":\"4874\",\"label\":\"华通银行承诺书\",\"templateCode\":\"htyh_cns\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=htyh_cns&timestamp=1712910502740\"},{\"id\":\"4981\",\"label\":\"华通银行个人信息查询及使用授权书\",\"templateCode\":\"htyh_grxxcxsysqs\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=htyh_grxxcxsysqs&timestamp=1712910502753\"},{\"id\":\"4545\",\"label\":\"东营银行个人消费贷款合同-联合担保\",\"templateCode\":\"DYBANK.grxfdkhtlhdb\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=DYBANK.grxfdkhtlhdb&timestamp=1712910502767\"},{\"id\":\"5357\",\"label\":\"东营银行委托担保合同-联合担保\",\"templateCode\":\"DYBANK.wtdbhtlhdb\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=DYBANK.wtdbhtlhdb&timestamp=1712910502782\"},{\"id\":\"4523\",\"label\":\"东营银行个人征信授权书及用户信息授权书-联合担保\",\"templateCode\":\"DYBANK.xxcxhcjsqslhdb\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=DYBANK.xxcxhcjsqslhdb&timestamp=1712910502795\"},{\"id\":\"5458\",\"label\":\"宁波通商银行个人借款合同（消费贷）\",\"templateCode\":\"ncbank.grjkht\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=ncbank.grjkht&timestamp=1712910502808\"},{\"id\":\"5443\",\"label\":\"宁波通商银行委托担保协议云南锐思12\",\"templateCode\":\"ncbankwtdbxyynrs12\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=ncbankwtdbxyynrs12&timestamp=1712910502822\"},{\"id\":\"5006\",\"label\":\"宁波通商银行委托担保协议\",\"templateCode\":\"ncbank.wtdbht12\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=ncbank.wtdbht12&timestamp=1712910502835\"},{\"id\":\"5005\",\"label\":\"宁波通商银行委托担保协议\",\"templateCode\":\"ncbank.wtdbht24\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=ncbank.wtdbht24&timestamp=1712910502849\"},{\"id\":\"5003\",\"label\":\"宁波通商银行个人征信查询授权书\",\"templateCode\":\"ncbank.grzxcxsqs\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=ncbank.grzxcxsqs&timestamp=1712910502863\"},{\"id\":\"3908\",\"label\":\"宁波通商银行委托扣款协议\",\"templateCode\":\"ncbank.kkxy\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=ncbank.kkxy&timestamp=1712910502876\"},{\"id\":\"3924\",\"label\":\"账户委托扣款授权书（通商）\",\"templateCode\":\"ncbank.zhwtkksqs\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=ncbank.zhwtkksqs&timestamp=1712910502888\"},{\"id\":\"5025\",\"label\":\"兴业消金委托担保合同（源联创）\",\"templateCode\":\"xyxjzzc_wtdbht_ylc12\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=xyxjzzc_wtdbht_ylc12&timestamp=1712910502901\"},{\"id\":\"5319\",\"label\":\"兴业消金委托担保合同（源联创）\",\"templateCode\":\"xyxjzzc_wtdbht_ylc24\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=xyxjzzc_wtdbht_ylc24&timestamp=1712910502913\"},{\"id\":\"4922\",\"label\":\"兴业消金委托担保合同\",\"templateCode\":\"xyxjzzc_grwtdbht12\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=xyxjzzc_grwtdbht12&timestamp=1712910502927\"},{\"id\":\"4923\",\"label\":\"兴业消金委托担保合同\",\"templateCode\":\"xyxjzzc_grwtdbht24\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=xyxjzzc_grwtdbht24&timestamp=1712910502940\"},{\"id\":\"5425\",\"label\":\"梅州客商银行个人借款合同\",\"templateCode\":\"MEIZHOUBANK.grjkht\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=MEIZHOUBANK.grjkht&timestamp=1712910502953\"},{\"id\":\"5426\",\"label\":\"梅州客商银行个人借款额度合同\",\"templateCode\":\"MEIZHOUBANK.grjkedht\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=MEIZHOUBANK.grjkedht&timestamp=1712910502965\"},{\"id\":\"4460\",\"label\":\"梅州客商银行个人委托担保合同24%\",\"templateCode\":\"MEIZHOUBANK.grwtdbht24\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=MEIZHOUBANK.grwtdbht24&timestamp=1712910502978\"},{\"id\":\"4461\",\"label\":\"梅州客商银行个人委托担保合同12%\",\"templateCode\":\"MEIZHOUBANK.grwtdbht12\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=MEIZHOUBANK.grwtdbht12&timestamp=1712910502990\"},{\"id\":\"5363\",\"label\":\"梅州客商银行个人征信授权书\",\"templateCode\":\"MEIZHOUBANK.grzxsqs\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=MEIZHOUBANK.grzxsqs&timestamp=1712910503003\"},{\"id\":\"4921\",\"label\":\"梅州客商银行朴道征信个人信息授权书\",\"templateCode\":\"MEIZHOUBANK.pdgrxxsqs\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=MEIZHOUBANK.pdgrxxsqs&timestamp=1712910503015\"},{\"id\":\"4920\",\"label\":\"梅州客商银行百行征信个人信息授权书\",\"templateCode\":\"MEIZHOUBANK.bhzxgrxxsqs\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=MEIZHOUBANK.bhzxgrxxsqs&timestamp=1712910503027\"},{\"id\":\"5364\",\"label\":\"梅州客商银行个人信息查询及使用授权书\",\"templateCode\":\"MEIZHOUBANK.grxxcxjsysqs\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=MEIZHOUBANK.grxxcxjsysqs&timestamp=1712910503040\"},{\"id\":\"4061\",\"label\":\"梅州客商银行委托扣款授权书\",\"templateCode\":\"MEIZHOUBANK.wtkksqs\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=MEIZHOUBANK.wtkksqs&timestamp=1712910503052\"},{\"id\":\"5329\",\"label\":\"兴业消费金融股份公司家庭消费贷贷款合同\",\"templateCode\":\"xyxjzzc_dkht\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=xyxjzzc_dkht&timestamp=1712910503065\"},{\"id\":\"3197\",\"label\":\"兴业消金个人征信授权书（百行）\",\"templateCode\":\"xyxjzzc_grzxsqsbh\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=xyxjzzc_grzxsqsbh&timestamp=1712910503077\"},{\"id\":\"5320\",\"label\":\"兴业消金个人信用报告查询授权及声明\",\"templateCode\":\"xyxjzzc_grzxsqs\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=xyxjzzc_grzxsqs&timestamp=1712910503090\"},{\"id\":\"5362\",\"label\":\"兴业消金用户信息处理授权告知书\",\"templateCode\":\"xyxjzzc_yhxxsq\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=xyxjzzc_yhxxsq&timestamp=1712910503102\"},{\"id\":\"3193\",\"label\":\"兴业消金电子签名授权协议书\",\"templateCode\":\"xyxjzzc_dzqmsq\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=xyxjzzc_dzqmsq&timestamp=1712910503115\"},{\"id\":\"3196\",\"label\":\"兴业消金账户委托扣款授权书\",\"templateCode\":\"xyxjzzc_wtsq\",\"jumpUrl\":\"http://10.2.96.174/contract/contract/staticContract?type=xyxjzzc_wtsq&timestamp=1712910503127\"}],\"title\":\"借款协议\"}";
        String code="jkfwxy,people_credit,zhx_zxsqs,htyh_grxfdkht,htyh_grwtdbht,htyh.wtdbhtzqllb,htyh_wtdbhtzsph,htyh_gezxsqs,htyh_cns,htyh_grxxcxsysqs,DYBANK.grxfdkhtlhdb,DYBANK.wtdbhtlhdb,DYBANK.xxcxhcjsqslhdb,ncbank.grjkht,ncbankwtdbxyynrs12,ncbank.wtdbxyynrs24,ncbank.wtdbht12,ncbank.wtdbht24,ncbank.grzxcxsqs,ncbank.kkxy,ncbank.zhwtkksqs,MEIZHOUBANK.grjkht,MEIZHOUBANK.grjkedht,MEIZHOUBANK.grwtdbht24,MEIZHOUBANK.grwtdbht12,MEIZHOUBANK.grzxsqs,MEIZHOUBANK.pdgrxxsqs,MEIZHOUBANK.bhzxgrxxsqs,MEIZHOUBANK.grxxcxjsysqs,MEIZHOUBANK.wtkksqs,xyxjzzc_dkht,xyxjzzc_wtdbht_ylc12,xyxjzzc_wtdbht_ylc24,xyxjzzc_grwtdbht12,xyxjzzc_grwtdbht24,xyxjzzc_grzxsqsbh,xyxjzzc_dzqmsq,xyxjzzc_wtsq,xyxjzzc_grzxsqs,xyxjzzc_yhxxsq";
        String config = "{\"jkfwxy\":{\"code\":\"3007\",\"order\":10,\"title\":\"数禾科技-借款信息及技术服务协议\"},\"people_credit\":{\"code\":\"1001\",\"order\":11,\"title\":\"分众小贷-个人征信业务授权书\"},\"zhx_zxsqs\":{\"code\":\"1001\",\"order\":12,\"title\":\"中禾信-个人征信业务授权书\"},\"htyh_grxfdkht\":{\"code\":\"2000\",\"order\":13,\"title\":\"华通银行-个人消费贷款合同\"},\"htyh_grwtdbht\":{\"code\":\"8400\",\"order\":14,\"title\":\"华通银行-中禾信-委托担保合同\"},\"htyh.wtdbhtzqllb\":{\"code\":\"8400\",\"order\":15,\"title\":\"华通银行-中禾信-中黔联-委托担保合同\"},\"htyh_wtdbhtzsph\":{\"code\":\"8400\",\"order\":16,\"title\":\"华通银行-中世普惠-委托担保合同\"},\"htyh_gezxsqs\":{\"code\":\"1001\",\"order\":17,\"title\":\"华通银行-个人征信授权书\"},\"htyh_cns\":{\"code\":\"8500\",\"order\":18,\"title\":\"华通银行-承诺书\"},\"htyh_grxxcxsysqs\":{\"code\":\"3010\",\"order\":19,\"title\":\"华通银行-个人信息查询及使用授权书\"},\"DYBANK.grxfdkhtlhdb\":{\"code\":\"2000\",\"order\":20,\"title\":\"东营银行-个人消费贷款合同\"},\"DYBANK.wtdbhtlhdb\":{\"code\":\"8400\",\"order\":21,\"title\":\"东营银行-中禾信-中世普惠-委托担保合同\"},\"DYBANK.xxcxhcjsqslhdb\":{\"code\":\"1001\",\"order\":22,\"title\":\"东营银行-个人征信授权书及用户信息授权书\"},\"ncbank.grjkht\":{\"code\":\"2000\",\"order\":23,\"title\":\"宁波通商-个人消费借款合同\"},\"ncbankwtdbxyynrs12\":{\"code\":\"8400\",\"order\":24,\"title\":\"宁波通商-云南锐思-委托担保合同\"},\"ncbankwtdbxyynrs24\":{\"code\":\"8400\",\"order\":25,\"title\":\"宁波通商-云南锐思-委托担保合同\"},\"ncbank.wtdbht12\":{\"code\":\"8400\",\"order\":26,\"title\":\"宁波通商-中世普惠-委托担保合同\"},\"ncbank.wtdbht24\":{\"code\":\"8400\",\"order\":27,\"title\":\"宁波通商-中世普惠-委托担保合同\"},\"ncbank.grzxcxsqs\":{\"code\":\"1001\",\"order\":28,\"title\":\"宁波通商-授 权 书\"},\"ncbank.kkxy\":{\"code\":\"3009\",\"order\":29,\"title\":\"宁波通商-委托扣款授权书\"},\"ncbank.zhwtkksqs\":{\"code\":\"3009\",\"order\":30,\"title\":\"宁波通商-账户委托扣款授权书\"},\"xyxjzzc_dkht\":{\"code\":\"2000\",\"order\":31,\"title\":\"兴业消金-兴业消费金融股份公司家庭消费贷贷款合同\"},\"xyxjzzc_wtdbht_ylc12\":{\"code\":\"8400\",\"order\":32,\"title\":\"兴业消金-福建源联创-委托担保合同\"},\"xyxjzzc_wtdbht_ylc24\":{\"code\":\"8400\",\"order\":33,\"title\":\"兴业消金-福建源联创-委托担保合同\"},\"xyxjzzc_grwtdbht12\":{\"code\":\"8400\",\"order\":34,\"title\":\"兴业消金-中禾信=委托担保合同\"},\"xyxjzzc_grwtdbht24\":{\"code\":\"8400\",\"order\":35,\"title\":\"兴业消金-中禾信-委托担保合同\"},\"xyxjzzc_grzxsqsbh\":{\"code\":\"1001\",\"order\":36,\"title\":\"兴业消金-个人征信授权书（百行）\"},\"xyxjzzc_dzqmsq\":{\"code\":\"3007\",\"order\":37,\"title\":\"兴业消金-电子签名授权协议书\"},\"xyxjzzc_wtsq\":{\"code\":\"3009\",\"order\":38,\"title\":\"兴业消金-兴业消费金融股份公司—账户委托扣款授权书\"},\"xyxjzzc_grzxsqs\":{\"code\":\"3010\",\"order\":39,\"title\":\"兴业消金-个人信用报告和个人信息授权及声明\"},\"xyxjzzc_yhxxsq\":{\"code\":\"3010\",\"order\":40,\"title\":\"兴业消金-兴业消费金融股份公司用户信息处理授权告知书\"},\"MEIZHOUBANK.grjkht\":{\"code\":\"2000\",\"order\":41,\"title\":\"梅州客商-个人借款合同\"},\"MEIZHOUBANK.grjkedht\":{\"code\":\"3200\",\"order\":42,\"title\":\"梅州客商-个人借款额度合同\"},\"MEIZHOUBANK.grwtdbht24\":{\"code\":\"8400\",\"order\":43,\"title\":\"梅州客商-中禾信-委托担保合同\"},\"MEIZHOUBANK.grwtdbht12\":{\"code\":\"8400\",\"order\":44,\"title\":\"梅州客商-中禾信-委托担保合同\"},\"MEIZHOUBANK.grzxsqs\":{\"code\":\"1001\",\"order\":45,\"title\":\"梅州客商-个人征信授权书\"},\"MEIZHOUBANK.pdgrxxsqs\":{\"code\":\"3010\",\"order\":46,\"title\":\"梅州客商-朴道征信有限公司个人信息授权书\"},\"MEIZHOUBANK.bhzxgrxxsqs\":{\"code\":\"3010\",\"order\":47,\"title\":\"梅州客商-百行征信有限公司个人信息授权书\"},\"MEIZHOUBANK.grxxcxjsysqs\":{\"code\":\"3010\",\"order\":48,\"title\":\"梅州客商-个人信息查询及使用授权书\"},\"MEIZHOUBANK.wtkksqs\":{\"code\":\"3009\",\"order\":49,\"title\":\"梅州客商-委托扣款授权书\"}}";
        List<String> split = Arrays.asList(code.split(","));
        StaticContractCatalogResp staticContractCatalogResp = JSON.parseObject(json, StaticContractCatalogResp.class);
        JSONObject configJson = JSON.parseObject(config);
        for (Map<String, String> protocol : staticContractCatalogResp.getProtocols()) {
            String templateCode = protocol.get("templateCode");
            if(!split.contains(templateCode)){
                System.out.println(templateCode);
            }
            if(!configJson.containsKey(templateCode)){
                System.out.println(templateCode);
            }
        }
    }

}
