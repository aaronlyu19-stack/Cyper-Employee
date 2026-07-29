package cn.caijiajia.channelcore.difference.yqg.conver.repay;

import cn.caijiajia.channelcore.config.constants.ParamTypeEnum;
import cn.caijiajia.channelcore.config.conver.CommonConvertor;
import cn.caijiajia.channelcore.config.conver.ConfigConvert;
import cn.caijiajia.channelcore.config.conver.repay.RepayPlanConvertor;
import cn.caijiajia.channelcore.config.service.InterfaceService;
import cn.caijiajia.channelcore.config.service.ParamsMapService;
import cn.caijiajia.channelcore.config.service.ServiceFetchCommon;
import cn.caijiajia.channelcore.config.service.ValidateHandleService;
import cn.caijiajia.channelcore.config.service.convert.ParamHandleService;
import cn.caijiajia.channelcore.config.service.convert.ParamMapServiceImpl;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.config.service.handle.*;
import cn.caijiajia.channelcore.config.service.validate.*;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.ParamsMapConfigWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.InterfaceConfig;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.ParamsMapConfig;
import cn.caijiajia.channelcore.difference.yqg.constants.YqgMethods;
import cn.caijiajia.channelcore.difference.yqg.service.lend.YqgLendResultService;
import cn.caijiajia.channelcore.difference.yqg.service.repay.YqgRepayPlanConvertServiceImpl;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.dict.ApiLendPurposeDictService;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Joiner;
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
 * @date 2023/5/31 14:00
 */
public class YqgRepayPlanConvertorTest {

    @InjectMocks
    private ConfigConvert configConvert;
    @Spy
    private ParamHandleService paramHandleService;
    @Mock
    private InterfaceService interfaceService;
    @Spy
    private ParamsMapService paramsMapService;
    @Spy
    private ParamMapServiceImpl paramMapService;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private ParamsMapConfigWrapMapper paramsMapConfigWrapMapper;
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
    @Spy
    private BankFieldHandleService bankFieldHandleService;
    @Spy
    private LendFieldHandleService lendFieldHandleService;
    @Spy
    private RepayPlanConvertor repayPlanConvertor;
    @Spy
    private YqgRepayPlanConvertServiceImpl yqgRepayPlanConvertService;
    @Spy
    private ValidateHandleService validateHandleService;
    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private ApiLendPurposeDictService apiLendPurposeDictService;
    @Spy
    private YqgLendResultService yqgLendResultService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
        ReflectionTestUtils.setField(yqgRepayPlanConvertService, "yqgLendResultService", yqgLendResultService);

        ReflectionTestUtils.setField(lendFieldHandleService, "lendBasicService", lendBasicService);
        ReflectionTestUtils.setField(lendFieldHandleService, "apiLendPurposeDictService", apiLendPurposeDictService);
        ReflectionTestUtils.setField(repayFieldHandleService, "configsUtil", configsUtil);

        ReflectionTestUtils.setField(validateHandleService, "serviceFetchCommon", serviceFetchCommon);

        Map<String, IConvertService> convertServiceMap = Maps.newHashMap();
        convertServiceMap.put(Joiner.on("_").join(YQG.getChannel(), yqgRepayPlanConvertService.scene()),yqgRepayPlanConvertService);
        ReflectionTestUtils.setField(repayPlanConvertor, "convertServiceMap", convertServiceMap);

        ReflectionTestUtils.setField(repayPlanConvertor, "paramHandleService", paramHandleService);
        ReflectionTestUtils.setField(repayPlanConvertor, "iConvertService", yqgRepayPlanConvertService);

        Map<String, CommonConvertor> commonConvertorMap = Maps.newHashMap();
        commonConvertorMap.put(YqgMethods.REPAY_PLAN.getRouteKey(), repayPlanConvertor);
        ReflectionTestUtils.setField(configConvert, "commonConvertorMap", commonConvertorMap);

        List<IFieldHandleService> fieldHandleServiceList = Lists.newArrayList(amountFieldHandleService, repayFieldHandleService,
                bankFieldHandleService, lendFieldHandleService);
        ReflectionTestUtils.setField(serviceFetchCommon, "fieldHandleServiceList", fieldHandleServiceList);

        List<IValidateService> validateServiceList = Lists.newArrayList(rangeValidateService, notEmptyValidateService,
                enumValidateService, notNullValidateService);
        ReflectionTestUtils.setField(serviceFetchCommon, "validateServiceList", validateServiceList);

