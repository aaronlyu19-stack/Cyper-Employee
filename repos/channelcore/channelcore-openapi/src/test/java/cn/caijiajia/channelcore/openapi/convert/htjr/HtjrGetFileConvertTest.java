package cn.caijiajia.channelcore.openapi.convert.htjr;

import cn.caijiajia.channelcore.config.constants.InterfaceTypeEnum;
import cn.caijiajia.channelcore.config.constants.ParamTypeEnum;
import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.conver.CommonConvertor;
import cn.caijiajia.channelcore.config.conver.ConfigConvert;
import cn.caijiajia.channelcore.config.conver.credit.CreditApplyConvertor;
import cn.caijiajia.channelcore.config.service.InterfaceService;
import cn.caijiajia.channelcore.config.service.ParamsMapService;
import cn.caijiajia.channelcore.config.service.ServiceFetchCommon;
import cn.caijiajia.channelcore.config.service.ValidateHandleService;
import cn.caijiajia.channelcore.config.service.convert.ParamHandleService;
import cn.caijiajia.channelcore.config.service.convert.ParamMapServiceImpl;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.*;
import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.config.service.validate.*;
import cn.caijiajia.channelcore.config.vo.ParamsMapConfigVo;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.InterfaceConfigWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.ParamsMapConfigWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.InterfaceConfig;
import cn.caijiajia.channelcore.dal.mybatis.model.ParamsMapConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.entity.config.RepayConfig;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.filedhandle.dxm.DxmAccessFieldHandleServiceImpl;
import cn.caijiajia.channelcore.openapi.filedhandle.htjr.HtjrCreditApplyFieldHandleServiceImpl;
import cn.caijiajia.channelcore.openapi.filedhandle.xykd.LendFieldHandleServiceImpl;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.dict.ApiLendPurposeDictService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;

import static cn.caijiajia.channelcore.config.constants.Constants.BIZ_REQUEST_METHOD;
import static cn.caijiajia.channelcore.config.constants.Constants.BIZ_REQUEST_SERVICE_ID;
import static cn.caijiajia.channelcore.enums.ParamConfigChannel.DXM;
import static cn.caijiajia.channelcore.enums.ParamConfigChannel.HTJR;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/7/2 17:02
 */
public class HtjrGetFileConvertTest {
    @InjectMocks
    private ConfigConvert configConvert;
    @Spy
    private CreditApplyConvertor creditApplyConvertor;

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
    @Spy
    private HtjrCreditApplyFieldHandleServiceImpl htjrCreditApplyFieldHandleService;
    @Spy
    private HtjrCreditApplyConvertServiceImpl htjrCreditApplyConvertService;

    @Spy
    private StringFieldHandleServiceImpl stringFieldHandleService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        Map<String, CommonConvertor> commonConvertorMap = Maps.newHashMap();
        commonConvertorMap.put(RouteKey.CREDIT_APPLY, creditApplyConvertor);
        ReflectionTestUtils.setField(configConvert, "commonConvertorMap", commonConvertorMap);

        ReflectionTestUtils.setField(creditApplyConvertor, "paramHandleService", paramHandleService);
        Map<String, IConvertService> convertServiceMap = Maps.newHashMap();
        convertServiceMap.put(Joiner.on("_").join(htjrCreditApplyConvertService.channel(), htjrCreditApplyConvertService.scene()),htjrCreditApplyConvertService);
        ReflectionTestUtils.setField(creditApplyConvertor, "convertServiceMap", convertServiceMap);
        ReflectionTestUtils.setField(creditApplyConvertor, "configsUtil", configsUtil);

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
        fieldHandleServiceMap.put(htjrCreditApplyFieldHandleService.channel() + "_" + htjrCreditApplyFieldHandleService.getHandleType(), htjrCreditApplyFieldHandleService);
        ReflectionTestUtils.setField(paramMapService, "fieldHandleServiceMap", fieldHandleServiceMap);

        ReflectionTestUtils.setField(validateHandleService, "serviceFetchCommon", serviceFetchCommon);

        List<IValidateService> validateServiceList = Lists.newArrayList(rangeValidateService, notEmptyValidateService,
                enumValidateService, notNullValidateService);
        ReflectionTestUtils.setField(serviceFetchCommon, "validateServiceList", validateServiceList);

