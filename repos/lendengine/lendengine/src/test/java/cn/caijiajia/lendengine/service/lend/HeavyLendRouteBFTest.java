package cn.caijiajia.lendengine.service.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.campaignloan.common.resp.CommonResp;
import cn.caijiajia.decisionflow.common.resp.DecisionRouteResp;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.lendengine.common.bo.CustomerStrategyBoV3;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.bo.LendV3AdGrayTransSwitch;
import cn.caijiajia.lendengine.common.config.LendEngineConfig;
import cn.caijiajia.lendengine.common.constant.LendRouteWayEnum;
import cn.caijiajia.lendengine.common.constant.RepaymentEnum;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.lendapply.service.middleware.validator.LendPropertyValidator;
import cn.caijiajia.lendengine.lendapply.service.route.decision.BizDecisionCommonLendRoutePerformer;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendcommonservice.service.input.TcInputMySqlSalveService;
import cn.caijiajia.lendengine.producer.KafkaLendCostProducer;
import cn.caijiajia.lendengine.service.decisionflow.DecisionClientService;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.lend.v3.*;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.*;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.AssetIdFilterFunctions;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Constants;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4RpcResp;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.service.CustomerStrategyV4Service;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import cn.sunline.common.spring.SpringContextUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.validation.SmartValidator;

import java.lang.reflect.Field;
import java.util.*;

import static cn.caijiajia.lendengine.common.constant.BizFlowConstants.FACTS_ADMISSION_LIST;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;


/**
 * 重资产路由bizflow流程测试
 *
 * @author fuxiaofei
 * at 2022/4/26 4:23 下午
 */
public class HeavyLendRouteBFTest {

    @Mock
    LendRouteV3FunctionService functionService;
    @InjectMocks
    private BizRouteV3Service bizRouteV3Service;
    @InjectMocks
    private FundConfigV3Service fundConfigV3Service;

    @Mock
    private Configs configs;

    @InjectMocks
    private FundTcV3Service fundTcV3Service;

    @Mock
    private TcInputMySqlSalveService tcInputMySqlService;

    @InjectMocks
    private PreFundAdV3Service preFundAdV3Service;

    @Mock
    private LendBizCacheProxyService lendBizCacheProxyService;

    @Mock
    private LendRouteInputKeyV3Service lendRouteInputKeyV3Service;

    @InjectMocks
    private FundAdDecisionFlowService fundAdDecisionFlowService;

    @Mock
    private DecisionClientService decisionClientService;

    @Mock
    private LendConcurrentService lendConcurrentService;

    @Mock
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @InjectMocks
    private PostFundAdV3Service postFundAdV3Service;

    @InjectMocks
    private CusStrategyV3Service cusStrategyV3Service;

    @Mock
    private CustomerStrategyV4Service customerStrategyV4Service;

    @Mock
    private CreditAccountFeignClient creditAccountFeignClient;

    @Mock
    private ConfigFunctions configFunctions;

    @InjectMocks
    private PostCusStV3Service postCusStV3Service;

    @InjectMocks
    private PreFundStV3Service preFundStV3Service;

    @Mock
    private AssetIdFilterFunctions assetIdFilterFunctions;

    @InjectMocks
    private LendPropertyValidator validator;

    @Mock
    private SmartValidator smartValidator;

    @Mock
    private BizDecisionCommonLendRoutePerformer commonLendRoutePerformer;

    @InjectMocks
    private FundAiAssetV3Service fundAiAssetV3Service;

    @InjectMocks
    private FundRouterV3Service fundRouterV3Service;

    @InjectMocks
    private FundStWrapperV3Service fundStWrapperV3Service;

    @InjectMocks
    private PostFundStV3Service postFundStV3Service;

    @InjectMocks
    private PreAssemblyV3Service preAssemblyV3Service;

    @Mock
    private FlowTraceProxyUtil flowTraceProxyUtil;

    @Mock
    private ApplicationContext applicationContext;

    @Mock
    private KafkaLendCostProducer kafkaLendCostProducer;

    private String limitReturn = "[{\"accountExtendResp\":{},\"accountNo\":\"0112121783404\",\"accountStatus\":\"ACTIVE\",\"assetsType\":\"HEAVY\",\"availableLimit\":500000,\"businessType\":\"CASH\",\"businessTypeName\":\"现金分期-重\",\"channel\":\"HNB\",\"createdDate\":1608284753000,\"customerAvailableAcl\":500000,\"customerCreditAcl\":900000,\"frozen\":false,\"leafAccount\":true,\"lightAvailableAcl\":0,\"lightCreditAcl\":0,\"limit\":900000,\"limitType\":\"CYCLE\",\"parentBusinessType\":\"CASH_LV2\",\"riskAvailableAcl\":500000,\"riskCreditAcl\":900000,\"uid\":\"1fa3f73d-a41a-4360-a7fd-ed22766d9ea2\",\"usedLimit\":400000}]";