        ReflectionTestUtils.setField(paramMapService, "validateHandleService", validateHandleService);
        ReflectionTestUtils.setField(paramMapService, "serviceFetchCommon", serviceFetchCommon);

        ReflectionTestUtils.setField(paramHandleService, "paramsMapService", paramsMapService);
        ReflectionTestUtils.setField(paramHandleService, "interfaceService", interfaceService);
        ReflectionTestUtils.setField(paramHandleService, "paramMapService", paramMapService);

        ReflectionTestUtils.setField(paramsMapService, "serviceFetchCommon", serviceFetchCommon);
        ReflectionTestUtils.setField(paramsMapService, "configsUtil", configsUtil);
        ReflectionTestUtils.setField(paramsMapService, "paramsMapConfigWrapMapper", paramsMapConfigWrapMapper);

        Mockito.when(lendBasicService.queryBySerialAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e->{
                    String param = "{\"amount\":100000,\"bankCardNo\":\"6212252303562781907\",\"channel\":\"YQG\",\"createdAt\":1685414782000,\"cuid\":\"16402474\",\"id\":2684,\"lendDate\":1685376000000,\"lentTime\":1685416695000,\"loanStatus\":\"LEND_SUCCESS\",\"message\":\"已放款\",\"orderNo\":\"AS202305301000014\",\"purpose\":\"1\",\"serial\":\"164587660038\",\"stage\":3,\"uid\":\"fb7993ad-caa3-4caa-bf5e-1124ef0ff53f\",\"updatedAt\":1685416695000}";
                    return JSON.parseObject(param, LendOrder.class);
                });

        Mockito.when(interfaceService.loadInterfaceConfig(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String str = "{\"channel\":\"YQG\",\"createAt\":1685417729000,\"createBy\":\"SYSTEM\",\"id\":45,\"interfaceCode\":\"repayPlan\",\"interfaceName\":\"还款计划\",\"interfaceType\":\"HTTP_IN\",\"methodField\":\"$.method\",\"methodValue\":\"/yqg/api/v1/repayment/getRepayPlan\",\"serviceType\":\"repayPlan\",\"updateAt\":1685417729000,\"updateBy\":\"SYSTEM\",\"useConfig\":true}";
                    return JSON.parseObject(str, InterfaceConfig.class);
                });

