package cn.caijiajia.channelcore.openapi.convert.dxm.contract;

import cn.caijiajia.channelcore.config.constants.ParamTypeEnum;
import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.conver.CommonConvertor;
import cn.caijiajia.channelcore.config.conver.ConfigConvert;
import cn.caijiajia.channelcore.config.conver.contract.ContractPreviewConvertor;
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
import cn.caijiajia.channelcore.entity.webvo.defaults.ContractPreviewRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.ContractPreviewResponse;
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
 * @date 2023/6/14 10:18
 */
public class DxmContractPreviewConvertTest {

    @InjectMocks
    private ConfigConvert configConvert;
    @Spy
    private ContractPreviewConvertor contractPreviewConvertor;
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
        commonConvertorMap.put(RouteKey.SCENE_AGREE, contractPreviewConvertor);
        ReflectionTestUtils.setField(configConvert, "commonConvertorMap", commonConvertorMap);
        ReflectionTestUtils.setField(contractPreviewConvertor, "paramHandleService", paramHandleService);
        Map<String, IConvertService> convertServiceMap = Maps.newHashMap();
        ReflectionTestUtils.setField(contractPreviewConvertor, "convertServiceMap", convertServiceMap);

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
                    String str = "[{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldKey\":\"alg\",\"fieldName\":\"加密算法\",\"id\":3904,\"interfaceCode\":\"contractPreview\",\"level\":0,\"outerFieldPath\":\"$.alg\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691980614000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldKey\":\"amount\",\"fieldName\":\"申请金额\",\"fieldParent\":\"expanding\",\"id\":3912,\"interfaceCode\":\"contractPreview\",\"level\":3,\"outerFieldPath\":\"$.data.bizMsg.expanding.amount\",\"outerFieldType\":\"Long\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412955000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldKey\":\"bankcard\",\"fieldName\":\"银行卡号\",\"fieldParent\":\"expanding\",\"id\":3917,\"interfaceCode\":\"contractPreview\",\"level\":3,\"outerFieldPath\":\"$.data.bizMsg.expanding.bankcard\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412955000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldKey\":\"bizMsg\",\"fieldName\":\"业务数据\",\"fieldParent\":\"data\",\"id\":3908,\"interfaceCode\":\"contractPreview\",\"level\":1,\"outerFieldPath\":\"$.data.bizMsg\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412955000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"bizType\",\"fieldName\":\"具体业务类型\",\"id\":3903,\"interfaceCode\":\"contractPreview\",\"level\":0,\"outerFieldPath\":\"$.bizType\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412955000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"customerId\",\"fieldName\":\"客户 ID\",\"fieldParent\":\"bizMsg\",\"id\":3910,\"innerFieldPath\":\"$.cuid\",\"innerFieldType\":\"String\",\"interfaceCode\":\"contractPreview\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.customerId\",\"outerFieldType\":\"Long\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691460357000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"data\",\"fieldName\":\"对称加密后的业务数据\",\"id\":3901,\"interfaceCode\":\"contractPreview\",\"level\":0,\"outerFieldPath\":\"$.data\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412955000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldKey\":\"expanding\",\"fieldName\":\"扩展字段\",\"fieldParent\":\"bizMsg\",\"id\":3911,\"interfaceCode\":\"contractPreview\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.expanding\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691460358000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"icode\",\"fieldName\":\"度小满分配的机构码\",\"id\":3898,\"interfaceCode\":\"contractPreview\",\"level\":0,\"outerFieldPath\":\"$.icode\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412955000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"key\",\"fieldName\":\"对称加密密钥\",\"id\":3899,\"interfaceCode\":\"contractPreview\",\"level\":0,\"outerFieldPath\":\"$.key\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412955000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldKey\":\"loanUseText\",\"fieldName\":\"贷款用途文本\",\"fieldParent\":\"expanding\",\"id\":3915,\"interfaceCode\":\"contractPreview\",\"level\":3,\"outerFieldPath\":\"$.data.bizMsg.expanding.loanUseText\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412955000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldKey\":\"name\",\"fieldName\":\"姓名\",\"fieldParent\":\"expanding\",\"id\":3918,\"interfaceCode\":\"contractPreview\",\"level\":3,\"outerFieldPath\":\"$.data.bizMsg.expanding.name\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412955000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldKey\":\"periods\",\"fieldName\":\"期数\",\"fieldParent\":\"expanding\",\"id\":3914,\"interfaceCode\":\"contractPreview\",\"level\":3,\"outerFieldPath\":\"$.data.bizMsg.expanding.periods\",\"outerFieldType\":\"Integer\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412955000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldKey\":\"phone\",\"fieldName\":\"手机号\",\"fieldParent\":\"expanding\",\"id\":3919,\"interfaceCode\":\"contractPreview\",\"level\":3,\"outerFieldPath\":\"$.data.bizMsg.expanding.phone\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412955000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldKey\":\"prcid\",\"fieldName\":\"身份证号\",\"fieldParent\":\"expanding\",\"id\":3916,\"interfaceCode\":\"contractPreview\",\"level\":3,\"outerFieldPath\":\"$.data.bizMsg.expanding.prcid\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412955000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"protocolId\",\"fieldName\":\"协议 id\",\"fieldParent\":\"bizMsg\",\"id\":3909,\"innerFieldPath\":\"$.contractId\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"contractPreview\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.protocolId\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412955000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldKey\":\"repaymentMethod\",\"fieldName\":\"还款方式\",\"fieldParent\":\"expanding\",\"id\":3913,\"interfaceCode\":\"contractPreview\",\"level\":3,\"outerFieldPath\":\"$.data.bizMsg.expanding.repaymentMethod\",\"outerFieldType\":\"Integer\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412955000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"reqSn\",\"fieldName\":\"请求流水号\",\"fieldParent\":\"data\",\"id\":3906,\"interfaceCode\":\"contractPreview\",\"level\":1,\"outerFieldPath\":\"$.data.reqSn\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412955000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"salt\",\"fieldName\":\"对称加密 IV\",\"id\":3900,\"interfaceCode\":\"contractPreview\",\"level\":0,\"outerFieldPath\":\"$.salt\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412955000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"sign\",\"fieldName\":\"签名\",\"id\":3902,\"interfaceCode\":\"contractPreview\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412955000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"timestamp\",\"fieldName\":\"毫秒时间戳\",\"fieldParent\":\"data\",\"id\":3907,\"interfaceCode\":\"contractPreview\",\"level\":1,\"outerFieldPath\":\"$.data.timestamp\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412955000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldKey\":\"transactionId\",\"fieldName\":\"授信申请单号\",\"fieldParent\":\"expanding\",\"id\":3920,\"interfaceCode\":\"contractPreview\",\"level\":3,\"outerFieldPath\":\"$.data.bizMsg.expanding.transactionId\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412955000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldKey\":\"version\",\"fieldName\":\"版本\",\"id\":3905,\"interfaceCode\":\"contractPreview\",\"level\":0,\"outerFieldPath\":\"$.version\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412955000}]";
                    if (ParamTypeEnum.RESPONSE.name().equals(paramType)) {
                        str = "[{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldKey\":\"bizMsg\",\"fieldName\":\"业务数据\",\"fieldParent\":\"data\",\"id\":3929,\"interfaceCode\":\"contractPreview\",\"level\":1,\"outerFieldPath\":\"$.data.bizMsg\",\"outerFieldType\":\"Object\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412955000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldKey\":\"data\",\"fieldName\":\"对称加密后的业务数据\",\"id\":3923,\"interfaceCode\":\"contractPreview\",\"level\":0,\"outerFieldPath\":\"$.data\",\"outerFieldType\":\"Object\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412955000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldKey\":\"fileContent\",\"fieldName\":\"协议内容（html）\",\"fieldParent\":\"bizMsg\",\"id\":3931,\"innerFieldPath\":\"$.contractContent\",\"innerFieldType\":\"String\",\"interfaceCode\":\"contractPreview\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.fileContent\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691460502000},{\"channel\":\"DXM\",\"configValue\":\"0\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldKey\":\"fileFormatType\",\"fieldName\":\"文件类型\",\"fieldParent\":\"bizMsg\",\"id\":3930,\"interfaceCode\":\"contractPreview\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.fileFormatType\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691460582000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldKey\":\"icode\",\"fieldName\":\"度小满分配的机构码\",\"id\":3925,\"interfaceCode\":\"contractPreview\",\"level\":0,\"outerFieldPath\":\"$.icode\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412955000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldKey\":\"key\",\"fieldName\":\"对称加密密钥\",\"id\":3921,\"interfaceCode\":\"contractPreview\",\"level\":0,\"outerFieldPath\":\"$.key\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412955000},{\"channel\":\"DXM\",\"configValue\":\"0\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldKey\":\"respCode\",\"fieldName\":\"返回码\",\"fieldParent\":\"data\",\"id\":3926,\"interfaceCode\":\"contractPreview\",\"level\":1,\"outerFieldPath\":\"$.data.respCode\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412955000},{\"channel\":\"DXM\",\"configValue\":\"success\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldKey\":\"respMsg\",\"fieldName\":\"返回信息\",\"fieldParent\":\"data\",\"id\":3927,\"interfaceCode\":\"contractPreview\",\"level\":1,\"outerFieldPath\":\"$.data.respMsg\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412955000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldKey\":\"salt\",\"fieldName\":\"对称加密 IV\",\"id\":3922,\"interfaceCode\":\"contractPreview\",\"level\":0,\"outerFieldPath\":\"$.salt\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412955000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldKey\":\"sign\",\"fieldName\":\"签名\",\"id\":3924,\"interfaceCode\":\"contractPreview\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412955000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"DATE\\\",\\\"method\\\":\\\"currentDate2Long\\\",\\\"handleParam\\\":{},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.DateFieldHandleVo\\\"}\",\"fieldKey\":\"timestamp\",\"fieldName\":\"毫秒时间戳\",\"fieldParent\":\"data\",\"id\":3928,\"interfaceCode\":\"contractPreview\",\"level\":1,\"outerFieldPath\":\"$.data.timestamp\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412955000}]";
                    }
                    return JSON.parseArray(str, ParamsMapConfig.class);
                });

        Mockito.when(interfaceConfigWrapMapper.queryByChannelAndInterfaceTypeAndMethodValue(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691412955000,\"id\":90,\"interfaceCode\":\"contractPreview\",\"interfaceName\":\"协议预览\",\"interfaceType\":\"HTTP_IN\",\"methodField\":\"$.method\",\"methodValue\":\"contractPreview\",\"serviceType\":\"contractPreview\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691412955000,\"useConfig\":true}";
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
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, RouteKey.CONTRACT_PREVIEW);
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, RouteKey.CONTRACT_PREVIEW);
        String requestStr = "{\"data\":{\"reqSn\":\"11111\",\"timestamp\":\"22222\",\"bizMsg\":{\"flowType\":1,\"customerId\":123456654214,\"protocolId\":\"4701\"}}}";
        Request request = configConvert.convertorToRequest(requestStr, ContractPreviewRequest.class);
        System.out.println(JSON.toJSONString(request));
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, DXM.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, RouteKey.CONTRACT_PREVIEW);
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, RouteKey.CONTRACT_PREVIEW);
        String str = "{\"contractContent\":\"<div class=\\\"container typo\\\"><h2 style=\\\"text-align:center\\\"><strong><big>用户注册服务协议1</big></strong></h2>\\n\\n<h2 style=\\\"text-align:center\\\"><strong><big>APP-ZCXY2008V001</big></strong></h2>\\n\\n<p>&nbsp;</p>\\n\\n<p style=\\\"text-align:right\\\">更新日期：2020年8月14日</p>\\n\\n<p style=\\\"text-align:right\\\">生效日期：2020年8月14日</p>\\n\\n<p>&nbsp;</p>\\n\\n<p>一、协议相关术语定义</p>\\n\\n<p>二、本平台服务协议的确认&nbsp;</p>\\n\\n<p>三、本平台为您提供的服务内容&nbsp;</p>\\n\\n<p>四、账户的注册、使用和注销&nbsp;</p>\\n\\n<p>五、使用本平台服务的注意事项&nbsp;</p>\\n\\n<p>六、用户合法使用本平台服务的承诺&nbsp;</p>\\n\\n<p>七、用户权益保障及信息保护&nbsp;</p>\\n\\n<p>八、不可抗力、免责及责任限制&nbsp;</p>\\n\\n<p>九、配套规则和协议&nbsp;</p>\\n\\n<p>十、知识产权的保护&nbsp;</p>\\n\\n<p>十一、违约责任</p>\\n\\n<p>十二、法律适用和管辖</p>\\n\\n<p>十三、通知及送达</p>\\n\\n<p>十四、联系我们</p>\\n\\n<p>十五、其他条款</p>\\n\\n<p>附件一、法律文书送达地址确认书</p>\\n\\n<p>&nbsp;</p>\\n\\n<p>本《用户注册服务协议》是您（以下也称&ldquo;用户&rdquo;）与中禾信融资担保（福建）有限公司（以下也称&ldquo;中禾信&rdquo;）及上海数禾信息科技有限公司（以下也称&ldquo;数禾&rdquo;）就使用中禾信旗下平台（以下也称&ldquo;本平台&rdquo;或&ldquo;平台&rdquo;）产品与服务所达成的协议。</p>\\n\\n<p>&nbsp;</p>\\n\\n<p>一、协议相关术语定义</p>\\n\\n<p>1、本协议：指《用户注册服务协议》。</p>\\n\\n<p>2、运营方（以下也称&ldquo;我们&rdquo;）：指中禾信融资担保（福建）有限公司、上海数禾信息科技有限公司。</p>\\n\\n<p>3、本平台/平台：指由我们运营并管理的电子商务交易平台。包括但不限于还呗APP、还呗网站、微信公众号、小程序等网络平台。</p>\\n\\n<p>4、资金方:&nbsp;指与我们合作的资金出借方，包括但不限于商业银行、信托公司、消费金融公司、小额贷款公司。</p>\\n\\n<p>5、合作方：指与我们合作的相关企业，包括但不限于商城卖家、资金方、增信机构、征信机构、支付机构、清结算银行、金融科技公司、催收公司及其他合作的企业。</p>\\n\\n<p>6、第三方：指除运营方与您之外的所有第三方，包括但不限于我们的合作方、其他未合作的第三方、其他自然人等。</p>\\n\\n<p>二、本平台服务协议的确认</p>\\n\\n<p>1、本协议约定了运营方和用户之间就使用平台产品及服务发生的权利义务关系。</p>\\n\\n<p>2、在您开始使用平台产品及服务之前，请您务必认真阅读并充分理解本协议内容，特别是涉及免除或者限制运营方责任的条款、开通和使用特殊单项服务的条款，我们会以字体加粗的形式提醒您注意相关内容。</p>\\n\\n<p>3、您应当不定期主动了解平台发布的其他公告、通知、说明等文件内容。</p>\\n\\n<p>4、如我们对本协议进行修订，我们将通过本平台公告或站内信的方式提前予以公布，修订后的协议一般在公布后7日生效(若由于监管等规定造成我们相应产品或服务内容紧急调整的，修订后的协议将于公布之日即生效)。若您不同意修订后的协议内容，您有权停止使用相关服务并注销您的账户；双方协商一致的，也可另行变更相关服务和对应协议内容。</p>\\n\\n<p>5、如您为无民事行为能力人（不满八周岁的未成年人）或为限制民事行为能力人，请告知您的监护人，并在您监护人的指导下或由您的监护人阅读本协议和使用我们的服务。若您非中华人民共和国境内（为本协议之目的，不包括香港、澳门特别行政区及台湾地区）用户，您还需同时遵守您所属国家或地区的法律，且需确认，订立并履行本协议不违反您所属、所居住或开展经营活动或其他业务的国家或地区的法律法规。</p>\\n\\n<p>&nbsp;</p>\\n\\n<p>特别提醒：</p>\\n\\n<p>如您对本协议内容或页面提示信息有疑问，请勿进行下一步操作。您可通过本平台的在线客服热线4006816666进行咨询，以便我们为您解释和说明。</p>\\n\\n<p>您通过页面点击同意/确认、或使用平台产品或服务即表示您已同意本协议。当您同意本协议，即意味着您须按照本协议约定使用本平台服务，否则给平台、本平台合作方或本平台其他用户造成损失的，您应当承担相应责任。</p>\\n\\n<p>若您不接受本协议的内容，请勿使用本平台产品。</p>\\n\\n<p>&nbsp;</p>\\n\\n<p>三、本平台为您提供的服务内容</p>\\n\\n<p>1、本平台提供的服务包括但不限于：贷款推荐（即通过我们向资金方借款）、（分期）购物推荐、账单展示、还款提醒等服务，具体服务（内容及名称）以我们与您签订的具体协议和平台展示的服务内容为准。</p>\\n\\n<p>2、我们可能会在平台中集成由第三方提供的产品及服务、链接第三方、展示第三方的标记或内容，我们提供该等集成、链接、展示的目的仅在于向您提供方便，我们对第三方的产品或服务不作任何保证，您应当注意甄别。您在使用上述第三方的任何产品和服务时，需要充分了解该等第三方的条款和规则。一旦您选择接受该第三方提供的服务，则应当遵守与该第三方就服务的约定。</p>\\n\\n<p>3、&nbsp;当您在本平台商城购买商品及/或服务时，请您务必仔细确认所购买商品的品名、价格、数量、型号、规格、尺寸或服务的时间、内容、限制性要求等重要信息，并在下单时核实您的联系地址、联系电话、收货人等信息。如您填写的收货人非您本人，则您理解并同意，该收货人的行为和意思表示产生的法律后果均由您承担。</p>\\n\\n<p>您的购买行为应当基于真实的生活消费需求，不得存在对商品及/或服务实施商业牟利性购买或其他恶意购买、恶意维权等扰乱正常交易秩序的行为。若我们发现您存在上述行为，有权主动关闭交易订单和/或向有权机关报告。</p>\\n\\n<p>尽管商品销售方做出最大的努力，但由于市场变化和各种以商业努力难以控制因素的影响，无法避免您提交的订单信息中出现缺货、价格标示错误等情况，如您所购买的商品出现以上情形，您有权取消订单，销售方亦有权自行取消订单；若您已经付款，则销售方将为您办理退款。</p>\\n\\n<p>4、您可以通过本平台申请分期付款，如果您申请审核失败（如存在借款逾期情况或账户被冻结等情况），我们将无法为您提供分期付款相关服务。</p>\\n\\n<p>5、除本平台提供的贷款推荐服务、分期购物推荐服务等外，您应了解第三方提供的商品或服务（如话费充值、订外卖、订鲜花等）中的信息由第三方服务商提供，且可能存在风险和瑕疵，请您审慎阅读相关信息并判断风险。我们将尽可能保障您在本平台上的合法权益及良好体验，但是鉴于我们无法逐一审查商品及/或服务的信息，无法逐一审查交易所涉及的商品及/或服务的质量、安全以及合法性、真实性、准确性，您应谨慎判断您所选择的第三方服务/商品或实现的结果的安全性、准确性、有效性及其他不确定风险，若您在使用第三方提供的服务过程中引发的任何争议、纠纷及损害，请您自行处理，我们不对此承担任何责任，但是我们会根据需要依法提供必要的协助。</p>\\n\\n<p>&nbsp;</p>\\n\\n<p>四、账户的注册、使用和注销</p>\\n\\n<p>1、账户的注册</p>\\n\\n<p>1.1用户注册条件</p>\\n\\n<p>您注册并使用平台服务时，应当满足如下条件</p>\\n\\n<p>(1)&nbsp;中国大陆公民，年龄十八周岁以上，为具有完全民事权利能力和完全民事行为能力的主体；</p>\\n\\n<p>(2)&nbsp;能够独立进行信息识别及风险判断；</p>\\n\\n<p>(3)&nbsp;平台特殊产品或服务对用户有资质要求的，您还应当满足其他具体条件或完成相应认证流程，否则平台有权决定是否向您提供平台服务。</p>\\n\\n<p>如不具备上述资格，您应立即停止注册程序、停止使用本服务，且我们有权随时终止您的注册进程及终止向您提供服务，您应对注册或使用给我们带来的损失承担全额赔偿责任，且您的监护人（如您为限制民事行为能力的自然人）应承担连带责任。</p>\\n\\n<p>1.2本平台为您提供了注册通道，您有权选择合法的字符组合作为自己的账户名称，并自行设置符合安全要求的密码。您注册时设置的账户信息（包括但不限于账户名称、密码、其他身份认证信息等）是您用以登录本平台，并以注册用户身份使用产品或接受服务的凭证。</p>\\n\\n<p>&nbsp;&nbsp;1.3请您注意，当您完成本平台账户注册后，您可使用本平台账户登录运营方旗下的其他平台。本平台账号同时也是运营方旗下其他平台的账号。</p>\\n\\n<p>&nbsp;</p>\\n\\n<p>2、账户的使用</p>\\n\\n<p>2.1本平台的注册账户仅限您本人使用，禁止您将账户赠与、出借、出租或售卖给他人持有或使用。如果运营方发现或者有理由怀疑使用您账户的主体并非本人，运营方有权在未经通知的情况下，暂停或终止向您账户的使用者提供服务，并有权注销该账户，而无需因此向您或使用者承担法律责任。由前述账户注销带来的包括并不限于您通讯中断、您资料和信息清空等损失由您自行承担。</p>\\n\\n<p>2.2您有责任维护个人账户、密码的安全性与保密性，您对注册账户发出指令所从事的一切活动负全部责任，包括修改数据、发表言论、产品交易以及其他在本平台上的操作行为。因此，您应高度重视对账户与密码的保密，若发现他人未经许可使用该账户或发生任何问题时立即通知运营方，运营方将尽力配合您防止账户被盗、丢失等情况造成的影响。您明确，若您没有提供您个人有效身份证件或者您提供的个人有效身份证件与所注册的身份信息不一致的，我们有权拒绝您的上述请求。其次由于运营方处理相关事项需要一定时间，运营方采取合理补救措施之前，您账户发出的所有指令所产生的法律后果均由您自行承担。</p>\\n\\n<p>2.3您账户在丢失或遗忘密码后，可通过平台提供的找寻密码、挂失等服务及时寻回密码或终止账户活动。您应尽可能设置提升账户安全性的个人密码。您明确，运营方仅通过您提供的信息对您的身份进行认证和识别，如您信息被他人冒用或盗用而产生的任何损失，运营方不承担任何责任。</p>\\n\\n<p>2.4在注册和/或使用本服务期间，本平台的部分产品、单项服务需您完成实名身份认证方能选购。当您使用该类服务时，须按照用户个人信息保护政策及平台的流程要求提供身份信息并完成相关认证。具体认证要求以平台届时发布或展示的认证说明、流程指引等文件为准。您应提供您自身的真实、完整、有效的身份资料和信息及其他相关信息（包括但不限于电子邮件地址、联系电话、联系地址、邮政编码、征信信息等）。并保证自您注册之时起至您使用本服务期间，您所提交的所有前述信息真实、准确、完整，且是最新的，若您提供的身份信息发生变化，请您及时更新。若您违反上述保证，我们有权终止为您提供所有产品和/或服务及软件，并有权对您的账户采取包括但不限于警告、限制或禁止使用账户全部或部分功能、删除账户及相关信息、封号甚至注销的处理措施，由于您未提供真实的身份信息或未及时更新信息导致的任何损失，由您自行承担责任，我们不对此承担任何责任。</p>\\n\\n<p>2.5&nbsp;若我们认为您的账户存在异常，我们有权要求您提供充分证据证明自己系该账户所有人且与注册的身份信息一致。必要时，我们将向您索取有关证件的原件、复印件、影印件等，以核实您提供信息的真实性。一旦发现您提供的个人信息存在虚假、无效、不完整和/或不准确等情形，我们有权采取删除相关信息、要求您重新提供和/或暂停提供相关服务等措施。</p>\\n\\n<p>2.6如因您未及时更新资料，导致本服务无法正常提供，您不得以此作为取消交易或拒绝还款的理由，本服务涉及的各合作方亦不承担任何责任，所有后果由您承担。</p>\\n\\n<p>2.7您充分理解并同意，若我们依照国家法律法规或相关业务规则限制、冻结或注销您的账户，可能会导致您账户下的相关信息被删除，以及相关权益的丧失，该等损失由您自行承担，我们对此不承担任何责任。</p>\\n\\n<p>&nbsp;</p>\\n\\n<p>3、账户的注销</p>\\n\\n<p>3.1在您需要终止使用本平台服务时，您可以依照页面提示申请注销您本人的用户标识或账户，请您知悉：</p>\\n\\n<p>您可查看&nbsp;&ldquo;本平台&mdash;&mdash;我&mdash;&mdash;账户与安全&mdash;&mdash;注销账户&nbsp;&rdquo;的要求和说明，之后您可通过联系在线客服（首页&mdash;&mdash;右上角信息图标&mdash;&mdash;右上角在线客服）或联系电话客服4006816666，向其提出注销申请。</p>\\n\\n<p>3.2您申请注销的用户标识或账户应满足处于正常状态的前提，即您的用户标识或账户的信息是最新、完整、正确的，且用户标识或账户未被采取止付、有权机关冻结等限制措施。如您是企业用户，申请注销的账户有关联账户的，在前述关联账户被注销前，该账户不得被注销。</p>\\n\\n<p>3.3为了保障您的账户安全，当您申请注销时我们需要对您的身份进行核实。</p>\\n\\n<p>3.4为了维护您和其他用户的合法利益，在您申请注销用户标识或账户时，我们会进行风险审查，您的用户标识或账户应当不存在未完结交易或其他未了结的权利义务，且不存在其他因注销可能引发纠纷的情况。如您的账户有未还款项，请您在注销前先将您的账户下需还贷款还清。</p>\\n\\n<p>3.5发生下列情形之一的，我们可能会注销或冻结您的用户账户：</p>\\n\\n<p>（1）违反法律法规，利用本平台帐户从事违法犯罪活动；</p>\\n\\n<p>（2）违反相关业务规则、本平台交易规则，如超出借款资金用途范围使用借款等情形；</p>\\n\\n<p>（3）根据本协议其他约定需被注销用户标识或账户的。</p>\\n\\n<p>3.6用户标识或账户注销后，您将无法使用我们的服务，双方的权利义务终止（本协议另有约定不得终止的或依其性质不能终止的除外），同时还可能产生如下结果：</p>\\n\\n<p>（1）与用户标识或账户关联的权益（如优惠券等）均将作废；</p>\\n\\n<p>（2）如您在注销用户标识或账户前存在违约、侵权等不当行为或未完结合同的，您仍应承担相应责任；</p>\\n\\n<p>（3）一旦注销成功，账户记录、账户功能等将无法提供或恢复。</p>\\n\\n<p>3.7&nbsp;您应知悉在您终止或注销账户操作全部完成前，您应当为您账户的行为承担全部法律责任。</p>\\n\\n<p>3.8&nbsp;请您注意，当您注销本平台账户时，您将无法再使用本平台账户登录运营方旗下其他平台，无法再享受运营方旗下其他平台所提供的服务。您注销本平台账户的操作意味着您决定放弃您在运营方旗下其他平台内的全部权益。</p>\\n\\n<p>&nbsp;</p>\\n\\n<p>五、使用本平台服务的注意事项&nbsp;</p>\\n\\n<p>1、&nbsp;&nbsp;&nbsp;&nbsp;信息服务使用规则</p>\\n\\n<p>1.1您可参与评论、交易、话题讨论等活动。具体活动内容及活动规则由平台另行说明或通过具体活动流程进行规定。运营方不保证您注册完成后可参与所有平台产品交易或享受所有平台服务。</p>\\n\\n<p>1.2运营方致力维护平台文明、理性、友善、高质量的信息及意见交流，并不断加强相应的信息安全管理能力、完善平台使用规则、提高产品服务体验、切实履行社会责任、遵守国家法律法规、尊重公民合法权益、及尊重社会公序良俗。</p>\\n\\n<p>1.3如运营方要求，您在参与特定产品交易或享受特定服务时，应当完成身份认证，否则您可能无法使用相关服务，因您未使用自身真实身份进行认证，由此产生的损失的由您自行承担。</p>\\n\\n<p>1.4您完成注册或实名认证后，应当遵守法律法规、社会公序良俗及平台的使用规则等文明使用本平台服务。</p>\\n\\n<p>1.5&nbsp;&nbsp;&nbsp;&nbsp;您不得发表、转载、传播下列信息：</p>\\n\\n<p>(1)&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;反对宪法确定的基本原则的；</p>\\n\\n<p>(2)&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;危害国家安全，泄露国家秘密，颠覆国家政权，破坏国家统一的；</p>\\n\\n<p>(3)&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;损害国家荣誉和利益的；</p>\\n\\n<p>(4)&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;煽动民族仇恨、民族歧视，破坏民族团结的；</p>\\n\\n<p>(5)&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;煽动地域歧视、地域仇恨的；</p>\\n\\n<p>(6)&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;破坏国家宗教政策，宣扬邪教和迷信的；</p>\\n\\n<p>(7)&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;散布谣言，扰乱社会秩序、破坏社会稳定的；</p>\\n\\n<p>(8)&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;散布淫秽、色情、赌博、暴力、凶杀、恐怖或者教唆犯罪的；</p>\\n\\n<p>(9)&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;侮辱或者诽谤他人，侵害他人合法权益的；</p>\\n\\n<p>(10)&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;对他人进行暴力恐吓、威胁，实施人肉搜索的；</p>\\n\\n<p>(11)&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;未获得未满18周岁未成年人法定监护人的书面同意，传播该未成年人的隐私信息的；</p>\\n\\n<p>(12)&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;散布污言秽语，损害社会公序良俗的；</p>\\n\\n<p>(13)&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;侵犯他人知识产权的；</p>\\n\\n<p>(14)&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;散布商业广告，或类似的商业招揽信息；</p>\\n\\n<p>(15)&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;使用本网站常用语言文字以外的其他语言文字评论的；</p>\\n\\n<p>(16)&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;与所评论的信息毫无关系的；</p>\\n\\n<p>(17)&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;所发表的信息毫无意义的，或刻意使用字符组合以逃避技术审核的；</p>\\n\\n<p>(18)&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;法律、法规和规章禁止传播的其他信息。</p>\\n\\n<p>1.6&nbsp;若您违反上述承诺，运营方将视情况采取预先警示、拒绝登录、拒绝发布、拒绝交易、删除信息、短期禁止发布/交易直至永久关闭账户等管理措施。对涉嫌违法犯罪的跟帖评论将保存在案、并在接受有关政府部门调查时如实报告。</p>\\n\\n<p>&nbsp;</p>\\n\\n<p>2、&nbsp;&nbsp;&nbsp;&nbsp;产品交易服务使用规则</p>\\n\\n<p>2.1&nbsp;运营方将根据自身发展需要及您的需求，不时推出新的金融或其他类型的产品交易服务，您可根据平台要求参与相关产品交易。在您完成注册后或者在您申请本平台相应服务中断后，运营方为了解您在本平台使用产品交易的服务体验以及服务中断的原因，以便未来为您提供更优质的服务，可能会通过您注册所使用的电话号码通过短信或电话的方式与您进行沟通，还请您注意接听来电或查收相应信息。</p>\\n\\n<p>与此同时为了向您提供服务以及避免您错过我们的优惠活动，我们可能通过站内信、联系电话、手机短信、电子邮件或电子信息等多种方式向您发送、展示广告或其他信息（包括商业与非商业信息）。</p>\\n\\n<p>2.2中禾信或合作方为您提供交易或其他相关服务时，可能向您收取一定的利息或费用，届时您应当依据与中禾信、合作方的相关协议履行缴费义务，否则您可能承担相应违约或赔偿责任。</p>\\n\\n<p>2.3&nbsp;您承诺您在平台交易及缴纳的资金均来源合法，且具有完全的处分权，因资金权属或合法性瑕疵给运营方或平台合作方造成损失的，您应当承担赔偿责任。</p>\\n\\n<p>&nbsp;</p>\\n\\n<p>六、用户合法使用本平台服务的承诺&nbsp;</p>\\n\\n<p>1、您在使用本平台任意功能时，应当遵守中华人民共和国的法律及平台的相关协议、产品服务说明或平台展示及发布的其他相关使用规则。您不得利用本平台从事违反法律法规、政策或侵犯他人合法权益的行为。</p>\\n\\n<p>2、您不得使用未经运营方授权或许可的任何插件、外挂或第三方工具对本平台产品的正常运行进行干扰、破坏、修改或施加其他影响。</p>\\n\\n<p>3、您不得利用或针对本平台产品进行任何危害计算机网络安全的行为，包括但不限于：使用未经许可的数据或进入未经许可的服务器/账户；未经允许进入公众计算机网络或者他人计算机系统并删除、修改、增加存储信息；未经许可，企图探查、扫描、测试本平台产品系统或网络的弱点或其它实施破坏网络安全的行为；企图干涉、破坏本平台产品系统或网站的正常运行，故意传播恶意程序或病毒以及其他破坏干扰正常网络信息服务的行为；伪造TCP/IP数据包名称或部分名称。</p>\\n\\n<p>4、在任何情况下，如果运营方有理由认为您的任何行为违反或可能违反上述约定的，运营方可在任何时候不经任何事先通知删除该类信息，并终止向您提供服务。您的前述行为给运营方造成损失的，运营方有权要求您进行赔偿。</p>\\n\\n<p>5、对于您在平台上发布的所有信息您应享有完全的处分权，否则因此给其他权利人造成损害的，运营方有权根据权利人请求删除相关信息；禁止您进行相关行为；暂停、终止为您服务；及向权利人或监管机关提供与您相关的身份信息、行为信息、交易信息等。由于运营方的上述行为给您造成的损失，由您自行承担。</p>\\n\\n<p>6、若您违反国家法律法规或本协议、平台其他交易规则的约定或您侵害他人任何权利因而衍生或导致任何第三人向运营方提出任何索赔或请求，包括但不限于诉讼费用、律师费用、差旅费用、和解金额、罚款或生效法律文书中规定的损害赔偿金额、软件使用费等而给运营方造成损失的，运营方有权要求您赔偿全部损失并消除影响。</p>\\n\\n<p>&nbsp;</p>\\n\\n<p>七、用户权益保障及信息保护&nbsp;</p>\\n\\n<p>1、我们重视保护您的个人信息。我们将按照本协议及《<a href=\\\"https://pm.m.fenqile.com/html/protocol/personal_privacy.html\\\" rel=\\\"noopener noreferrer\\\" target=\\\"_blank\\\">用户个人信息保护政策</a>》、《个人信息查询及使用授权书》等相关协议的规定收集、使用、储存和分享您的个人信息。本协议对个人信息保护相关内容未做明确说明的，均以《<a href=\\\"https://pm.m.fenqile.com/html/protocol/personal_privacy.html\\\" rel=\\\"noopener noreferrer\\\" target=\\\"_blank\\\">用户个人信息保护政策</a>》、《个人信息查询及使用授权书》的内容为准。</p>\\n\\n<p>请您注意，您在注册平台账户或使用本平台服务的过程中，如未按照《用户个人信息保护政策》及平台要求提供相关信息，则您可能无法使用本平台的相关服务。因此给您造成的损失由您自行承担。</p>\\n\\n<p>2、您可通过平台提供的途径浏览、修改已提交的个人身份信息。</p>\\n\\n<p>3、您在注册或身份认证过程中提交的信息发生变更时，应当在该等信息变更后三日内通过平台提供的途径对相关信息进行修订，以保证平台、提供平台服务的合作方可将产品服务信息、交易通知等信息发送给您。因您未及时更新通讯信息或其他信息给您造成的损失，由您自行承担。</p>\\n\\n<p>4、运营方将使用符合业界标准的安全防护措施保护您的个人信息免受未经授权的访问、使用或披露。但您同时明白，鉴于网络的开放性以及技术限制，运营方无法防范全部信息泄露风险，非因运营方物理、技术、或管理防护设施遭到破坏导致您信息泄漏的，运营方不承担责任。</p>\\n\\n<p>5、若不幸发生个人信息安全事故后，运营方将按照法律法规的要求，及时向您告知：安全事故的基本情况和可能的影响、运营方已采取或将要采取的处置措施、您可自主防范和降低风险的建议、对您的补救措施等。运营方将及时将事件相关情况以邮件、信函、电话、推送通知任一方式告知您，难以逐一告知个人信息主体时，运营方会采取合理、有效的方式发布公告。</p>\\n\\n<p>6、我们不会将您的个人信息转移或披露给任何第三方，除非：</p>\\n\\n<p>6.1根据法律法规、司法机关或政府主管部门、合法设立的行业协会的要求；</p>\\n\\n<p>6.2根据政府主管部门要求向中国人民银行金融信用信息基础数据库和中国人民银行批准设立的从事个人征信业务的机构报送您的个人信息、交易信息和信用信息；</p>\\n\\n<p>6.3依据《用户个人信息保护政策》、《个人信息查询及使用授权书》或其他相关协议规则可以转移或披露给任何第三方的情形。</p>\\n\\n<p>6.4为维护第三人合法利益，若在您使用平台服务的过程中侵害了其他主体权利，运营方可以应相关受害人维护其合法权利的要求向其披露、共享您必要的个人信息。</p>\\n\\n<p>7、请您注意，在您使用本平台过程中应保护自己的各类信息。您保管不善或自行披露隐私信息导致您损失的，运营方不承担责任。</p>\\n\\n<p>8、您同意，运营方有权按照《用户个人信息保护政策》约定自行收集、使用、处理、共享、转让、公开、保存您在平台的操作信息，同时可以通过合法手段从社会公开渠道获取您的其他信息，并利用前述信息进行分析、整合。</p>\\n\\n<p>&nbsp;</p>\\n\\n<p>八、不可抗力、免责及责任限制&nbsp;</p>\\n\\n<p>1、鉴于网络服务的特殊性，同时为了符合最新的法律法规的规定，运营方为了服务整体运营的需要，有权在公告通知后，不定期地修改、中断、中止或终止本平台产品内的各项服务，为保障您的合法权益，请您在收到更新通知后及时关注更新动态。若在我们通知您后，由于您自身原因未注意到上述产品、服务的修改、中断、终止，由此造成的损失由您自己承担。</p>\\n\\n<p>2、如果由于我们及相关第三方的设备、系统故障或缺陷、病毒、黑客攻击、网络故障、网络中断、地震、台风、水灾、海啸、雷电、火灾、瘟疫、流行病（疫情）、战争、恐怖主义、敌对行为、暴动、罢工、交通中断、停止供应主要服务、电力中断、经济形势严重恶化、监管政策变更或其它类似事件，致使我们未能履行本协议或履行本协议不符合规定，不构成我们违约。</p>\\n\\n<p>3、您理解并同意，我们会尽最大努力向您提供服务、确保服务的连贯性和安全性；但我们不能保证所提供的服务毫无瑕疵，也无法随时预见和防范法律、技术以及其他风险，包括但不限于不可抗力、病毒、木马、黑客攻击、系统不稳定、第三方服务瑕疵、政府行为等原因可能导致的服务中断、数据丢失以及其他的损失和风险。基于不可抗力或意外事件给您造成的损失，我们不承担相应责任。</p>\\n\\n<p>4、我们的部分服务可能链接到由第三方所有、控制或者运营的其他网站（&ldquo;第三方网站&rdquo;）。我们无法保证第三方网站上的信息的真实性和有效性。您确认按照第三方网站的注册协议而非本注册协议使用第三方网站，第三方网站的内容、产品、广告和其他任何信息均由您自行判断并承担风险。</p>\\n\\n<p>&nbsp;</p>\\n\\n<p>5、在适用法律允许的最大范围内，我们不就因用户使用本平台产品和/或服务及软件引起的，或在任何方面与本平台产品和/或服务及软件有关的任何意外的、非直接的、特殊的、或间接的损害或请求（包括但不限于因人身伤害、因未能履行包括诚信或合理谨慎在内的任何责任、因过失及因任何其他金钱上的损失或其他损失而造成的损害赔偿）承担任何责任。</p>\\n\\n<p>6、请您注意，对于下列情况，我公司有权随时中断或终止向您提供本协议项下的服务而无需对您或任何第三方承担任何责任：</p>\\n\\n<p>6.1您违反法律法规国家政策或本协议中规定的使用规则；</p>\\n\\n<p>6.2您传送的信息违反国家法律或者政策的规定；</p>\\n\\n<p>6.3您将本服务用于任何非法目的或以任何非法方式使用本服务；</p>\\n\\n<p>6.4您通过本服务从事侵害他人合法利益之行为。</p>\\n\\n<p>7、请您注意，基于上述原因在本平台具体服务变更、中断、终止后您的相关交易及信息处理，届时由平台公布规则或由您与平台另行协商确认。</p>\\n\\n<p>&nbsp;</p>\\n\\n<p>九、配套规则和协议&nbsp;</p>\\n\\n<p>为了更好地使用本平台服务，您还需要阅读并遵守《用户个人信息保护政策》以及本平台网站公示的其他规则。前述协议或规则的部分条款被认定无效的，不影响其他内容的效力。</p>\\n\\n<p>&nbsp;</p>\\n\\n<p>十、知识产权的保护&nbsp;</p>\\n\\n<p>1、涉及我们知识产权的保护</p>\\n\\n<p>1.1我们的所有内容，包括但不限于文本、数据、图片、音频、视频、源代码和其他所有信息，均由我们享有知识产权。未经我们事先书面同意，您或其他任何人不得复制、改编、传播、公布、展示或以任何其他方式侵犯我们的知识产权。</p>\\n\\n<p>1.2我们提供本服务时所依托的软件著作权、专利权、商标权及其他知识产权均归我们所有。</p>\\n\\n<p>1.3您不得从事下列行为：</p>\\n\\n<p>1.3.1删除本平台产品和/或服务软件及其副本上关于著作权的信息。</p>\\n\\n<p>1.3.2对本平台产品和/或服务软件进行反向工程、反向汇编、反向编译，或者以其他方式尝试发现软件的源代码。</p>\\n\\n<p>1.3.3对我们享有知识产权的内容进行使用、出租、出借、复制、修改、链接、转载、汇编、发表、出版、建立镜像站点等。</p>\\n\\n<p>1.3.4对本平台产品和/或服务软件或者软件运行过程中释放到任何终端内存中的数据、软件运行过程中客户端与服务器端的交互数据，以及软件运行所必需的系统数据，进行复制、修改、增加、删除、挂接运行或创作任何衍生作品，形式包括但不限于使用插件、外挂或非经我们授权的第三方工具/服务接入软件和相关系统。</p>\\n\\n<p>1.3.5通过修改或伪造本平台产品和/或服务软件运行中的指令、数据等任何方式，增加、删减、变动软件的功能或运行效果，或者将用于上述用途的软件、方法进行运营或向公众传播，无论这些行为是否为商业目的。</p>\\n\\n<p>1.3.6通过非我们开发、授权的第三方软件、插件、外挂、系统、设备等任何方式，登录或使用本平台产品和/或服务及软件，或制作、发布、传播非本平台开发、授权的用于登录或使用本平台产品和/或服务及软件的第三方软件、插件、外挂、系统、设备等。</p>\\n\\n<p>2、涉及第三方知识产权的保护</p>\\n\\n<p>2.1未经相关权利人同意，您不得对本平台的产品和服务涉及的相关网页、应用、软件等产品进行反向工程、反向汇编、反向编译等。</p>\\n\\n<p>2.2您在使用本平台产品和服务时发表上传的文字、图片、视频、软件以及表演等您原创的信息，此知识产权归属您，但您的发表、上传行为表明您授权运营方有权使用上述信息。运营方可将上述信息在本平台运营中使用，也可以由运营方授权给合作方使用。</p>\\n\\n<p>2.3您应保证，在使用运营方的产品和服务时上传的文字、图片、视频、软件以及表演等的信息不侵犯任何第三方知识产权。否则，运营方有权移除该侵权信息，并对此不负任何责任。前述第三方提出权利主张，您应自行承担责任，并赔偿运营方因此而遭受的所有损失。</p>\\n\\n<p>2.4如因您的侵权行为导致运营方向第三方承担责任的，运营方在履行相关赔偿义务后，有权向您追偿。</p>\\n\\n<p>2.5本平台上发布的任何信息、资讯、评论、图片等信息，除非特别说明，相关知识产权均归属于运营方或其他权利人，非经权利人允许，您不得擅自复制、转载、使用或进行其他侵害权利人的行为，否则权利人及运营方有权向您追究侵权责任。</p>\\n\\n<p>&nbsp;</p>\\n\\n<p>十一、违约责任</p>\\n\\n<p>1、违约认定</p>\\n\\n<p>发生如下情形之一的，视为您违约:</p>\\n\\n<p>1.1使用本平台产品和/或服务及软件时违反相关法律法规规定的；</p>\\n\\n<p>1.2违反本协议或本平台规则及其他相关补充协议约定的。</p>\\n\\n<p>2、违约处理措施</p>\\n\\n<p>如您构成违约，您应承担如下违约责任:</p>\\n\\n<p>2.1我们有权采取取消订单、拒绝提供服务、冻结或关闭您的本平台账户等措施；</p>\\n\\n<p>2.2如您的行为致使我们或我们的股东、实际控制人、员工、任意第三方承受任何损失，您应向受损失的一方做出全额赔偿。</p>\\n\\n<p>2.3本协议、平台规则及法律法规规定的其他违约责任。</p>\\n\\n<p>3、涉及犯罪行为</p>\\n\\n<p>如您的行为涉嫌违法犯罪的，我们有权向司法机关检举报案。</p>\\n\\n<p>&nbsp;</p>\\n\\n<p>十二、法律适用和管辖</p>\\n\\n<p>本协议的订立、执行和解释及争议的解决均应适用中国法律。若本协议之任何规定因与中华人民共和国法律抵触而无效，则这些条款将尽可能接近本协议原条文意旨重新解析，且本协议其它规定仍应具有完整的效力及效果。若您与运营方因本协议发生争议的，双方同意将争议提交至本协议签订地上海市浦东新区有权管辖的法院诉讼解决。</p>\\n\\n<p>&nbsp;</p>\\n\\n<p>十三、通知及送达</p>\\n\\n<p>1、通知方式：本协议条款及任何其他的协议、告示或其他关于您使用本服务账户及服务的通知，您同意我公司使用电子方式或通过向您在注册时预留的通讯地址邮寄文件资料的方式通知您。电子方式包括但不限于以电子邮件方式、站内信方式、或于本网站或者合作网站上公布、或无线通讯装置通知等方式。</p>\\n\\n<p>2、送达：您在使用本服务的过程中所涉及到的通知如以公示方式做出，一经在本网站公示即视为已经送达。除此之外，其他向您个人发布的具有专属性的通知将由本网站在您注册时或者注册后变更用户信息时向本网站提供的电子邮箱、通讯地址或用户注册后在本网站绑定的手机号码发送，一经发送即视为已经送达。请您密切关注您的电子邮箱、注意接收邮寄至通讯地址的邮件以及手机中的短信信息。因信息传输等原因导致您未在前述通知发出当日收到该等通知的，或者因您没有尽到应有的关注义务而导致您未能及时查看该等通知的，我公司不承担责任。</p>\\n\\n<p>3、通知内容：您同意我公司利用您提供的联系方式与您联络并向您传递相关的信息，包括但不限于行政管理方面的通知、产品信息、合同履行过程中的通知、债权转让通知、有关您使用本网站的通讯以及针对性的广告。</p>\\n\\n<p>&nbsp;</p>\\n\\n<p>十四、联系我们</p>\\n\\n<p>如果您对有任何疑问、意见或建议，通过&ldquo;本平台&rdquo;APP联系本平台的在线电子客服。您可通过本平台APP&ldquo;首页&rarr;我的消息（页面右上角）&rarr;在线客服&rdquo;，也可通过本平台APP&ldquo;我&rarr;意见反馈&rdquo;或直接拨打本平台的在线客服热线4006816666向运营方反馈意见。</p>\\n\\n<p>&nbsp;</p>\\n\\n<p>十五、其他条款</p>\\n\\n<p>本协议以电子合同方式生成并保存，您通过平台设定的签署流程确认本协议后，本协议即生效。您同意本协议及您在使用平台产生的所有数据信息均由运营方采集并保存。您需要时，可向运营方申请提取相关信息，因此产生的费用由您自行承担。</p>\\n\\n<p>由于网络技术及您使用平台终端设备的限制，您更换终端设备及其他硬件、软件设备时，运营方可能无法获取您的全部使用信息及行为记录，由此可能产生的后果，由您自行承担。</p>\\n\\n<p>&nbsp;</p>\\n\\n<p>附件一：</p>\\n\\n<p>&nbsp;</p>\\n\\n<p>法律文书送达地址确认书</p>\\n\\n<p>&nbsp;</p>\\n\\n<p>1.&nbsp;本人同意与中禾信融资担保（福建）有限公司、上海数禾信息科技有限公司在线订立《用户注册服务协议》（以下以下也称&ldquo;本协议&rdquo;），对于因本协议争议引起的任何纠纷，本人声明司法机关（包括但不限于人民法院）可以手机短信、电子邮件等现代通讯方式或者邮寄方式向本人送达包括判决书、裁定书、调解书在内的各种法律文书及相关文件。</p>\\n\\n<p>2．本人指定接收法律文书的手机号码或者电子邮箱为本人在中禾信融资担保（福建）有限公司、上海数禾信息科技有限公司运营管理的平台（包括还呗APP、网站等，以下也称&ldquo;平台&rdquo;）的注册账户或者申请、使用相关服务绑定的手机号码或者电子邮箱，司法机关向该等手机号码、电子邮箱发出法律文书即视为送达。</p>\\n\\n<p>3.&nbsp;本人指定邮寄地址为本人的户籍地址或本人在平台留存的本人通讯地址、收货地址和住址。</p>\\n\\n<p>4.&nbsp;本人同意司法机关可采取以上一种或多种送达方式向本人送达法律文书，送达时间以上述送达方式中最先送达的为准。</p>\\n\\n<p>5.&nbsp;本人确认上述送达方式适用于包括一审、二审、再审、执行和督促程序（含支付令）在内的各个司法阶段。</p>\\n\\n<p>6.&nbsp;本人承诺如送达地址有变化，本人将及时告知变更后的送达地址。</p>\\n\\n<p>7.&nbsp;本人已阅读并理解本确认书的所有条款，并保证送达地址的准确性和有效性。如因本人提供的送达地址不准确，或者未能及时通知变更后的地址和联系方式，致使法律文书无法送达或未及时送达，本人自行承担由此可能产生的法律后果。</p></div>\",\"title\":\"用户注册服务协议\"}";
        Object o = configConvert.convertToDto(JSON.parseObject(str, ContractPreviewResponse.class));
        System.out.println(JSON.toJSONString(o));
    }

}
