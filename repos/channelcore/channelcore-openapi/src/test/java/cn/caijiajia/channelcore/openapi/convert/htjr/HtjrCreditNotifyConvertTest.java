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
import cn.caijiajia.channelcore.config.service.validate.*;
import cn.caijiajia.channelcore.config.vo.ParamsMapConfigVo;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.InterfaceConfigWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.ParamsMapConfigWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.InterfaceConfig;
import cn.caijiajia.channelcore.dal.mybatis.model.ParamsMapConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.entity.config.RepayConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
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
import static cn.caijiajia.channelcore.enums.ParamConfigChannel.HTJR;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/7/2 17:02
 */
public class HtjrCreditNotifyConvertTest {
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

    @Spy
    private CodeMapFieldHandleService codeMapFieldHandleService;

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
        ReflectionTestUtils.setField(htjrCreditApplyFieldHandleService, "configsUtil", configsUtil);

        ReflectionTestUtils.setField(validateHandleService, "serviceFetchCommon", serviceFetchCommon);

        List<IValidateService> validateServiceList = Lists.newArrayList(rangeValidateService, notEmptyValidateService,
                enumValidateService, notNullValidateService);
        ReflectionTestUtils.setField(serviceFetchCommon, "validateServiceList", validateServiceList);

        List<IFieldHandleService> fieldHandleServiceList = Lists.newArrayList(amountFieldHandleService, repayFieldHandleService,
                dateFieldHandleService, bankFieldHandleService, lendFieldHandleService, stringFieldHandleService, codeMapFieldHandleService);
        ReflectionTestUtils.setField(serviceFetchCommon, "fieldHandleServiceList", fieldHandleServiceList);

        ReflectionTestUtils.setField(repayFieldHandleService, "configsUtil", configsUtil);
        ReflectionTestUtils.setField(bankFieldHandleService, "cardBasicService", cardBasicService);
        ReflectionTestUtils.setField(lendFieldHandleService, "apiLendPurposeDictService", apiLendPurposeDictService);