        Mockito.when(paramsMapConfigWrapMapper.queryByChannelAndInterfaceCodeAndParamType(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(e -> {
                    String paramType = e.getArgumentAt(2, String.class);
                    String str = "[{\"channel\":\"YQG\",\"createAt\":1685513395000,\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"data\",\"fieldName\":\"请求体\",\"id\":1349,\"interfaceCode\":\"repayPlan\",\"level\":0,\"outerFieldPath\":\"$.data\",\"outerFieldType\":\"Object\",\"paramType\":\"REQUEST\",\"updateAt\":1685513395000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685513395000,\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"order_no\",\"fieldName\":\"订单编号\",\"fieldParent\":\"data\",\"id\":1350,\"innerFieldPath\":\"$.thirdOrderNo\",\"innerFieldType\":\"String\",\"interfaceCode\":\"repayPlan\",\"level\":1,\"outerFieldPath\":\"$.data.order_no\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateAt\":1685513395000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685513395000,\"createBy\":\"SYSTEM\",\"fieldCheck\":\"{\\\"NOTNULL\\\":{}}\",\"fieldKey\":\"sign\",\"fieldName\":\"签名\",\"id\":1348,\"interfaceCode\":\"repayPlan\",\"level\":0,\"outerFieldPath\":\"$.sign\",\"outerFieldType\":\"String\",\"paramType\":\"REQUEST\",\"updateAt\":1685513395000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685513395000,\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"LEND\\\",\\\"method\\\":\\\"queryLendOrderBySerial\\\",\\\"handleParam\\\":{\\\"serial\\\":\\\"$.data.order_no\\\",\\\"channel\\\":\\\"YQG\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.LendFieldHandleVo\\\"}\",\"fieldHandleValue\":\"$.cuid\",\"fieldKey\":\"userId\",\"fieldName\":\"授信编号\",\"fieldParent\":\"data\",\"id\":1351,\"innerFieldPath\":\"$.userId\",\"innerFieldType\":\"String\",\"interfaceCode\":\"repayPlan\",\"level\":1,\"paramType\":\"REQUEST\",\"updateAt\":1685513395000,\"updateBy\":\"SYSTEM\"}]";
                    if (ParamTypeEnum.RESPONSE.name().equals(paramType)) {
                        str = "[{\"channel\":\"YQG\",\"createAt\":1685513395000,\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"AMOUNT\\\",\\\"method\\\":\\\"fen2DoubleYuan\\\",\\\"handleParam\\\":{\\\"integerAmount\\\":\\\"$.amount\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AmountFieldHandleVo\\\"}\",\"fieldKey\":\"amount\",\"fieldName\":\"应还金额\",\"fieldParent\":\"detail_plans\",\"id\":1358,\"innerFieldPath\":\"$.amount\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"repayPlan\",\"level\":1,\"outerFieldPath\":\"$.amount\",\"outerFieldType\":\"Double\",\"paramType\":\"RESPONSE\",\"updateAt\":1685513395000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685513395000,\"createBy\":\"SYSTEM\",\"fieldKey\":\"bill_status\",\"fieldName\":\"当期状态\",\"fieldParent\":\"detail_plans\",\"id\":1372,\"interfaceCode\":\"repayPlan\",\"level\":1,\"outerFieldPath\":\"$.bill_status\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateAt\":1685513395000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685513395000,\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"REPAY\\\",\\\"method\\\":\\\"yqgCanPrepay\\\",\\\"handleParam\\\":{\\\"channel\\\":\\\"YQG\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.RepayFieldHandleVo\\\"}\",\"fieldKey\":\"can_prepay\",\"fieldName\":\"是否支持提前结清\",\"id\":1354,\"interfaceCode\":\"repayPlan\",\"level\":0,\"outerFieldPath\":\"$.can_prepay\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateAt\":1685513395000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685513395000,\"createBy\":\"SYSTEM\",\"fieldKey\":\"can_repay_time\",\"fieldName\":\"最早还款日\",\"fieldParent\":\"detail_plans\",\"id\":1356,\"innerFieldPath\":\"$.dueTime\",\"innerFieldType\":\"Long\",\"interfaceCode\":\"repayPlan\",\"level\":1,\"outerFieldPath\":\"$.can_repay_time\",\"outerFieldType\":\"Long\",\"paramType\":\"RESPONSE\",\"updateAt\":1685513395000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685513395000,\"createBy\":\"SYSTEM\",\"fieldKey\":\"detail_plans\",\"fieldName\":\"还款详情\",\"id\":1353,\"innerFieldPath\":\"$.repayPlans\",\"innerFieldType\":\"List<Object>\",\"interfaceCode\":\"repayPlan\",\"level\":0,\"outerFieldPath\":\"$.detail_plans\",\"outerFieldType\":\"List<Object>\",\"paramType\":\"RESPONSE\",\"updateAt\":1685513395000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685513395000,\"createBy\":\"SYSTEM\",\"fieldKey\":\"due_time\",\"fieldName\":\"最晚还款日\",\"fieldParent\":\"detail_plans\",\"id\":1357,\"innerFieldPath\":\"$.dueTime\",\"innerFieldType\":\"Long\",\"interfaceCode\":\"repayPlan\",\"level\":1,\"outerFieldPath\":\"$.due_time\",\"outerFieldType\":\"Long\",\"paramType\":\"RESPONSE\",\"updateAt\":1685513395000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685513395000,\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"AMOUNT\\\",\\\"method\\\":\\\"fen2DoubleYuan\\\",\\\"handleParam\\\":{\\\"integerAmount\\\":\\\"$.fee\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AmountFieldHandleVo\\\"}\",\"fieldKey\":\"interest\",\"fieldName\":\"应还利息\",\"fieldParent\":\"detail_plans\",\"id\":1360,\"innerFieldPath\":\"$.fee\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"repayPlan\",\"level\":1,\"outerFieldPath\":\"$.interest\",\"outerFieldType\":\"Double\",\"paramType\":\"RESPONSE\",\"updateAt\":1685513395000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685513395000,\"createBy\":\"SYSTEM\",\"fieldKey\":\"order_no\",\"fieldName\":\"订单编号\",\"id\":1352,\"innerFieldPath\":\"$.thirdOrderNo\",\"innerFieldType\":\"String\",\"interfaceCode\":\"repayPlan\",\"level\":0,\"outerFieldPath\":\"$.order_no\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateAt\":1685513395000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685513395000,\"createBy\":\"SYSTEM\",\"fieldKey\":\"other_fee\",\"fieldName\":\"应还其他费用\",\"fieldParent\":\"detail_plans\",\"id\":1362,\"interfaceCode\":\"repayPlan\",\"level\":1,\"outerFieldPath\":\"$.other_fee\",\"outerFieldType\":\"Double\",\"paramType\":\"RESPONSE\",\"updateAt\":1685513395000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685513395000,\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"AMOUNT\\\",\\\"method\\\":\\\"fen2DoubleYuan\\\",\\\"handleParam\\\":{\\\"integerAmount\\\":\\\"$.interest\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AmountFieldHandleVo\\\"}\",\"fieldKey\":\"overdue_interest\",\"fieldName\":\"应还罚息\",\"fieldParent\":\"detail_plans\",\"id\":1363,\"innerFieldPath\":\"$.interest\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"repayPlan\",\"level\":1,\"outerFieldPath\":\"$.overdue_interest\",\"outerFieldType\":\"Double\",\"paramType\":\"RESPONSE\",\"updateAt\":1685513395000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685513395000,\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"AMOUNT\\\",\\\"method\\\":\\\"fen2DoubleYuan\\\",\\\"handleParam\\\":{\\\"integerAmount\\\":\\\"$.actAmount\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AmountFieldHandleVo\\\"}\",\"fieldKey\":\"paid_amount\",\"fieldName\":\"已还金额\",\"fieldParent\":\"detail_plans\",\"id\":1364,\"innerFieldPath\":\"$.actAmount\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"repayPlan\",\"level\":1,\"outerFieldPath\":\"$.paid_amount\",\"outerFieldType\":\"Double\",\"paramType\":\"RESPONSE\",\"updateAt\":1685513395000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685513395000,\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"AMOUNT\\\",\\\"method\\\":\\\"fen2DoubleYuan\\\",\\\"handleParam\\\":{\\\"integerAmount\\\":\\\"$.actFe\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AmountFieldHandleVo\\\"}\",\"fieldKey\":\"paid_interest\",\"fieldName\":\"已还利息\",\"fieldParent\":\"detail_plans\",\"id\":1366,\"innerFieldPath\":\"$.actFee\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"repayPlan\",\"level\":1,\"outerFieldPath\":\"$.paid_interest\",\"outerFieldType\":\"Double\",\"paramType\":\"RESPONSE\",\"updateAt\":1685513395000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685513395000,\"createBy\":\"SYSTEM\",\"fieldKey\":\"paid_other_fee\",\"fieldName\":\"已还其他费用\",\"fieldParent\":\"detail_plans\",\"id\":1369,\"interfaceCode\":\"repayPlan\",\"level\":1,\"outerFieldPath\":\"$.paid_other_fee\",\"outerFieldType\":\"Double\",\"paramType\":\"RESPONSE\",\"updateAt\":1685513395000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685513395000,\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"AMOUNT\\\",\\\"method\\\":\\\"fen2DoubleYuan\\\",\\\"handleParam\\\":{\\\"integerAmount\\\":\\\"$.actInterest\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AmountFieldHandleVo\\\"}\",\"fieldKey\":\"paid_overdue_interest\",\"fieldName\":\"已还罚息\",\"fieldParent\":\"detail_plans\",\"id\":1368,\"innerFieldPath\":\"$.actInterest\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"repayPlan\",\"level\":1,\"outerFieldPath\":\"$.paid_overdue_interest\",\"outerFieldType\":\"Double\",\"paramType\":\"RESPONSE\",\"updateAt\":1685513395000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685513395000,\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"AMOUNT\\\",\\\"method\\\":\\\"fen2DoubleYuan\\\",\\\"handleParam\\\":{\\\"integerAmount\\\":\\\"$.actPrincipal\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AmountFieldHandleVo\\\"}\",\"fieldKey\":\"paid_principal\",\"fieldName\":\"已还本金\",\"fieldParent\":\"detail_plans\",\"id\":1365,\"innerFieldPath\":\"$.actPrincipal\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"repayPlan\",\"level\":1,\"outerFieldPath\":\"$.paid_principal\",\"outerFieldType\":\"Double\",\"paramType\":\"RESPONSE\",\"updateAt\":1685513395000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685513395000,\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"AMOUNT\\\",\\\"method\\\":\\\"fen2DoubleYuan\\\",\\\"handleParam\\\":{\\\"integerAmount\\\":\\\"$.actWarrantyFee\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AmountFieldHandleVo\\\"}\",\"fieldKey\":\"paid_service_fee\",\"fieldName\":\"已还服务费\",\"fieldParent\":\"detail_plans\",\"id\":1367,\"innerFieldPath\":\"$.actWarrantyFee\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"repayPlan\",\"level\":1,\"outerFieldPath\":\"$.paid_service_fee\",\"outerFieldType\":\"Double\",\"paramType\":\"RESPONSE\",\"updateAt\":1685513395000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685513395000,\"createBy\":\"SYSTEM\",\"fieldKey\":\"period_no\",\"fieldName\":\"期数\",\"fieldParent\":\"detail_plans\",\"id\":1355,\"innerFieldPath\":\"$.periodNo\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"repayPlan\",\"level\":1,\"outerFieldPath\":\"$.period_no\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateAt\":1685513395000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685513395000,\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"AMOUNT\\\",\\\"method\\\":\\\"fen2DoubleYuan\\\",\\\"handleParam\\\":{\\\"integerAmount\\\":\\\"$.principal\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AmountFieldHandleVo\\\"}\",\"fieldKey\":\"principal\",\"fieldName\":\"应还本金\",\"fieldParent\":\"detail_plans\",\"id\":1359,\"innerFieldPath\":\"$.principal\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"repayPlan\",\"level\":1,\"outerFieldPath\":\"$.principal\",\"outerFieldType\":\"Double\",\"paramType\":\"RESPONSE\",\"updateAt\":1685513395000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685513395000,\"createBy\":\"SYSTEM\",\"fieldKey\":\"reduce_fee\",\"fieldName\":\"减免金额\",\"fieldParent\":\"detail_plans\",\"id\":1371,\"interfaceCode\":\"repayPlan\",\"level\":1,\"outerFieldPath\":\"$.reduce_fee\",\"outerFieldType\":\"Double\",\"paramType\":\"RESPONSE\",\"updateAt\":1685513395000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685513395000,\"createBy\":\"SYSTEM\",\"fieldKey\":\"remark\",\"fieldName\":\"当期还款金额组成\",\"fieldParent\":\"detail_plans\",\"id\":1374,\"interfaceCode\":\"repayPlan\",\"level\":1,\"outerFieldPath\":\"$.remark\",\"outerFieldType\":\"String\",\"paramType\":\"RESPONSE\",\"updateAt\":1685513395000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685513395000,\"createBy\":\"SYSTEM\",\"fieldHandleType\":\"{\\\"handleType\\\":\\\"AMOUNT\\\",\\\"method\\\":\\\"fen2DoubleYuan\\\",\\\"handleParam\\\":{\\\"integerAmount\\\":\\\"$.warrantyFee\\\"},\\\"className\\\":\\\"cn.caijiajia.channelcore.config.service.handle.item.AmountFieldHandleVo\\\"}\",\"fieldKey\":\"service_fee\",\"fieldName\":\"应还服务费\",\"fieldParent\":\"detail_plans\",\"id\":1361,\"innerFieldPath\":\"$.warrantyFee\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"repayPlan\",\"level\":1,\"outerFieldPath\":\"$.service_fee\",\"outerFieldType\":\"Double\",\"paramType\":\"RESPONSE\",\"updateAt\":1685513395000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685513395000,\"createBy\":\"SYSTEM\",\"fieldKey\":\"success_time\",\"fieldName\":\"当期成功还款时间\",\"fieldParent\":\"detail_plans\",\"id\":1373,\"innerFieldPath\":\"$.payOffTime\",\"innerFieldType\":\"Integer\",\"interfaceCode\":\"repayPlan\",\"level\":1,\"outerFieldPath\":\"$.success_time\",\"outerFieldType\":\"Long\",\"paramType\":\"RESPONSE\",\"updateAt\":1685513395000,\"updateBy\":\"SYSTEM\"},{\"channel\":\"YQG\",\"createAt\":1685513395000,\"createBy\":\"SYSTEM\",\"fieldKey\":\"tag\",\"fieldName\":\"特殊情况\",\"fieldParent\":\"detail_plans\",\"id\":1370,\"interfaceCode\":\"repayPlan\",\"level\":1,\"outerFieldPath\":\"$.tag\",\"outerFieldType\":\"Integer\",\"paramType\":\"RESPONSE\",\"updateAt\":1685513395000,\"updateBy\":\"SYSTEM\"}]";
                    }
                    return JSON.parseArray(str, ParamsMapConfig.class);
                });

        Mockito.when(configsUtil.configVersion(Mockito.anyString()))
                .thenAnswer(e -> "1");

        Mockito.when(configsUtil.fetchChannelConfigV2(Mockito.anyString()))
                .thenAnswer(e -> {
                    String param = "{\"accessConfig\":{\"accessFactor\":\"MD5_MOBILE_CERTIFICATE_NO\",\"accessStrategy\":false,\"accessTimeOut\":1500,\"accessTypeList\":[\"AUDIT_CORE\"],\"accessWhiteList\":{},\"checkAccessReject\":false,\"checkAccessRejectDays\":10},\"cardConfig\":{\"cardFunction\":\"YQG\",\"lendBindCardImmediately\":true,\"repayBindCardImmediately\":false,\"signAndLendSubmit\":true,\"signAndRepaySubmit\":false,\"signedAndSendCode\":true},\"channel\":\"YQG\",\"channelBaseConfig\":{\"appBindCardShow\":false,\"appContractShow\":false,\"appId\":\"3020089\",\"appOrderInfoShow\":false,\"businessType\":\"API_ASSET\",\"channelName\":\"洋钱罐\",\"egressAlias\":\"egress_api_yqg\",\"productId\":\"yqgchannel\",\"publicKey\":\"MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCQ6Ur4me0rj9c0PF0SAeDmze8f4X2a1M2BTZM8DzaFVUPCEnktmM8v27D9oMhlE3XZPx1njnMtlfLM702M1viQNGTZ9aVg2AikrETnD45VhxBtf2FIeUYG84nXqJB62p4Mgypn/1JKOga6Io8WzIK5QYJNXiz36KLWEb1R0INjqwIDAQAB\"},\"contractConfig\":{\"bindCard\":\"b\",\"contractUrl\":\"https://c.sit.lattebank.com/channelcore\",\"creditApply\":\"a\",\"filterBindCardCode\":\"e\",\"filterCreditApplyCode\":\"d\",\"filterLendCode\":\"f\",\"forcePopupContractList\":{},\"lend\":\"c\",\"sceneCodes\":[\"APPLY_STEP\",\"BINDCARD_STEP\",\"LOAN_STEP\"],\"signUrlPrefix\":\"https://c.sit.lattebank.com\"},\"creditConfig\":{\"apiAssetLightWhiteList\":[],\"applyChannel\":\"YQG\",\"availableQuotaChangeNotify\":\"/yqg/api/v2/credit/limit/feedBack\",\"creditAccessFeatures\":[],\"creditCoreTokenId\":\"f4a089cf-617e-42de-837e-a0c814e534fe\",\"creditResultNotify\":\"/yqg/api/v2/credit/result/feedBack\",\"creditStrategy\":false,\"creditTemplate\":\"YQG_APPLY\",\"fileDownloadNotify\":\"/yqg/api/v2/credit/image/fetch\",\"newContract\":true,\"supplier\":\"TC\"},\"lendConfig\":{\"againRoute\":false,\"lendAgainSubmit\":false,\"lendProduct\":\"API_ASSET_SELF\",\"lendResultNotify\":\"/yqg/api/v2/loan/confirm/feedBack\",\"lendSource\":\"API_YQG\",\"stageList\":[3,6,12]},\"repayConfig\":{\"canPrepay\":1,\"repayPlanNotify\":\"/yqg/api/v1/repayment/updatePlan\",\"repayResultNotify\":\"/yqg/api/v2/repay/result/feedBack\"}}";
                    return JSON.parseObject(param, ChannelConfig.class);
                });

    }

    @Test
    public void convertorToRequest() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, YQG.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, YqgMethods.REPAY_PLAN.getMethod());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, YqgMethods.REPAY_PLAN.getRouteKey());
        String requestStr = "{\"data\":{\"order_no\":\"164587660038\"},\"method\":\"/yqg/api/v1/repayment/getRepayPlan\",\"profile\":\"111\"}";
        Request request = configConvert.convertorToRequest(requestStr, RepayPlanRequest.class);
        System.out.println(JSON.toJSONString(request));
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, YQG.getChannel());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_METHOD, YqgMethods.REPAY_PLAN.getMethod());
        HttpReqContextLocal.getArgs().put(BIZ_REQUEST_SERVICE_ID, YqgMethods.REPAY_PLAN.getRouteKey());

        HttpReqContextLocal.getArgs().put("serviceData", JSON.parseObject("{\"accountNo\":\"0131624866702216\",\"annualFeeRate\":35.99000000,\"assetId\":\"HTBANK\",\"bank\":\"HTBANK\",\"businessType\":\"API_ASSET\",\"cusOrderNo\":\"316248667035U40611\",\"discountedEarlySettleFee\":0,\"earlySettleAmount\":0,\"exceedDay\":0,\"exceedStatus\":\"M0\",\"feeRate\":0.02999167,\"firstInterestDate\":1682784000000,\"interestRate\":0.00098600,\"lendCardId\":\"ae91dd58-77d5-4b03-91e2-2306be801f0b\",\"lendStatus\":\"LENDING\",\"lendTime\":1685416695000,\"orderNo\":\"AS202305301000014\",\"orderType\":\"API_ASSET\",\"originalEarlySettleFee\":0,\"plans\":[{\"amount\":35352,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":550,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":33151,\"repaidAt\":1681808816000,\"repaymentDate\":1685289600000,\"stageNo\":1,\"stagePlanNo\":\"AS2023053010000140300\",\"warrantyFee\":1651},{\"amount\":35352,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":368,\"interest\":0,\"lateFee\":0,\"leftAmount\":35352,\"leftFee\":368,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":33333,\"leftWarrantyFee\":1651,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":33333,\"repaymentDate\":1687968000000,\"stageNo\":2,\"stagePlanNo\":\"AS2023053010000140301\",\"warrantyFee\":1651},{\"amount\":35353,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":184,\"interest\":0,\"lateFee\":0,\"leftAmount\":35353,\"leftFee\":184,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":33516,\"leftWarrantyFee\":1653,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":33516,\"repaymentDate\":1690560000000,\"stageNo\":3,\"stagePlanNo\":\"AS2023053010000140302\",\"warrantyFee\":1653}],\"principal\":100000,\"totalStage\":3,\"uid\":\"fb7993ad-caa3-4caa-bf5e-1124ef0ff53f\"}", OrderInfoResp.class));

        String requestStr = "{\"canPrepayTime\":1685416695000,\"cardNo\":\"6212252303562781907\",\"repayPlans\":[{\"actAmount\":35352,\"actFee\":550,\"actInterest\":0,\"actLateFee\":0,\"actPrepaymentFee\":0,\"actPrincipal\":33151,\"actWarrantyFee\":1651,\"amount\":35352,\"billStatus\":2,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"dueTime\":1685289600000,\"fee\":550,\"interest\":0,\"lateFee\":0,\"payOffTime\":1681808816000,\"payType\":\"MANUAL_REPAY\",\"periodNo\":1,\"prepaymentFee\":0,\"principal\":33151,\"remark\":\"当期已还清，已还款353.52元\",\"startTime\":1682784000000,\"warrantyFee\":1651},{\"actAmount\":0,\"actFee\":0,\"actInterest\":0,\"actLateFee\":0,\"actPrepaymentFee\":0,\"actPrincipal\":0,\"actWarrantyFee\":0,\"amount\":35352,\"billStatus\":1,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"dueTime\":1687968000000,\"fee\":368,\"interest\":0,\"lateFee\":0,\"periodNo\":2,\"prepaymentFee\":0,\"principal\":33333,\"remark\":\"含本金333.33元，手续费20.19元\",\"startTime\":1685376000000,\"warrantyFee\":1651},{\"actAmount\":0,\"actFee\":0,\"actInterest\":0,\"actLateFee\":0,\"actPrepaymentFee\":0,\"actPrincipal\":0,\"actWarrantyFee\":0,\"amount\":35353,\"billStatus\":1,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"dueTime\":1690560000000,\"fee\":184,\"interest\":0,\"lateFee\":0,\"periodNo\":3,\"prepaymentFee\":0,\"principal\":33516,\"remark\":\"含本金335.16元，手续费18.37元\",\"startTime\":1688054400000,\"warrantyFee\":1653}],\"result\":\"S\",\"thirdOrderNo\":\"164587660038\",\"userId\":\"16402474\"}";
        Object o = configConvert.convertToDto(JSON.parseObject(requestStr, RepayPlanResponse.class));
        System.out.println(JSON.toJSONString(o));
    }
}