        List<IFieldHandleService> fieldHandleServiceList = Lists.newArrayList(amountFieldHandleService, repayFieldHandleService,
                dateFieldHandleService, bankFieldHandleService, lendFieldHandleService, stringFieldHandleService);
        ReflectionTestUtils.setField(serviceFetchCommon, "fieldHandleServiceList", fieldHandleServiceList);

        ReflectionTestUtils.setField(repayFieldHandleService, "configsUtil", configsUtil);
        ReflectionTestUtils.setField(bankFieldHandleService, "cardBasicService", cardBasicService);
        ReflectionTestUtils.setField(lendFieldHandleService, "apiLendPurposeDictService", apiLendPurposeDictService);

        Mockito.when(paramsMapConfigWrapMapper.queryByChannelAndInterfaceCodeAndParamType(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String paramType = e.getArgumentAt(2, String.class);
                    String str = "[{\"id\":577,\"channel\":\"HTJR\",\"interface_code\":\"getImageInfo\",\"param_type\":\"REQUEST\",\"level\":0,\"field_key\":\"appId\",\"field_name\":\"合作方对应的 app ID\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.appId\",\"outer_field_type\":\"String\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":\"DC_HB\",\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-04 18:18:11\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-04 18:18:11\",\"update_by\":\"SYSTEM\"},{\"id\":578,\"channel\":\"HTJR\",\"interface_code\":\"getImageInfo\",\"param_type\":\"REQUEST\",\"level\":0,\"field_key\":\"method\",\"field_name\":\"业务接口标识\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.method\",\"outer_field_type\":\"String\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":\"download.file\",\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-04 18:18:11\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-04 18:18:11\",\"update_by\":\"SYSTEM\"},{\"id\":579,\"channel\":\"HTJR\",\"interface_code\":\"getImageInfo\",\"param_type\":\"REQUEST\",\"level\":0,\"field_key\":\"version\",\"field_name\":\"版本号\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.version\",\"outer_field_type\":\"String\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":\"1.0\",\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-04 18:18:11\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-04 18:18:11\",\"update_by\":\"SYSTEM\"},{\"id\":580,\"channel\":\"HTJR\",\"interface_code\":\"getImageInfo\",\"param_type\":\"REQUEST\",\"level\":0,\"field_key\":\"timestamp\",\"field_name\":\"时间戳\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.timestamp\",\"outer_field_type\":\"Long\",\"field_parent\":null,\"field_handle_type\":\"{\\\"handleType\\\":\\\"DATE\\\",\\\"method\\\":\\\"currentDate2Long\\\",\\\"handleParam\\\":{},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.DateFieldHandleVo\\\"}\",\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-04 18:18:11\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-04 18:18:11\",\"update_by\":\"SYSTEM\"},{\"id\":581,\"channel\":\"HTJR\",\"interface_code\":\"getImageInfo\",\"param_type\":\"REQUEST\",\"level\":0,\"field_key\":\"sign\",\"field_name\":\"数字签名\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.sign\",\"outer_field_type\":\"String\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-04 18:18:11\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-04 18:18:11\",\"update_by\":\"SYSTEM\"},{\"id\":582,\"channel\":\"HTJR\",\"interface_code\":\"getImageInfo\",\"param_type\":\"REQUEST\",\"level\":0,\"field_key\":\"key\",\"field_name\":\"加密秘钥\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.key\",\"outer_field_type\":\"String\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-04 18:18:11\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-04 18:18:11\",\"update_by\":\"SYSTEM\"},{\"id\":583,\"channel\":\"HTJR\",\"interface_code\":\"getImageInfo\",\"param_type\":\"REQUEST\",\"level\":0,\"field_key\":\"params\",\"field_name\":\"业务参数\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.params\",\"outer_field_type\":\"Object\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-04 18:18:11\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-04 18:18:11\",\"update_by\":\"SYSTEM\"},{\"id\":584,\"channel\":\"HTJR\",\"interface_code\":\"getImageInfo\",\"param_type\":\"REQUEST\",\"level\":1,\"field_key\":\"fileUrls\",\"field_name\":\"文件地址列表\",\"inner_field_path\":\"$.fileUrls\",\"inner_field_type\":null,\"outer_field_path\":\"$.params.fileUrls\",\"outer_field_type\":\"List\",\"field_parent\":\"params\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-04 18:18:11\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-04 18:18:11\",\"update_by\":\"SYSTEM\"},{\"id\":585,\"channel\":\"HTJR\",\"interface_code\":\"getImageInfo\",\"param_type\":\"REQUEST\",\"level\":1,\"field_key\":\"userId\",\"field_name\":\"用户id\",\"inner_field_path\":\"$.userId\",\"inner_field_type\":null,\"outer_field_path\":\"$.params.userId\",\"outer_field_type\":\"String\",\"field_parent\":\"params\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-04 18:18:11\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-04 18:18:11\",\"update_by\":\"SYSTEM\"},{\"id\":586,\"channel\":\"HTJR\",\"interface_code\":\"getImageInfo\",\"param_type\":\"REQUEST\",\"level\":0,\"field_key\":\"flowNo\",\"field_name\":\"每次请求的唯一标识 ID\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.flowNo\",\"outer_field_type\":\"String\",\"field_parent\":null,\"field_handle_type\":\"{\\\"handleType\\\":\\\"STRING\\\",\\\"method\\\":\\\"uuid\\\",\\\"handleParam\\\":{},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.StringFieldHandleVo\\\"}\",\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-04 18:18:11\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-04 18:18:11\",\"update_by\":\"SYSTEM\"},{\"id\":587,\"channel\":\"HTJR\",\"interface_code\":\"getImageInfo\",\"param_type\":\"RESPONSE\",\"level\":0,\"field_key\":\"success\",\"field_name\":\"方法调用是否成功\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.success\",\"outer_field_type\":\"Boolean\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-04 18:18:11\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-04 18:18:11\",\"update_by\":\"SYSTEM\"},{\"id\":588,\"channel\":\"HTJR\",\"interface_code\":\"getImageInfo\",\"param_type\":\"RESPONSE\",\"level\":0,\"field_key\":\"code\",\"field_name\":\"响应码\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.code\",\"outer_field_type\":\"Integer\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-04 18:18:11\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-04 18:18:11\",\"update_by\":\"SYSTEM\"},{\"id\":589,\"channel\":\"HTJR\",\"interface_code\":\"getImageInfo\",\"param_type\":\"RESPONSE\",\"level\":0,\"field_key\":\"desc\",\"field_name\":\"描述\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.desc\",\"outer_field_type\":\"String\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-04 18:18:11\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-04 18:18:11\",\"update_by\":\"SYSTEM\"},{\"id\":590,\"channel\":\"HTJR\",\"interface_code\":\"getImageInfo\",\"param_type\":\"RESPONSE\",\"level\":0,\"field_key\":\"data\",\"field_name\":\"业务参数\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.data\",\"outer_field_type\":\"Object\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-04 18:18:11\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-04 18:18:11\",\"update_by\":\"SYSTEM\"},{\"id\":591,\"channel\":\"HTJR\",\"interface_code\":\"getImageInfo\",\"param_type\":\"RESPONSE\",\"level\":1,\"field_key\":\"fileInfos\",\"field_name\":\"文件 列表\",\"inner_field_path\":\"$.fileInfos\",\"inner_field_type\":null,\"outer_field_path\":\"$.data.fileInfos\",\"outer_field_type\":null,\"field_parent\":\"data\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-04 18:18:11\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-04 18:18:11\",\"update_by\":\"SYSTEM\"},{\"id\":592,\"channel\":\"HTJR\",\"interface_code\":\"getImageInfo\",\"param_type\":\"RESPONSE\",\"level\":0,\"field_key\":\"sign\",\"field_name\":\"数字签名\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.sign\",\"outer_field_type\":\"String\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-04 18:18:11\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-04 18:18:11\",\"update_by\":\"SYSTEM\"},{\"id\":593,\"channel\":\"HTJR\",\"interface_code\":\"getImageInfo\",\"param_type\":\"RESPONSE\",\"level\":0,\"field_key\":\"key\",\"field_name\":\"加密秘钥\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.key\",\"outer_field_type\":\"String\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-04 18:18:11\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-04 18:18:11\",\"update_by\":\"SYSTEM\"},{\"id\":594,\"channel\":\"HTJR\",\"interface_code\":\"getImageInfo\",\"param_type\":\"RESPONSE\",\"level\":0,\"field_key\":\"timestamp\",\"field_name\":\"时间戳\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.timestamp\",\"outer_field_type\":\"Long\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-04 18:18:11\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-04 18:18:11\",\"update_by\":\"SYSTEM\"}]";
                    return JSON.parseArray(str, ParamsMapConfig.class);
                });

