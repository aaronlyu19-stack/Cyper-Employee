package cn.caijiajia.channelcore.openapi.convert.dxm.credit;

import cn.caijiajia.channelcore.config.constants.ParamTypeEnum;
import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.conver.CommonConvertor;
import cn.caijiajia.channelcore.config.conver.ConfigConvert;
import cn.caijiajia.channelcore.config.conver.access.AccessConvertor;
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
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.access.AccessExtendRequest;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.filedhandle.dxm.DxmAccessFieldHandleServiceImpl;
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
import static cn.caijiajia.channelcore.enums.ParamConfigChannel.DXM;

/**
 * @author wuxiaoxing
 * @date 2023/6/14 10:18
 */
public class DxmAccessConvertTest {

    @InjectMocks
    private ConfigConvert configConvert;
    @Spy
    private AccessConvertor accessConvertor;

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

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        Map<String, CommonConvertor> commonConvertorMap = Maps.newHashMap();
        commonConvertorMap.put(RouteKey.ACCESS, accessConvertor);
        ReflectionTestUtils.setField(configConvert, "commonConvertorMap", commonConvertorMap);

        ReflectionTestUtils.setField(accessConvertor, "paramHandleService", paramHandleService);
        Map<String, IConvertService> convertServiceMap = Maps.newHashMap();
        ReflectionTestUtils.setField(accessConvertor, "convertServiceMap", convertServiceMap);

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
        ReflectionTestUtils.setField(paramMapService, "fieldHandleServiceMap", fieldHandleServiceMap);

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
                    String str = "[{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldKey\":\"alg\",\"fieldName\":\"加密算法\",\"id\":2939,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.alg\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691980614000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldKey\":\"bizMsg\",\"fieldName\":\"业务数据\",\"fieldParent\":\"data\",\"id\":2943,\"interfaceCode\":\"access\",\"level\":1,\"outerFieldPath\":\"$.data.bizMsg\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"bizType\",\"fieldName\":\"具体业务类型\",\"id\":2938,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.bizType\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"data\",\"fieldName\":\"对称加密后的业务数据\",\"id\":2936,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.data\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"icode\",\"fieldName\":\"度小满分配的机构码\",\"id\":2933,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.icode\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"ACCESS\\\",\\\"method\\\":\\\"splitMd5\\\",\\\"handleParam\\\":{\\\"splitString\\\":\\\"$.data.bizMsg.prcidPhoneMd5\\\",\\\"splitIndex\\\":0},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AccessFieldHandleVo\\\"}\",\"fieldKey\":\"identityMd5\",\"fieldName\":\"身份证号（MD5）\",\"fieldParent\":\"bizMsg\",\"id\":2946,\"innerFieldPath\":\"$.idNoMd5\",\"innerFieldType\":\"String\",\"interfaceCode\":\"access\",\"level\":2,\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692180853000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"key\",\"fieldName\":\"对称加密密钥\",\"id\":2934,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.key\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"ACCESS\\\",\\\"method\\\":\\\"splitMd5\\\",\\\"handleParam\\\":{\\\"splitString\\\":\\\"$.data.bizMsg.prcidPhoneMd5\\\",\\\"splitIndex\\\":1},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AccessFieldHandleVo\\\"}\",\"fieldKey\":\"mobileMd5\",\"fieldName\":\"手机号（MD5）\",\"fieldParent\":\"bizMsg\",\"id\":2945,\"innerFieldPath\":\"$.mobileMd5\",\"innerFieldType\":\"String\",\"interfaceCode\":\"access\",\"level\":2,\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1692180853000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"prcidPhoneMd5\",\"fieldName\":\"身份证号+手机号MD5\",\"fieldParent\":\"bizMsg\",\"id\":2944,\"interfaceCode\":\"access\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.prcidPhoneMd5\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"reqSn\",\"fieldName\":\"请求流水号\",\"fieldParent\":\"data\",\"id\":2941,\"interfaceCode\":\"access\",\"level\":1,\"outerFieldPath\":\"$.data.reqSn\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"salt\",\"fieldName\":\"对称加密 IV\",\"id\":2935,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.salt\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"sign\",\"fieldName\":\"签名\",\"id\":2937,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"timestamp\",\"fieldName\":\"毫秒时间戳\",\"fieldParent\":\"data\",\"id\":2942,\"interfaceCode\":\"access\",\"level\":1,\"outerFieldPath\":\"$.data.timestamp\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldKey\":\"version\",\"fieldName\":\"版本\",\"id\":2940,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.version\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000}]";
                    if (ParamTypeEnum.RESPONSE.name().equals(paramType)) {
                        str = "[{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldKey\":\"bizMsg\",\"fieldName\":\"业务数据\",\"fieldParent\":\"data\",\"id\":2955,\"interfaceCode\":\"access\",\"level\":1,\"outerFieldPath\":\"$.data.bizMsg\",\"outerFieldType\":\"Object\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"ACCESS\\\",\\\"method\\\":\\\"canLoanConvert\\\",\\\"handleParam\\\":{\\\"result\\\":\\\"$.result\\\",\\\"reasonCode\\\":\\\"$.reasonCode\\\",\\\"reasonMsg\\\":\\\"$.reasonMsg\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AccessFieldHandleVo\\\"}\",\"fieldKey\":\"checkResult\",\"fieldName\":\"结果\",\"fieldParent\":\"bizMsg\",\"id\":2956,\"interfaceCode\":\"access\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.checkResult\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldKey\":\"data\",\"fieldName\":\"对称加密后的业务数据\",\"id\":2949,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.data\",\"outerFieldType\":\"Object\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldKey\":\"icode\",\"fieldName\":\"度小满分配的机构码\",\"id\":2951,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.icode\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldKey\":\"key\",\"fieldName\":\"对称加密密钥\",\"id\":2947,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.key\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"ACCESS\\\",\\\"method\\\":\\\"reasonCodeConvert\\\",\\\"handleParam\\\":{\\\"result\\\":\\\"$.result\\\",\\\"reasonCode\\\":\\\"$.reasonCode\\\",\\\"reasonMsg\\\":\\\"$.reasonMsg\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AccessFieldHandleVo\\\"}\",\"fieldKey\":\"reasonCode\",\"fieldName\":\"原因码\",\"fieldParent\":\"bizMsg\",\"id\":2957,\"interfaceCode\":\"access\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.reasonCode\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"ACCESS\\\",\\\"method\\\":\\\"reasonMsgConvert\\\",\\\"handleParam\\\":{\\\"result\\\":\\\"$.result\\\",\\\"reasonCode\\\":\\\"$.reasonCode\\\",\\\"reasonMsg\\\":\\\"$.reasonMsg\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AccessFieldHandleVo\\\"}\",\"fieldKey\":\"reasonMsg\",\"fieldName\":\"原因\",\"fieldParent\":\"bizMsg\",\"id\":2958,\"interfaceCode\":\"access\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.reasonMsg\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"configValue\":\"0\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldKey\":\"respCode\",\"fieldName\":\"返回码\",\"fieldParent\":\"data\",\"id\":2952,\"interfaceCode\":\"access\",\"level\":1,\"outerFieldPath\":\"$.data.respCode\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"configValue\":\"success\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldKey\":\"respMsg\",\"fieldName\":\"返回信息\",\"fieldParent\":\"data\",\"id\":2953,\"interfaceCode\":\"access\",\"level\":1,\"outerFieldPath\":\"$.data.respMsg\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldKey\":\"salt\",\"fieldName\":\"对称加密 IV\",\"id\":2948,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.salt\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldKey\":\"sign\",\"fieldName\":\"签名\",\"id\":2950,\"interfaceCode\":\"access\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690356990000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"DATE\\\",\\\"method\\\":\\\"currentDate2Long\\\",\\\"handleParam\\\":{},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.DateFieldHandleVo\\\"}\",\"fieldKey\":\"timestamp\",\"fieldName\":\"毫秒时间戳\",\"fieldParent\":\"data\",\"id\":2954,\"interfaceCode\":\"access\",\"level\":1,\"outerFieldPath\":\"$.data.timestamp\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690356990000}]";
                    }
                    return JSON.parseArray(str, ParamsMapConfig.class);
                });

        Mockito.when(interfaceConfigWrapMapper.queryByChannelAndInterfaceTypeAndMethodValue(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1690281100000,\"id\":73,\"interfaceCode\":\"access\",\"interfaceName\":\"撞库\",\"interfaceType\":\"HTTP_IN\",\"methodField\":\"$.method\",\"methodValue\":\"access\",\"serviceType\":\"access\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1690281100000,\"useConfig\":true}";
                    return JSON.parseObject(str, InterfaceConfig.class);
                });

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
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, RouteKey.ACCESS);
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, RouteKey.ACCESS);
        String requestStr = "{\"data\":{\"reqSn\":\"11111\",\"timestamp\":\"22222\",\"bizMsg\":{\"prcidPhoneMd5\":\"0f814130c62b0f8e2e1dd26a8f06023f-7dc8b1509f51e8b0921799c57eb7967d\"}}}";
        Request request = configConvert.convertorToRequest(requestStr, AccessExtendRequest.class);
        System.out.println(JSON.toJSONString(request));
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, DXM.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, RouteKey.ACCESS);
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, RouteKey.ACCESS);

        DefaultResponseBody defaultResponseBody = new DefaultResponseBody();
        defaultResponseBody.setResult(RespChannelCoreCode.STATUS_S.getCode());

        Object o = configConvert.convertToDto(defaultResponseBody);
        System.out.println(JSON.toJSONString(o));

        defaultResponseBody.setResult(RespChannelCoreCode.STATUS_F.getCode());
        defaultResponseBody.setReasonMsg("存量户");

        o = configConvert.convertToDto(defaultResponseBody);
        System.out.println(JSON.toJSONString(o));
    }

}
