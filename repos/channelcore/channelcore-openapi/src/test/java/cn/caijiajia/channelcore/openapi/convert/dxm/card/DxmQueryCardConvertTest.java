package cn.caijiajia.channelcore.openapi.convert.dxm.card;

import cn.caijiajia.channelcore.config.constants.ParamTypeEnum;
import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.conver.CommonConvertor;
import cn.caijiajia.channelcore.config.conver.ConfigConvert;
import cn.caijiajia.channelcore.config.conver.card.QueryCardConvertor;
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
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.InterfaceConfig;
import cn.caijiajia.channelcore.dal.mybatis.model.ParamsMapConfig;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.RepayConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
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
import com.google.common.base.Joiner;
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
public class DxmQueryCardConvertTest {

    @InjectMocks
    private ConfigConvert configConvert;
    @Spy
    private QueryCardConvertor queryCardConvertor;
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
    @Mock
    private UserInfoWrapMapper userInfoWrapMapper;
    @Spy
    private DxmQueryCardConvertServiceImpl dxmQueryCardConvertService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        Map<String, CommonConvertor> commonConvertorMap = Maps.newHashMap();
        commonConvertorMap.put(RouteKey.QUERY_CARD, queryCardConvertor);
        ReflectionTestUtils.setField(configConvert, "commonConvertorMap", commonConvertorMap);
        ReflectionTestUtils.setField(queryCardConvertor, "paramHandleService", paramHandleService);
        Map<String, IConvertService> convertServiceMap = Maps.newHashMap();
        convertServiceMap.put(Joiner.on("_").join(dxmQueryCardConvertService.channel(), dxmQueryCardConvertService.scene()),dxmQueryCardConvertService);
        ReflectionTestUtils.setField(queryCardConvertor, "convertServiceMap", convertServiceMap);

        ReflectionTestUtils.setField(dxmQueryCardConvertService, "userInfoWrapMapper", userInfoWrapMapper);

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

        ReflectionTestUtils.setField(dxmQueryCardFieldHandleService, "userInfoWrapMapper", userInfoWrapMapper);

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

