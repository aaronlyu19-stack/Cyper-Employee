package cn.caijiajia.channelcore.difference.yqg.conver.lend;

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
import cn.caijiajia.channelcore.config.service.handle.AmountFieldHandleService;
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
import static cn.caijiajia.channelcore.enums.ParamConfigChannel.YQG;

/**
 * @author wuxiaoxing
 * @date 2023/5/24 11:18
 */

public class YqgLendTrialConvertorTest {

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
    private RepayFieldHandleService repayFieldHandleService;


    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        ReflectionTestUtils.setField(interfaceService, "interfaceConfigWrapMapper", interfaceConfigWrapMapper);
        ReflectionTestUtils.setField(interfaceService, "configsUtil", configsUtil);

        ReflectionTestUtils.setField(lendTrialConvertor, "paramHandleService", paramHandleService);
        Map<String, IConvertService> convertServiceMap = Maps.newHashMap();
        ReflectionTestUtils.setField(lendTrialConvertor, "convertServiceMap", convertServiceMap);

        Map<String, CommonConvertor> commonConvertorMap = Maps.newHashMap();
        commonConvertorMap.put("lendTrial",lendTrialConvertor);
        ReflectionTestUtils.setField(configConvert, "commonConvertorMap", commonConvertorMap);

        ReflectionTestUtils.setField(paramHandleService, "paramsMapService", paramsMapService);
        ReflectionTestUtils.setField(paramHandleService, "interfaceService", interfaceService);
        ReflectionTestUtils.setField(paramHandleService, "paramMapService", paramMapService);

        ReflectionTestUtils.setField(paramsMapService, "configsUtil", configsUtil);
        ReflectionTestUtils.setField(paramsMapService, "paramsMapConfigWrapMapper", paramsMapConfigWrapMapper);
        ReflectionTestUtils.setField(paramsMapService, "serviceFetchCommon", serviceFetchCommon);

        ReflectionTestUtils.setField(paramMapService, "validateHandleService", validateHandleService);
        ReflectionTestUtils.setField(paramMapService, "serviceFetchCommon", serviceFetchCommon);

        ReflectionTestUtils.setField(validateHandleService, "serviceFetchCommon", serviceFetchCommon);

        List<IValidateService> validateServiceList= Lists.newArrayList(rangeValidateService,notEmptyValidateService,
                enumValidateService,notNullValidateService);
        ReflectionTestUtils.setField(serviceFetchCommon, "validateServiceList", validateServiceList);

        List<IFieldHandleService> fieldHandleServiceList = Lists.newArrayList(amountFieldHandleService,repayFieldHandleService);
        ReflectionTestUtils.setField(serviceFetchCommon, "fieldHandleServiceList", fieldHandleServiceList);

        ReflectionTestUtils.setField(repayFieldHandleService, "configsUtil", configsUtil);