    public static ProcessResult doProcess(ProcessContext<LendRouteContextV3> processContext, BizFlowLendService service) {
        System.out.println(service.getBizNodeName());
        try {
            return service.doProcessAction(processContext, processContext.getRequestParam());
        } catch (Exception e) {
            e.printStackTrace();
            return ProcessResult.builder().processExecStatus(BizFlowStatus.ERROR).build();
        }
    }

    @Before
    public void init() throws Exception {
        MockitoAnnotations.initMocks(this);
        LendEngineConfig lendEngineConfig = new LendEngineConfig();
        LendV3AdGrayTransSwitch lendV3AdGrayTransSwitch = new LendV3AdGrayTransSwitch();
        Map<String, LendV3AdGrayTransSwitch.RouteWay> switchConfig = new HashMap<>();
        switchConfig.put("AD_ER", new LendV3AdGrayTransSwitch.RouteWay(false, null));
        switchConfig.put("AD_SP", new LendV3AdGrayTransSwitch.RouteWay(true, null));
        switchConfig.put("lightStrategyDown", new LendV3AdGrayTransSwitch.RouteWay(false, null));
        switchConfig.put("campaignLoanDown", new LendV3AdGrayTransSwitch.RouteWay(true, null));
        switchConfig.put("AD_DECISION", new LendV3AdGrayTransSwitch.RouteWay(true, null));
        lendV3AdGrayTransSwitch.setSwitchConfig(switchConfig);
        lendEngineConfig.setLendV3AdGrayTransSwitch(lendV3AdGrayTransSwitch);
        when(configs.getLendEngineConfig()).thenReturn(lendEngineConfig);
        Map<String, LendRule> lendRuleMap = new HashMap<>();
        LendRule rule = BizFlowTestUtil.getRule();
        rule.setSupportPolling(true);
        lendRuleMap.put("HTBANK-HTBANK", rule);
        lendRuleMap.put("FOCUS_LOAN-FOCUS_LOAN", rule);
        lendRuleMap.put("JDJR-JDJR_ZSPH", rule);
        when(lendBizCacheProxyService.safetyLendRuleFromFundConfig(any(),
                any())).thenReturn(lendRuleMap);
        Map<String, Integer> unitMap = new HashMap<>();
        unitMap.put("int", 10000);
        when(configs.getLendAmountUnitMap()).thenReturn(unitMap);

        Map<String, Object> adResult = new HashMap<>();
        adResult.put("HTBANK-HTBANK", Boolean.TRUE);
        adResult.put("FOCUS_LOAN-FOCUS_LOAN", Boolean.TRUE);
        adResult.put("JDJR-JDJR_ZSPH", Boolean.TRUE);
        when(lendConcurrentService.executeTask(any(), any(), any())).thenReturn(adResult);

        CustomerStrategyV4RpcResp resp = new CustomerStrategyV4RpcResp();
        CustomerStrategyBoV3 cusStrategy = BizFlowTestUtil.getCusStrategy();
        resp.setCommonResp(new CommonResp());
        resp.getCommonResp().setCode(200);
        resp.getCommonResp().setData(JSON.parseObject(JSON.toJSONString(cusStrategy.getSourceLoanPlanResp())));
        when(customerStrategyV4Service.doFetchCustomerStrategyV2ForLendRoute(any())).thenReturn(resp);
        when(creditAccountFeignClient.listLimitsV1(any())).thenReturn(JSON.parseArray(limitReturn, GetLimitResp.class));

        Field validatorField = preFundStV3Service.getClass().getDeclaredField("validator");
        validatorField.setAccessible(true);
        validatorField.set(preFundStV3Service, this.validator);
        when(assetIdFilterFunctions.filterByStageAndAnnualFeeRate(any(), any(), any(), any(), any(), any()))
                .thenReturn(false);
        when(commonLendRoutePerformer.fetchReqFactsDownGrade(any(), any(), any())).thenReturn(Maps.newHashMap());

        when(functionService.queryProductCdByBizType(any())).thenReturn(Arrays.asList("CASH"));
        when(flowTraceProxyUtil.getBean(PreFundStV3Service.class)).thenReturn(preFundStV3Service);

        Field field;
        try {
            field = SpringContextUtil.class.getDeclaredField("applicationContext");
            field.setAccessible(true);
            field.set(null, applicationContext);
        } catch (Exception e) {
            e.printStackTrace();
        }
        when(applicationContext.getBean(KafkaLendCostProducer.class)).thenReturn(kafkaLendCostProducer);
    }