        Mockito.when(paramsMapConfigWrapMapper.queryByChannelAndInterfaceCodeAndParamType(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String paramType = e.getArgumentAt(2, String.class);
                    String str = "[{\"id\":721,\"channel\":\"HTJR\",\"interface_code\":\"creditResultNotify\",\"param_type\":\"REQUEST\",\"level\":0,\"field_key\":\"appId\",\"field_name\":\"合作方对应的 app ID\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.appId\",\"outer_field_type\":\"String\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":\"DC_HB\",\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 15:19:08\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 15:19:08\",\"update_by\":\"SYSTEM\"},{\"id\":722,\"channel\":\"HTJR\",\"interface_code\":\"creditResultNotify\",\"param_type\":\"REQUEST\",\"level\":0,\"field_key\":\"method\",\"field_name\":\"业务接口标识\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.method\",\"outer_field_type\":\"String\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":\"limit.apply.notify\",\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 15:19:08\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 15:19:08\",\"update_by\":\"SYSTEM\"},{\"id\":723,\"channel\":\"HTJR\",\"interface_code\":\"creditResultNotify\",\"param_type\":\"REQUEST\",\"level\":0,\"field_key\":\"version\",\"field_name\":\"版本号\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.version\",\"outer_field_type\":\"String\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":\"1.0\",\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 15:19:08\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 15:19:08\",\"update_by\":\"SYSTEM\"},{\"id\":724,\"channel\":\"HTJR\",\"interface_code\":\"creditResultNotify\",\"param_type\":\"REQUEST\",\"level\":0,\"field_key\":\"timestamp\",\"field_name\":\"时间戳\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.timestamp\",\"outer_field_type\":\"Long\",\"field_parent\":null,\"field_handle_type\":\"{\\\"handleType\\\":\\\"DATE\\\",\\\"method\\\":\\\"currentDate2Long\\\",\\\"handleParam\\\":{},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.DateFieldHandleVo\\\"}\",\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 15:19:08\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 15:19:08\",\"update_by\":\"SYSTEM\"},{\"id\":725,\"channel\":\"HTJR\",\"interface_code\":\"creditResultNotify\",\"param_type\":\"REQUEST\",\"level\":0,\"field_key\":\"sign\",\"field_name\":\"数字签名\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.sign\",\"outer_field_type\":\"String\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 15:19:08\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 15:19:08\",\"update_by\":\"SYSTEM\"},{\"id\":726,\"channel\":\"HTJR\",\"interface_code\":\"creditResultNotify\",\"param_type\":\"REQUEST\",\"level\":0,\"field_key\":\"key\",\"field_name\":\"加密秘钥\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.key\",\"outer_field_type\":\"String\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 15:19:08\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 15:19:08\",\"update_by\":\"SYSTEM\"},{\"id\":727,\"channel\":\"HTJR\",\"interface_code\":\"creditResultNotify\",\"param_type\":\"REQUEST\",\"level\":0,\"field_key\":\"params\",\"field_name\":\"业务参数\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.params\",\"outer_field_type\":\"Object\",\"field_parent\":null,\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 15:19:08\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 15:19:08\",\"update_by\":\"SYSTEM\"},{\"id\":728,\"channel\":\"HTJR\",\"interface_code\":\"creditResultNotify\",\"param_type\":\"REQUEST\",\"level\":1,\"field_key\":\"userId\",\"field_name\":\"用户id\",\"inner_field_path\":\"$.userId\",\"inner_field_type\":null,\"outer_field_path\":\"$.params.userId\",\"outer_field_type\":\"String\",\"field_parent\":\"params\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 15:19:08\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 15:19:08\",\"update_by\":\"SYSTEM\"},{\"id\":729,\"channel\":\"HTJR\",\"interface_code\":\"creditResultNotify\",\"param_type\":\"REQUEST\",\"level\":1,\"field_key\":\"openId\",\"field_name\":\"合作方用户ID\",\"inner_field_path\":\"$.userId\",\"inner_field_type\":null,\"outer_field_path\":\"$.params.openId\",\"outer_field_type\":\"String\",\"field_parent\":\"params\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 15:19:08\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 15:19:08\",\"update_by\":\"SYSTEM\"},{\"id\":730,\"channel\":\"HTJR\",\"interface_code\":\"creditResultNotify\",\"param_type\":\"REQUEST\",\"level\":1,\"field_key\":\"applyNo\",\"field_name\":\"授信申请流水号\",\"inner_field_path\":\"$.applyNo\",\"inner_field_type\":null,\"outer_field_path\":\"$.params.applyNo\",\"outer_field_type\":\"String\",\"field_parent\":\"params\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 15:19:08\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 15:19:08\",\"update_by\":\"SYSTEM\"},{\"id\":731,\"channel\":\"HTJR\",\"interface_code\":\"creditResultNotify\",\"param_type\":\"REQUEST\",\"level\":1,\"field_key\":\"outOrderNo\",\"field_name\":\"授信外部订单号\",\"inner_field_path\":\"$.applyNo\",\"inner_field_type\":null,\"outer_field_path\":\"$.params.outOrderNo\",\"outer_field_type\":\"String\",\"field_parent\":\"params\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 15:19:08\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 15:19:08\",\"update_by\":\"SYSTEM\"},{\"id\":732,\"channel\":\"HTJR\",\"interface_code\":\"creditResultNotify\",\"param_type\":\"REQUEST\",\"level\":1,\"field_key\":\"applyResult\",\"field_name\":\"授信申请结果\",\"inner_field_path\":\"$.result\",\"inner_field_type\":null,\"outer_field_path\":\"$.params.applyResult\",\"outer_field_type\":\"String\",\"field_parent\":\"params\",\"field_handle_type\":\"{\\\"handleType\\\":\\\"CODE_MAP\\\",\\\"method\\\":\\\"codeMap\\\",\\\"handleParam\\\":{\\\"sourceCode\\\":\\\"$.result\\\",\\\"codeMap\\\":{\\\"S\\\":\\\"PASS\\\",\\\"F\\\":\\\"REFUSE\\\"}},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.CodeMapFieldHandleVo\\\"}\",\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 15:19:08\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 15:19:08\",\"update_by\":\"SYSTEM\"},{\"id\":733,\"channel\":\"HTJR\",\"interface_code\":\"creditResultNotify\",\"param_type\":\"REQUEST\",\"level\":1,\"field_key\":\"refuseInfo\",\"field_name\":\"拒绝原因\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.params.refuseInfo\",\"outer_field_type\":\"Object\",\"field_parent\":\"params\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 15:19:08\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 15:19:08\",\"update_by\":\"SYSTEM\"},{\"id\":734,\"channel\":\"HTJR\",\"interface_code\":\"creditResultNotify\",\"param_type\":\"REQUEST\",\"level\":2,\"field_key\":\"code\",\"field_name\":\"拒绝原因码\",\"inner_field_path\":\"$.result\",\"inner_field_type\":null,\"outer_field_path\":\"$.params.refuseInfo.code\",\"outer_field_type\":\"String\",\"field_parent\":\"refuseInfo\",\"field_handle_type\":\"{\\\"handleType\\\":\\\"CODE_MAP\\\",\\\"method\\\":\\\"codeMap\\\",\\\"handleParam\\\":{\\\"sourceCode\\\":\\\"$.result\\\",\\\"codeMap\\\":{\\\"F\\\":\\\"R006\\\"}},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.CodeMapFieldHandleVo\\\"}\",\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 15:19:08\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 15:19:08\",\"update_by\":\"SYSTEM\"},{\"id\":735,\"channel\":\"HTJR\",\"interface_code\":\"creditResultNotify\",\"param_type\":\"REQUEST\",\"level\":2,\"field_key\":\"message\",\"field_name\":\"拒绝原因描述\",\"inner_field_path\":\"$.result\",\"inner_field_type\":null,\"outer_field_path\":\"$.params.refuseInfo.message\",\"outer_field_type\":\"String\",\"field_parent\":\"refuseInfo\",\"field_handle_type\":\"{\\\"handleType\\\":\\\"CODE_MAP\\\",\\\"method\\\":\\\"codeMap\\\",\\\"handleParam\\\":{\\\"sourceCode\\\":\\\"$.result\\\",\\\"codeMap\\\":{\\\"F\\\":\\\"授信拒绝\\\"}},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.CodeMapFieldHandleVo\\\"}\",\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 15:19:08\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 15:19:08\",\"update_by\":\"SYSTEM\"},{\"id\":736,\"channel\":\"HTJR\",\"interface_code\":\"creditResultNotify\",\"param_type\":\"REQUEST\",\"level\":1,\"field_key\":\"refuseControlDays\",\"field_name\":\"授信拒绝管控期（天）\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.params.refuseControlDays\",\"outer_field_type\":\"Integer\",\"field_parent\":\"params\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":\"30\",\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 15:19:08\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 15:19:08\",\"update_by\":\"SYSTEM\"},{\"id\":737,\"channel\":\"HTJR\",\"interface_code\":\"creditResultNotify\",\"param_type\":\"REQUEST\",\"level\":1,\"field_key\":\"limitType\",\"field_name\":\"额度类型\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.params.limitType\",\"outer_field_type\":\"String\",\"field_parent\":\"params\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":\"CIRCLE\",\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 15:19:08\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 15:19:08\",\"update_by\":\"SYSTEM\"},{\"id\":738,\"channel\":\"HTJR\",\"interface_code\":\"creditResultNotify\",\"param_type\":\"REQUEST\",\"level\":1,\"field_key\":\"creditLimit\",\"field_name\":\"授信总额度\",\"inner_field_path\":\"$.limit\",\"inner_field_type\":null,\"outer_field_path\":\"$.params.creditLimit\",\"outer_field_type\":\"BigDecimal\",\"field_parent\":\"params\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 15:19:08\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 15:19:08\",\"update_by\":\"SYSTEM\"},{\"id\":739,\"channel\":\"HTJR\",\"interface_code\":\"creditResultNotify\",\"param_type\":\"REQUEST\",\"level\":1,\"field_key\":\"remainLimit\",\"field_name\":\"可用额度\",\"inner_field_path\":\"$.maxAmount\",\"inner_field_type\":null,\"outer_field_path\":\"$.params.remainLimit\",\"outer_field_type\":\"BigDecimal\",\"field_parent\":\"params\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 15:19:08\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 15:19:08\",\"update_by\":\"SYSTEM\"},{\"id\":740,\"channel\":\"HTJR\",\"interface_code\":\"creditResultNotify\",\"param_type\":\"REQUEST\",\"level\":1,\"field_key\":\"limitExpireDate\",\"field_name\":\"额度失效日期\",\"inner_field_path\":\"$.expiryTime\",\"inner_field_type\":null,\"outer_field_path\":\"$.params.limitExpireDate\",\"outer_field_type\":\"String\",\"field_parent\":\"params\",\"field_handle_type\":\"{\\\"handleType\\\":\\\"DATE\\\",\\\"method\\\":\\\"date2Str\\\",\\\"handleParam\\\":{\\\"date\\\":\\\"$.expiryTime\\\",\\\"format\\\":\\\"yyyyMMdd\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.DateFieldHandleVo\\\"}\",\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 15:19:08\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 15:19:08\",\"update_by\":\"SYSTEM\"},{\"id\":741,\"channel\":\"HTJR\",\"interface_code\":\"creditResultNotify\",\"param_type\":\"REQUEST\",\"level\":1,\"field_key\":\"productInfo\",\"field_name\":\"用户自定义产品信息\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.params.productInfo\",\"outer_field_type\":\"Object\",\"field_parent\":\"params\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 15:19:08\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 15:19:08\",\"update_by\":\"SYSTEM\"},{\"id\":742,\"channel\":\"HTJR\",\"interface_code\":\"creditResultNotify\",\"param_type\":\"REQUEST\",\"level\":2,\"field_key\":\"dayRate\",\"field_name\":\"日利率\",\"inner_field_path\":\"$.loanDayRate[0]\",\"inner_field_type\":null,\"outer_field_path\":\"$.params.productInfo.dayRate\",\"outer_field_type\":\"String\",\"field_parent\":\"productInfo\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 15:19:08\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 15:19:08\",\"update_by\":\"SYSTEM\"},{\"id\":743,\"channel\":\"HTJR\",\"interface_code\":\"creditResultNotify\",\"param_type\":\"REQUEST\",\"level\":2,\"field_key\":\"annualRate\",\"field_name\":\"年利率\",\"inner_field_path\":\"$.loanRate[0]\",\"inner_field_type\":null,\"outer_field_path\":\"$.params.productInfo.annualRate\",\"outer_field_type\":\"String\",\"field_parent\":\"productInfo\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 15:19:08\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 15:19:08\",\"update_by\":\"SYSTEM\"},{\"id\":744,\"channel\":\"HTJR\",\"interface_code\":\"creditResultNotify\",\"param_type\":\"REQUEST\",\"level\":2,\"field_key\":\"repayMethod\",\"field_name\":\"还款方式\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.params.productInfo.repayMethod\",\"outer_field_type\":\"String\",\"field_parent\":\"productInfo\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":\"FIXED_INSTALLMENT\",\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 15:19:08\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 15:19:08\",\"update_by\":\"SYSTEM\"},{\"id\":745,\"channel\":\"HTJR\",\"interface_code\":\"creditResultNotify\",\"param_type\":\"REQUEST\",\"level\":2,\"field_key\":\"overdueDayRate\",\"field_name\":\"逾期日利率\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.params.productInfo.overdueDayRate\",\"outer_field_type\":\"String\",\"field_parent\":\"productInfo\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 15:19:08\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 15:19:08\",\"update_by\":\"SYSTEM\"},{\"id\":746,\"channel\":\"HTJR\",\"interface_code\":\"creditResultNotify\",\"param_type\":\"REQUEST\",\"level\":2,\"field_key\":\"earlyRepay\",\"field_name\":\"是否可提前还款\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.params.productInfo.earlyRepay\",\"outer_field_type\":\"String\",\"field_parent\":\"productInfo\",\"field_handle_type\":\"{\\n    \\\"handleType\\\":\\\"CREDIT_APPLY\\\",\\n    \\\"method\\\":\\\"supportEarlyRepay\\\",\\n    \\\"handleParam\\\":{\\n    },\\n    \\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.CreditApplyFieldHandleVo\\\"\\n}\",\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 15:19:08\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 15:19:08\",\"update_by\":\"SYSTEM\"},{\"id\":747,\"channel\":\"HTJR\",\"interface_code\":\"creditResultNotify\",\"param_type\":\"REQUEST\",\"level\":2,\"field_key\":\"termNum\",\"field_name\":\"期数\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.params.productInfo.termNum\",\"outer_field_type\":\"String\",\"field_parent\":\"productInfo\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 15:19:08\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 15:19:08\",\"update_by\":\"SYSTEM\"},{\"id\":748,\"channel\":\"HTJR\",\"interface_code\":\"creditResultNotify\",\"param_type\":\"REQUEST\",\"level\":2,\"field_key\":\"tempAnnualRate\",\"field_name\":\"临时年利率\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.params.productInfo.tempAnnualRate\",\"outer_field_type\":\"String\",\"field_parent\":\"productInfo\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 15:19:08\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 15:19:08\",\"update_by\":\"SYSTEM\"},{\"id\":749,\"channel\":\"HTJR\",\"interface_code\":\"creditResultNotify\",\"param_type\":\"REQUEST\",\"level\":2,\"field_key\":\"tempAnnualRateExpireDate\",\"field_name\":\"临时利率到期日\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.params.productInfo.tempAnnualRateExpireDate\",\"outer_field_type\":\"String\",\"field_parent\":\"productInfo\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 15:19:08\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 15:19:08\",\"update_by\":\"SYSTEM\"},{\"id\":750,\"channel\":\"HTJR\",\"interface_code\":\"creditResultNotify\",\"param_type\":\"REQUEST\",\"level\":1,\"field_key\":\"extInfo\",\"field_name\":\"扩展字段\",\"inner_field_path\":null,\"inner_field_type\":null,\"outer_field_path\":\"$.params.extInfo\",\"outer_field_type\":\"Object\",\"field_parent\":\"params\",\"field_handle_type\":null,\"field_handle_value\":null,\"field_check\":null,\"config_value\":null,\"field_split\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 15:19:08\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 15:19:08\",\"update_by\":\"SYSTEM\"}]";
                    return JSON.parseArray(str, ParamsMapConfig.class);
                });