        Mockito.when(paramsMapConfigWrapMapper.queryByChannelAndInterfaceCodeAndParamType(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String paramType = e.getArgumentAt(2, String.class);
                    String str = "[{\"channel\":\"YQG\",\"createAt\":1685002972000,\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{},\\\"RANGE\\\":{\\\"min\\\":500}}\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"AMOUNT\\\",\\\"method\\\":\\\"doubleYuan2Fen\\\",\\\"handleParam\\\":{\\\"doubleAmount\\\":\\\"$.data.amount\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AmountFieldHandleVo\\\"}\",\"fieldKey\":\"amount\",\"fieldName\":\"选择金额\",\"fieldParent\":\"data\",\"id\":842,\"innerFieldPath\":\"$.amount\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"lendTrial\",\"level\":1,\"outerFieldPath\":\"$.data.amount\",\"outerFieldType\":\"Double\",\"paramType\":\"REQUEST\",\"updateAt\":1685002972000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685002972000,\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"credit_no\",\"fieldName\":\"授信编号\",\"fieldParent\":\"data\",\"id\":841,\"innerFieldPath\":\"$.userId\",\"innerFieldType\":\"String\",\"interfaceCode\":\"lendTrial\",\"level\":1,\"outerFieldPath\":\"$.data.credit_no\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateAt\":1685002972000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685002972000,\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"data\",\"fieldName\":\"请求体\",\"id\":840,\"interfaceCode\":\"lendTrial\",\"level\":0,\"outerFieldPath\":\"$.data\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateAt\":1685002972000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685002972000,\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"period\",\"fieldName\":\"选择期限\",\"fieldParent\":\"data\",\"id\":843,\"innerFieldPath\":\"$.stage\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"lendTrial\",\"level\":1,\"outerFieldPath\":\"$.data.period\",\"outerFieldType\":\"Integer\",\"paramType\":\"REQUEST\",\"updateAt\":1685002972000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685002972000,\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"sign\",\"fieldName\":\"签名\",\"id\":839,\"interfaceCode\":\"lendTrial\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateAt\":1685002972000,\"updateBy\":\"SYSTEM\"}]";
                    if(ParamTypeEnum.RESPONSE.name().equals(paramType)){
                        str = "[{\"channel\":\"YQG\",\"createAt\":1685003415000,\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"AMOUNT\\\",\\\"method\\\":\\\"fen2DoubleYuan\\\",\\\"handleParam\\\":{\\\"integerAmount\\\":\\\"$.amount\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AmountFieldHandleVo\\\"}\",\"fieldKey\":\"amount\",\"fieldName\":\"应还金额\",\"fieldParent\":\"detail_plans\",\"id\":881,\"innerFieldPath\":\"$.amount\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"lendTrial\",\"level\":1,\"outerFieldPath\":\"$.amount\",\"outerFieldType\":\"Double\",\"paramType\":\"RESPONSE\",\"updateAt\":1685003415000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685003415000,\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"REPAY\\\",\\\"method\\\":\\\"yqgCanPrepay\\\",\\\"handleParam\\\":{\\\"channel\\\":\\\"YQG\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.RepayFieldHandleVo\\\"}\",\"fieldKey\":\"can_prepay\",\"fieldName\":\"能否提前结清\",\"id\":877,\"interfaceCode\":\"lendTrial\",\"level\":0,\"outerFieldPath\":\"$.can_prepay\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateAt\":1685003415000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685003415000,\"createBy\":\"SYSTEM\",\"fieldKey\":\"can_repay_time\",\"fieldName\":\"最早还款日\",\"fieldParent\":\"detail_plans\",\"id\":879,\"innerFieldPath\":\"$.dueTime\",\"innerFieldType\":\"Long\",\"interfaceCode\":\"lendTrial\",\"level\":1,\"outerFieldPath\":\"$.can_repay_time\",\"outerFieldType\":\"Long\",\"paramType\":\"RESPONSE\",\"updateAt\":1685003415000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685003415000,\"createBy\":\"SYSTEM\",\"fieldKey\":\"detail_plans\",\"fieldName\":\"分期详情\",\"id\":876,\"innerFieldPath\":\"$.repayPlans\",\"innerFieldType\":\"List<Object>\",\"interfaceCode\":\"lendTrial\",\"level\":0,\"outerFieldPath\":\"$.detail_plans\",\"outerFieldType\":\"List<Object>\",\"paramType\":\"RESPONSE\",\"updateAt\":1685003415000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685003415000,\"createBy\":\"SYSTEM\",\"fieldKey\":\"due_time\",\"fieldName\":\"最晚还款日\",\"fieldParent\":\"detail_plans\",\"id\":880,\"innerFieldPath\":\"$.dueTime\",\"innerFieldType\":\"Long\",\"interfaceCode\":\"lendTrial\",\"level\":1,\"outerFieldPath\":\"$.due_time\",\"outerFieldType\":\"Long\",\"paramType\":\"RESPONSE\",\"updateAt\":1685003415000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685003415000,\"createBy\":\"SYSTEM\",\"fieldKey\":\"extra_info\",\"fieldName\":\"额外信息\",\"id\":875,\"interfaceCode\":\"lendTrial\",\"level\":0,\"outerFieldPath\":\"$.extra_info\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateAt\":1685003415000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685003415000,\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"AMOUNT\\\",\\\"method\\\":\\\"fen2DoubleYuan\\\",\\\"handleParam\\\":{\\\"integerAmount\\\":\\\"$.fee\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AmountFieldHandleVo\\\"}\",\"fieldKey\":\"interest\",\"fieldName\":\"应还利息\",\"fieldParent\":\"detail_plans\",\"id\":883,\"innerFieldPath\":\"$.fee\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"lendTrial\",\"level\":1,\"outerFieldPath\":\"$.interest\",\"outerFieldType\":\"Double\",\"paramType\":\"RESPONSE\",\"updateAt\":1685003415000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685003415000,\"createBy\":\"SYSTEM\",\"fieldKey\":\"other_fee\",\"fieldName\":\"应还其他费用\",\"fieldParent\":\"detail_plans\",\"id\":885,\"interfaceCode\":\"lendTrial\",\"level\":1,\"outerFieldPath\":\"$.other_fee\",\"outerFieldType\":\"Double\",\"paramType\":\"RESPONSE\",\"updateAt\":1685003415000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685003415000,\"createBy\":\"SYSTEM\",\"fieldKey\":\"period_no\",\"fieldName\":\"期数\",\"fieldParent\":\"detail_plans\",\"id\":878,\"innerFieldPath\":\"$.periodNo\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"lendTrial\",\"level\":1,\"outerFieldPath\":\"$.period_no\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateAt\":1685003415000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685003415000,\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"AMOUNT\\\",\\\"method\\\":\\\"fen2DoubleYuan\\\",\\\"handleParam\\\":{\\\"integerAmount\\\":\\\"$.principal\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AmountFieldHandleVo\\\"}\",\"fieldKey\":\"principal\",\"fieldName\":\"应还本金\",\"fieldParent\":\"detail_plans\",\"id\":882,\"innerFieldPath\":\"$.principal\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"lendTrial\",\"level\":1,\"outerFieldPath\":\"$.principal\",\"outerFieldType\":\"Double\",\"paramType\":\"RESPONSE\",\"updateAt\":1685003415000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685003415000,\"createBy\":\"SYSTEM\",\"fieldKey\":\"remark\",\"fieldName\":\"备注\",\"fieldParent\":\"detail_plans\",\"id\":886,\"interfaceCode\":\"lendTrial\",\"level\":1,\"outerFieldPath\":\"$.remark\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateAt\":1685003415000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685003415000,\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"AMOUNT\\\",\\\"method\\\":\\\"fen2DoubleYuan\\\",\\\"handleParam\\\":{\\\"integerAmount\\\":\\\"$.warrantyFee\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AmountFieldHandleVo\\\"}\",\"fieldKey\":\"service_fee\",\"fieldName\":\"应还服务费\",\"fieldParent\":\"detail_plans\",\"id\":884,\"innerFieldPath\":\"$.warrantyFee\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"lendTrial\",\"level\":1,\"outerFieldPath\":\"$.service_fee\",\"outerFieldType\":\"Double\",\"paramType\":\"RESPONSE\",\"updateAt\":1685003415000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685003415000,\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"AMOUNT\\\",\\\"method\\\":\\\"fen2DoubleYuan\\\",\\\"handleParam\\\":{\\\"integerAmount\\\":\\\"$.actualAmount\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AmountFieldHandleVo\\\"}\",\"fieldKey\":\"total_actual_amount\",\"fieldName\":\"到账金额\",\"id\":868,\"innerFieldPath\":\"$.actualAmount\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"lendTrial\",\"level\":0,\"outerFieldPath\":\"$.actual_amount\",\"outerFieldType\":\"Double\",\"paramType\":\"RESPONSE\",\"updateAt\":1685003415000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685003415000,\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"AMOUNT\\\",\\\"method\\\":\\\"fen2DoubleYuan\\\",\\\"handleParam\\\":{\\\"integerAmount\\\":\\\"$.repayAmount\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AmountFieldHandleVo\\\"}\",\"fieldKey\":\"total_amount\",\"fieldName\":\"应还金额\",\"id\":869,\"innerFieldPath\":\"$.repayAmount\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"lendTrial\",\"level\":0,\"outerFieldPath\":\"$.amount\",\"outerFieldType\":\"Double\",\"paramType\":\"RESPONSE\",\"updateAt\":1685003415000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685003415000,\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"AMOUNT\\\",\\\"method\\\":\\\"fen2DoubleYuan\\\",\\\"handleParam\\\":{\\\"integerAmount\\\":\\\"$.fee\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AmountFieldHandleVo\\\"}\",\"fieldKey\":\"total_interest\",\"fieldName\":\"应还利息\",\"id\":871,\"innerFieldPath\":\"$.fee\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"lendTrial\",\"level\":0,\"outerFieldPath\":\"$.interest\",\"outerFieldType\":\"Double\",\"paramType\":\"RESPONSE\",\"updateAt\":1685003415000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685003415000,\"createBy\":\"SYSTEM\",\"fieldKey\":\"total_other_fee\",\"fieldName\":\"应还其他费用\",\"id\":873,\"interfaceCode\":\"lendTrial\",\"level\":0,\"outerFieldPath\":\"$.other_fee\",\"outerFieldType\":\"Double\",\"paramType\":\"RESPONSE\",\"updateAt\":1685003415000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685003415000,\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"AMOUNT\\\",\\\"method\\\":\\\"fen2DoubleYuan\\\",\\\"handleParam\\\":{\\\"integerAmount\\\":\\\"$.principal\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AmountFieldHandleVo\\\"}\",\"fieldKey\":\"total_principal\",\"fieldName\":\"应还本金\",\"id\":870,\"innerFieldPath\":\"$.principal\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"lendTrial\",\"level\":0,\"outerFieldPath\":\"$.principal\",\"outerFieldType\":\"Double\",\"paramType\":\"RESPONSE\",\"updateAt\":1685003415000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685003415000,\"createBy\":\"SYSTEM\",\"fieldKey\":\"total_remark\",\"fieldName\":\"备注\",\"id\":874,\"interfaceCode\":\"lendTrial\",\"level\":0,\"outerFieldPath\":\"$.remark\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateAt\":1685003415000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685003415000,\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"AMOUNT\\\",\\\"method\\\":\\\"fen2DoubleYuan\\\",\\\"handleParam\\\":{\\\"integerAmount\\\":\\\"$.warrantyFee\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AmountFieldHandleVo\\\"}\",\"fieldKey\":\"total_service_fee\",\"fieldName\":\"应还服务费\",\"id\":872,\"innerFieldPath\":\"$.warrantyFee\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"lendTrial\",\"level\":0,\"outerFieldPath\":\"$.service_fee\",\"outerFieldType\":\"Double\",\"paramType\":\"RESPONSE\",\"updateAt\":1685003415000,\"updateBy\":\"SYSTEM\"}]";
                    }
                    return JSON.parseArray(str, ParamsMapConfig.class);
                });