    @Test
    public void testDoProcess() {
        DecisionRouteResp decisionRouteResp = new DecisionRouteResp();
        ProcessContext<LendRouteContextV3> processContext = BizFlowTestUtil.getProcessContext();
        LendRouteContextV3 context = processContext.getRequestParam();
        context.getLendRouteBoV3().setRepayType(RepaymentEnum.PLAN_REPAY.name());
        doProcess(decisionRouteResp, processContext, context);
        // 预借款
        decisionRouteResp = new DecisionRouteResp();
        processContext = BizFlowTestUtil.getProcessContext();
        context = processContext.getRequestParam();
        context.getLendRouteBoV3().setLendType(LendTypeCode.PRELOAN.name());
        context.getLendRouteBoV3().setRepayType(RepaymentEnum.PLAN_REPAY.name());
        doProcess(decisionRouteResp, processContext, context);
        // 轮询
        decisionRouteResp = new DecisionRouteResp();
        processContext = BizFlowTestUtil.getProcessContext();
        context = processContext.getRequestParam();
        context.getLendRouteBoV3().setLendRouteWay(LendRouteWayEnum.POLL);
        context.getLendRouteBoV3().setRepayType(RepaymentEnum.PLAN_REPAY.name());
        doProcess(decisionRouteResp, processContext, context);
    }

    protected void doProcess(DecisionRouteResp decisionRouteResp, ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {

        // 1. 路由驱动节点：
        ProcessResult process = doProcess(processContext, bizRouteV3Service);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

        // 2. 资金配置节点：获取资金配置中心数据
        when(configs.getFundsPartnerConfig()).thenReturn(BizFlowTestUtil.getByBank(null));
        process = doProcess(processContext, fundConfigV3Service);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS)
                && MapUtils.isNotEmpty(context.getFundInfoV3().getAssetIdWithBankAssetIdDict()));

        // 3. 资金头寸节点：筛选所有可用资方
//        when(configs.getTcWeNaAssetMap()).thenReturn(BizFlowTestUtil.getTcWeNaAssetMap());
        when(configFunctions.getWeNaScheduleFundsLimit()).thenReturn(BizFlowTestUtil.getTcWeNaAssetMap());
        when(tcInputMySqlService.getTcAssetTotalValue(anyBoolean())).thenReturn(BizFlowTestUtil.getCurAssetIdTcValue());
        process = doProcess(processContext, fundTcV3Service);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS)
                && CollectionUtils.isNotEmpty(context.getFundInfoV3().getProcessAfterTc()));

        // 4. 准入前置
        when(lendRouteInputKeyV3Service.getUseCouponType(any())).thenReturn(null);
        process = doProcess(processContext, preFundAdV3Service);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS) &&
                CollectionUtils.isNotEmpty((Collection) processContext.getFacts().get(FACTS_ADMISSION_LIST)));

        // 5. 准入
        process = doProcess(processContext, fundAdDecisionFlowService);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS) &&
                CollectionUtils.isNotEmpty(context.getFundInfoV3().getProcessAfterAdmission()));

        // 6. 准入后置
        process = doProcess(processContext, postFundAdV3Service);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS) &&
                CollectionUtils.isNotEmpty(context.getFundInfoV3().getAssetStages()));

        // 7. 客群
        when(configFunctions.isSwitchOnV2(any(), any())).thenReturn(true);
        process = doProcess(processContext, cusStrategyV3Service);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS) &&
                context.getCustomerStrategyV3Bo().getSourceLoanPlanResp() != null);

        // 8. 客群后置
        process = doProcess(processContext, postCusStV3Service);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS) &&
                CollectionUtils.isNotEmpty(context.getCustomerStrategyV3Bo().getSourceRepaymentMethodRespList()));

        // 9. 策略前置
        process = doProcess(processContext, preFundStV3Service);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS)
                && Objects.equals(context.getLendRouteBoV3().getStage(), context.getFundInfoV3().getStage())
                && context.getLendRouteBoV3().getRepayType().equals(context.getFundInfoV3().getRepayTyeCode()));

        // ai策略
        process = doProcess(processContext, fundAiAssetV3Service);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

        // 10. 策略
        decisionRouteResp.setRouteResult("HTBANK");
        when(decisionClientService.doRouteWithPathInfo(any())).thenReturn(decisionRouteResp);
        process = doProcess(processContext, fundRouterV3Service);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS)
                && LendRouteV3Constants.YI_DUN_DECISION_STATUS_ACCEPT.equals(processContext.getFacts().get(LendRouteV3Constants.YI_DUN_DECISION_RESULT)));

        // 11. 策略封装
        process = doProcess(processContext, fundStWrapperV3Service);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS)
                && StringUtils.isNotBlank(context.getFundInfoV3().getBank()));

        // 12. 策略后置
        process = doProcess(processContext, postFundStV3Service);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));

        // 13. 装配前置
        process = doProcess(processContext, preAssemblyV3Service);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
    }

}