        Mockito.when(userInfoWrapMapper.getUserMd5AndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"channel\":\"DXM\",\"createdAt\":1691147315000,\"cuid\":\"123456654214\",\"defaultLendCard\":\"6222023605477761762\",\"defaultRepayCard\":\"6222023605477761762\",\"id\":6174,\"md5\":\"37fee7c2aed561f22b659a82f47504a6\",\"mobile\":\"13004711513\",\"name\":\"萧翔\",\"uid\":\"485238a2-d9f7-477d-bd08-308fea2251ac\",\"updatedAt\":1691412260000}";
                    return JSON.parseObject(str, UserInfo.class);
                });

        Mockito.when(userInfoWrapMapper.queryByCuidAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"channel\":\"DXM\",\"createdAt\":1691147315000,\"cuid\":\"123456654214\",\"defaultLendCard\":\"6222023605477761762\",\"defaultRepayCard\":\"6222023605477761762\",\"id\":6174,\"md5\":\"37fee7c2aed561f22b659a82f47504a6\",\"mobile\":\"13004711513\",\"name\":\"萧翔\",\"uid\":\"485238a2-d9f7-477d-bd08-308fea2251ac\",\"updatedAt\":1691412260000}";
                    return JSON.parseObject(str, UserInfo.class);
                });

        Mockito.when(paramsMapConfigWrapMapper.queryByChannelAndInterfaceCodeAndParamType(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String paramType = e.getArgumentAt(2, String.class);
                    String str = "[{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691390552000,\"fieldKey\":\"alg\",\"fieldName\":\"加密算法\",\"id\":3560,\"interfaceCode\":\"queryCard\",\"level\":0,\"outerFieldPath\":\"$.alg\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691980615000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691390552000,\"fieldKey\":\"bizMsg\",\"fieldName\":\"业务数据\",\"fieldParent\":\"data\",\"id\":3564,\"interfaceCode\":\"queryCard\",\"level\":1,\"outerFieldPath\":\"$.data.bizMsg\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691390552000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691390552000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"bizType\",\"fieldName\":\"具体业务类型\",\"id\":3559,\"interfaceCode\":\"queryCard\",\"level\":0,\"outerFieldPath\":\"$.bizType\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691390552000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691390552000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"data\",\"fieldName\":\"对称加密后的业务数据\",\"id\":3557,\"interfaceCode\":\"queryCard\",\"level\":0,\"outerFieldPath\":\"$.data\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691390552000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691390552000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"icode\",\"fieldName\":\"度小满分配的机构码\",\"id\":3554,\"interfaceCode\":\"queryCard\",\"level\":0,\"outerFieldPath\":\"$.icode\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691390552000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691390552000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"key\",\"fieldName\":\"对称加密密钥\",\"id\":3555,\"interfaceCode\":\"queryCard\",\"level\":0,\"outerFieldPath\":\"$.key\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691390552000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691390552000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"prcid\",\"fieldName\":\"身份证号\",\"fieldParent\":\"bizMsg\",\"id\":3565,\"interfaceCode\":\"queryCard\",\"level\":2,\"outerFieldPath\":\"$.data.bizMsg.prcid\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691390552000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691390552000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"reqSn\",\"fieldName\":\"请求流水号\",\"fieldParent\":\"data\",\"id\":3562,\"interfaceCode\":\"queryCard\",\"level\":1,\"outerFieldPath\":\"$.data.reqSn\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691390552000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691390552000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"salt\",\"fieldName\":\"对称加密 IV\",\"id\":3556,\"interfaceCode\":\"queryCard\",\"level\":0,\"outerFieldPath\":\"$.salt\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691390552000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691390552000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"sign\",\"fieldName\":\"签名\",\"id\":3558,\"interfaceCode\":\"queryCard\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691390552000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691390552000,\"fieldCheck\":\"{\\\"NOT_EMPTY\\\":{}}\",\"fieldKey\":\"timestamp\",\"fieldName\":\"毫秒时间戳\",\"fieldParent\":\"data\",\"id\":3563,\"interfaceCode\":\"queryCard\",\"level\":1,\"outerFieldPath\":\"$.data.timestamp\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691390552000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691390552000,\"fieldHandleType\":\"{\\\"handleType\\\":\\\"QUERY_CARD\\\",\\\"method\\\":\\\"queryCuidByIdNo\\\",\\\"handleParam\\\":{\\\"idNo\\\":\\\"$.data.bizMsg.prcid\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.QueryCardFieldHandleVo\\\"}\",\"fieldKey\":\"userId\",\"fieldName\":\"渠道用户id\",\"fieldParent\":\"bizMsg\",\"id\":3566,\"innerFieldPath\":\"$.userId\",\"innerFieldType\":\"String\",\"interfaceCode\":\"queryCard\",\"level\":2,\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691390552000},{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691390552000,\"fieldKey\":\"version\",\"fieldName\":\"版本\",\"id\":3561,\"interfaceCode\":\"queryCard\",\"level\":0,\"outerFieldPath\":\"$.version\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691390552000}]";
                    if (ParamTypeEnum.RESPONSE.name().equals(paramType)) {
                        str = "[]";
                    }
                    return JSON.parseArray(str, ParamsMapConfig.class);
                });

        Mockito.when(interfaceConfigWrapMapper.queryByChannelAndInterfaceTypeAndMethodValue(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"channel\":\"DXM\",\"createBy\":\"SYSTEM\",\"createdAt\":1691390552000,\"id\":82,\"interfaceCode\":\"queryCard\",\"interfaceName\":\"获取用户已绑卡列表\",\"interfaceType\":\"HTTP_IN\",\"methodField\":\"$.method\",\"methodValue\":\"queryCard\",\"serviceType\":\"queryCard\",\"updateBy\":\"SYSTEM\",\"updatedAt\":1691390552000,\"useConfig\":true}";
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
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, RouteKey.QUERY_CARD);
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, RouteKey.QUERY_CARD);
        String requestStr = "{\"data\":{\"reqSn\":\"11111\",\"timestamp\":\"22222\",\"bizMsg\":{\"prcid\":\"42010119810218205X\"}}}";
        Request request = configConvert.convertorToRequest(requestStr, QueryCardRequest.class);
        System.out.println(JSON.toJSONString(request));
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, DXM.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, RouteKey.QUERY_CARD);
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, RouteKey.QUERY_CARD);
        String str = "{\"bankCardList\":[{\"assetBank\":\"HTBANK\",\"bankName\":\"工商银行\",\"bankNo\":\"ICBC\",\"cardId\":\"d58a9861-9e97-4068-aceb-c092649a6d65\",\"cardNo\":\"6222023605477761762\",\"cardType\":\"DEBIT\",\"idNo\":\"42010119810218205X\",\"isDefaultCard\":1,\"mobile\":\"13004711513\",\"serial\":\"5185768ca08040ef82e3d73f5285c4ff\",\"signStatus\":1,\"updatedAt\":1692700329000,\"userName\":\"萧翔\"},{\"assetBank\":\"PAYMENT\",\"bankName\":\"工商银行\",\"bankNo\":\"ICBC\",\"cardId\":\"d58a9861-9e97-4068-aceb-c092649a6d65\",\"cardNo\":\"6222023605477761762\",\"cardType\":\"DEBIT\",\"idNo\":\"42010119810218205X\",\"isDefaultCard\":1,\"mobile\":\"13004711513\",\"serial\":\"93c8cd230a9c4ac79ad91d0155b4ccd3\",\"signStatus\":1,\"updatedAt\":1692700329000,\"userName\":\"萧翔\"},{\"assetBank\":\"XYXJ\",\"bankName\":\"工商银行\",\"bankNo\":\"ICBC\",\"cardId\":\"d58a9861-9e97-4068-aceb-c092649a6d65\",\"cardNo\":\"6222023605477761762\",\"cardType\":\"DEBIT\",\"idNo\":\"42010119810218205X\",\"isDefaultCard\":1,\"mobile\":\"13004711513\",\"serial\":\"fb5b2cdca1164cc084d017c140b787a2\",\"signStatus\":1,\"updatedAt\":1692946069000,\"userName\":\"萧翔\"}],\"result\":\"S\",\"userId\":\"123456654214\"}";
        Object o = configConvert.convertToDto(JSON.parseObject(str, QueryCardResponse.class));
        System.out.println(JSON.toJSONString(o));
    }

}