        Mockito.when(interfaceConfigWrapMapper.queryByChannelAndInterfaceTypeAndMethodValue(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"channel\":\"YQG\",\"createAt\":1684920578000,\"createBy\":\"SYSTEM\",\"id\":17,\"interfaceCode\":\"lendTrial\",\"interfaceName\":\"借款试算\",\"interfaceType\":\"HTTP_IN\",\"methodField\":\"$.method\",\"methodValue\":\"/yqg/api/v2/loan/trial\",\"serviceType\":\"lendTrial\",\"updateAt\":1684920578000,\"updateBy\":\"SYSTEM\",\"useConfig\":true}";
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
            HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME,YQG.getChannel());
            HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD,"/yqg/api/v2/loan/trial");
            HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID,"lendTrial");
            Request request = configConvert.convertorToRequest("{\"data\":{\"amount\":1000.00,\"period\":3,\"credit_no\":\"166562050117\"},\"method\":\"/yqg/api/v2/loan/trial\",\"profile\":\"111\"}", LendTrialRequest.class);
            System.out.println(JSON.toJSONString(request));
        }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME,YQG.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD,"/yqg/api/v2/loan/trial");
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID,"lendTrial");
        LendTrialResponse lendTrialResponse = JSON.parseObject("{\"actualAmount\":100000,\"assetBank\":\"HTBANK\",\"bank\":\"HTBANK\",\"bankAreas\":[\"福建省/厦门市\",\"福建省/福州市\",\"福建市/泉州市\",\"福建其他城市\",\"以上都不是\"],\"customerIRR\":35.99000,\"fee\":1102,\"principal\":100000,\"rateDesc\":\"您的核批月利率为2.02%，每月等额本息还款。\",\"remark\":\"本金1000.0元，利息11.02元\",\"repayAmount\":106057,\"repayPlans\":[{\"amount\":35352,\"dueTime\":1687968000000,\"fee\":550,\"periodNo\":1,\"principal\":33151,\"warrantyFee\":1651},{\"amount\":35352,\"dueTime\":1690646400000,\"fee\":368,\"periodNo\":2,\"principal\":33333,\"warrantyFee\":1651},{\"amount\":35353,\"dueTime\":1693324800000,\"fee\":184,\"periodNo\":3,\"principal\":33516,\"warrantyFee\":1653}],\"requestNo\":\"e30fff54b2dc42bcb76d769c0ce9e389\",\"result\":\"S\",\"userId\":\"16402474\",\"warrantyFee\":4955}", LendTrialResponse.class);
        Object o = configConvert.convertToDto(lendTrialResponse);
        System.out.println(JSON.toJSONString(o));

    }
}