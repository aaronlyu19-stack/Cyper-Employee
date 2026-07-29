package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.constant.RepaymentEnum;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.service.middleware.validator.LendPropertyValidator;
import cn.caijiajia.lendengine.lendapply.service.route.decision.BizDecisionCommonLendRoutePerformer;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowTestUtil;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.AssetIdFilterFunctions;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.SmartValidator;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class PreFundStV3ServiceTest {

    @Mock
    protected Configs configs;
    @InjectMocks
    private PreFundStV3Service preFundStV3Service;
    @Mock
    private LendBizCacheProxyService lendBizCacheProxyService;
    @Mock
    private AssetIdFilterFunctions assetIdFilterFunctions;
    @InjectMocks
    private LendPropertyValidator validator;
    @Mock
    private SmartValidator smartValidator;
    @Mock
    private BizDecisionCommonLendRoutePerformer commonLendRoutePerformer;
    @Mock
    private FlowTraceProxyUtil flowTraceProxyUtil;

    @Before
    public void init() throws NoSuchFieldException, IllegalAccessException {
        MockitoAnnotations.initMocks(this);
        Field validatorField = preFundStV3Service.getClass().getDeclaredField("validator");
        validatorField.setAccessible(true);
        validatorField.set(preFundStV3Service, this.validator);
        when(assetIdFilterFunctions.filterByStageAndAnnualFeeRate(any(), any(), any(), any(), any(), any()))
                .thenReturn(false);
        when(commonLendRoutePerformer.fetchReqFactsDownGrade(any(), any(), any())).thenReturn(Maps.newHashMap());
        when(flowTraceProxyUtil.getBean(PreFundStV3Service.class)).thenReturn(preFundStV3Service);
    }

    @Test
    public void testDoProcessAction() {
        System.out.println(preFundStV3Service.getBizNodeName());
        ProcessContext<LendRouteContextV3> processContext = BizFlowTestUtil.getProcessContext();
        LendRouteContextV3 context = processContext.getRequestParam();
        context.getFundInfoV3().setProcessAfterAdmission(Arrays.asList("HTBANK-HTBANK", "FOCUS_LOAN-FOCUS_LOAN", "JDJR-JDJR_ZSPH"));
        // 初始化资金配置
        Map<String, LendRule> lendRuleMap = new HashMap<>();
        LendRule rule = BizFlowTestUtil.getRule();
        lendRuleMap.put("HTBANK-HTBANK", rule);
        lendRuleMap.put("FOCUS_LOAN-FOCUS_LOAN", rule);
        lendRuleMap.put("JDJR-JDJR_ZSPH", rule);

        when(lendBizCacheProxyService.safetyLendRuleFromFundConfig(any(),
                any())).thenReturn(lendRuleMap);
        // 1. 预借款
        context.getLendRouteBoV3().setPreLendGray(true);
        ProcessResult processResult = preFundStV3Service.doProcessAction(processContext, context);
        assert (processResult.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        // 2. 非预借款
        // 不降级
        context.getLendRouteBoV3().setPreLendGray(false);
        context.getLendRouteBoV3().setRepayType(RepaymentEnum.PLAN_REPAY.name());
        context.setCustomerStrategyV3Bo(BizFlowTestUtil.getCusStrategy());
        processResult = preFundStV3Service.doProcessAction(processContext, context);
        assert (processResult.getProcessExecStatus().equals(BizFlowStatus.SUCCESS)
                && context.getLendRouteBoV3().getStage() == context.getFundInfoV3().getStage()
                && context.getLendRouteBoV3().getRepayType().equals(context.getFundInfoV3().getRepayTyeCode()));
        // 分期降级
        //  - 用户选择分期不在可选范围
        context.getLendRouteBoV3().setStage(24);
        processResult = preFundStV3Service.doProcessAction(processContext, context);
        Integer stage = context.getFundInfoV3().getStage();
        System.out.println(stage);
        assert (processResult.getProcessExecStatus().equals(BizFlowStatus.SUCCESS)
                && stage != context.getLendRouteBoV3().getStage()
                && context.getLendRouteBoV3().getRepayType().equals(context.getFundInfoV3().getRepayTyeCode()));
        //  - 资方不支持分期
        rule.setPeriodAmountMapping(rule.getPeriodAmountMapping().stream()
                .filter(x -> context.getFundInfoV3().getStage() != x.getPeriod()).collect(Collectors.toList()));
        when(lendBizCacheProxyService.safetyLendRuleFromFundConfig(any(),
                any())).thenReturn(lendRuleMap);
        processResult = preFundStV3Service.doProcessAction(processContext, context);
        stage = context.getFundInfoV3().getStage();
        System.out.println(stage);
        assert (processResult.getProcessExecStatus().equals(BizFlowStatus.SUCCESS)
                && context.getLendRouteBoV3().getStage() != stage
                && context.getLendRouteBoV3().getRepayType().equals(context.getFundInfoV3().getRepayTyeCode()));
        //  - 客群方案不支持分期
        context.getLendRouteBoV3().setStage(12);
        rule.setPeriodAmountMapping(BizFlowTestUtil.getRule().getPeriodAmountMapping());
        when(lendBizCacheProxyService.safetyLendRuleFromFundConfig(any(),
                any())).thenReturn(lendRuleMap);
        context.getCustomerStrategyV3Bo().getSourceRepaymentMethodRespList()
                .forEach(x -> x.setRecommendedPeriodList(x.getRecommendedPeriodList().stream().filter(p -> p.getPeriodCode() != context.getLendRouteBoV3().getStage()).collect(Collectors.toList())));
        processResult = preFundStV3Service.doProcessAction(processContext, context);
        stage = context.getFundInfoV3().getStage();
        System.out.println(stage);
        assert (processResult.getProcessExecStatus().equals(BizFlowStatus.SUCCESS)
                && context.getLendRouteBoV3().getStage() != stage
                && context.getLendRouteBoV3().getRepayType().equals(context.getFundInfoV3().getRepayTyeCode()));
        // 还款方式降级
        context.getLendRouteBoV3().setStage(12);
        context.setCustomerStrategyV3Bo(BizFlowTestUtil.getCusStrategy());
        context.getLendRouteBoV3().setRepayType(RepaymentEnum.ANY_REPAY.name());
        processResult = preFundStV3Service.doProcessAction(processContext, context);
        stage = context.getFundInfoV3().getStage();
        System.out.println(stage);
        assert (processResult.getProcessExecStatus().equals(BizFlowStatus.SUCCESS)
                && context.getLendRouteBoV3().getStage() == stage
                && !context.getLendRouteBoV3().getRepayType().equals(context.getFundInfoV3().getRepayTyeCode()));

    }
}