        Mockito.when(interfaceConfigWrapMapper.queryByChannelAndInterfaceTypeAndMethodValue(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"id\":16,\"channel\":\"HTJR\",\"interface_name\":\"获取照片信息\",\"interface_code\":\"getImageInfo\",\"method_field\":\"$.method\",\"method_value\":\"getImageInfo\",\"service_type\":\"getImageInfo\",\"use_config\":1,\"interface_type\":\"HTTP_OUT\",\"gateway\":null,\"url\":null,\"ext_info\":null,\"created_at\":\"2024-07-04 11:58:58\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-04 11:58:58\",\"update_by\":\"SYSTEM\"}";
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

                    CreditConfig creditConfig = new CreditConfig();
                    creditConfig.setSupplier("腾讯");

                    ChannelConfig channelConfig = new ChannelConfig();
                    channelConfig.setRepayConfig(repayConfig);
                    channelConfig.setCreditConfig(creditConfig);

                    return channelConfig;
                });
    }

    @Test
    public void convertorToRequest() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, HTJR.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, "getImageInfo");
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, "getImageInfo");
        InterfaceConfig interfaceConfig = interfaceService.loadInterfaceConfig(HTJR.getChannel(), InterfaceTypeEnum.HTTP_OUT.name(), "getImageInfo");
        String requestStr = "{\"fileUrls\":[\"fileUrls_3fcf4c1b924e\"],\"userId\":\"userId_eb9175c6775b\"}";
        String request = convertInner2Outer(interfaceConfig, HTJR.getChannel(), requestStr);
        System.out.println(JSON.toJSONString(request));
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, HTJR.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, "getImageInfo");
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, "getImageInfo");
        InterfaceConfig interfaceConfig = interfaceService.loadInterfaceConfig(HTJR.getChannel(), InterfaceTypeEnum.HTTP_OUT.name(), "getImageInfo");
        String requestStr = "{\"data\":{\"fileInfos\":[{\"type\":\"CARD_FRONT_PHOTO\",\"value\":\"value_9e20a6299221\",\"identifier\":\"identifier_bfc34483b5a8\",\"providerType\":\"providerType_b35cfb4f28e3\",\"fileUrl\":\"fileUrl_95546a92b8cd\"}]}}";
        Object o = convertOuter2Inner(interfaceConfig, HTJR.getChannel(), requestStr);
        System.out.println(JSON.toJSONString(o));
    }


    /**
     * 将内部请求格式转换为外部请求格式。
     *
     * @param interfaceConfig 接口配置信息，用于确定是否使用配置以及获取接口代码。
     * @param channel         通道标识，用于加载对应的参数映射配置。
     * @param request         原始内部请求字符串。
     * @return 转换后的外部请求字符串。如果不需要转换或转换失败，则返回原始请求字符串。
     */
    public String convertInner2Outer(InterfaceConfig interfaceConfig, String channel, String request) {
        // 判断是否启用配置，若未启用直接返回原始请求
        if (BooleanUtils.isNotTrue(interfaceConfig.getUseConfig())) {
            return request;
        }

        JSONObject outer = new JSONObject();
        // 根据通道、接口代码和参数类型加载参数映射配置
        List<ParamsMapConfigVo> paramsMapConfigs = paramsMapService.loadParamsMapConfigTree(channel, interfaceConfig.getInterfaceCode(), ParamTypeEnum.REQUEST.name());
        // 若无映射配置，直接返回原始请求
        if (CollectionUtils.isEmpty(paramsMapConfigs)) {
            return request;
        }
        // 遍历映射配置，将内部请求转换为外部请求格式
        paramsMapConfigs.forEach(paramsMapConfigVo -> paramMapService.inner2Outer(outer, request, paramsMapConfigVo));

        return outer.toJSONString();
    }

    private Object convertOuter2Inner(InterfaceConfig interfaceConfig, String channel, String response) {
        if (BooleanUtils.isNotTrue(interfaceConfig.getUseConfig())) {
            return response;
        }

        JSONObject inner = new JSONObject();
        List<ParamsMapConfigVo> paramsMapConfigs = paramsMapService.loadParamsMapConfigTree(channel, interfaceConfig.getInterfaceCode(), ParamTypeEnum.RESPONSE.name());
        if (CollectionUtils.isEmpty(paramsMapConfigs)) {
            return response;
        }
        paramsMapConfigs.forEach(paramsMapConfigVo -> paramMapService.outer2Inner(response, inner, paramsMapConfigVo));

        return inner;
    }
}