        Mockito.when(interfaceConfigWrapMapper.queryByChannelAndInterfaceTypeAndMethodValue(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"id\":17,\"channel\":\"HTJR\",\"interface_name\":\"授信通知\",\"interface_code\":\"creditResultNotify\",\"method_field\":\"$.method\",\"method_value\":\"creditResultNotify\",\"service_type\":\"creditResultNotify\",\"use_config\":1,\"interface_type\":\"HTTP_OUT\",\"gateway\":null,\"url\":null,\"ext_info\":null,\"created_at\":\"2024-07-05 14:00:37\",\"create_by\":\"SYSTEM\",\"updated_at\":\"2024-07-05 14:00:37\",\"update_by\":\"SYSTEM\"}";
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
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, "creditResultNotify");
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, "creditResultNotify");
        InterfaceConfig interfaceConfig = interfaceService.loadInterfaceConfig(HTJR.getChannel(), InterfaceTypeEnum.HTTP_OUT.name(), "creditResultNotify");
        String str = "{\"accountStatus\":\"ACTIVE\",\"applyNo\":\"7154260960080588849\",\"approvalTime\":1711074914000,\"expiryTime\":1713628800000,\"feeRateInfoList\":[{\"annualFeeRate\":0.2399,\"dayFeeRate\":4.0E-4,\"feeRate\":0.0134,\"stage\":3},{\"annualFeeRate\":0.2399,\"dayFeeRate\":3.0E-4,\"feeRate\":0.0118,\"stage\":6},{\"annualFeeRate\":0.3599,\"dayFeeRate\":5.0E-4,\"feeRate\":0.0171,\"stage\":12}],\"identificationNo\":\"120104199004217928\",\"lawId\":\"d8903052-ec53-4c94-a1c6-35fd67735e9d\",\"limit\":10000000,\"loanDayRate\":[5.0E-4],\"loanRate\":[0.3599],\"loanTerm\":[12],\"loanUnit\":2,\"maxAmount\":10000000,\"minAmount\":50000,\"rangeAmount\":100,\"result\":\"S\",\"userApplyPrimaryId\":40875,\"userId\":\"2440910875153348368\"}";
        String request = convertInner2Outer(interfaceConfig, HTJR.getChannel(), str);
        System.out.println(JSON.toJSONString(request));
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, HTJR.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, "creditResultNotify");
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, "creditResultNotify");
        InterfaceConfig interfaceConfig = interfaceService.loadInterfaceConfig(HTJR.getChannel(), InterfaceTypeEnum.HTTP_OUT.name(), "creditResultNotify");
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
