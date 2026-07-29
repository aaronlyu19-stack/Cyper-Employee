package cn.caijiajia.lendengine.service.lend.v3.bizflow;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.constant.RepaymentEnum;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.producer.KafkaLendCostProducer;
import cn.caijiajia.lendengine.service.impl.lend.LendUtilsTest;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowTestUtil;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteV3FunctionService;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.AssetIdFilterFunctions;
import cn.sunline.common.spring.SpringContextUtil;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.context.ApplicationContext;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class PreFundStPollV3ServiceTest {

    @Mock
    protected Configs configs;
    @InjectMocks
    private PreFundStPollV3Service preFundStPollV3Service;
    @Mock
    private LendBizCacheProxyService lendBizCacheProxyService;
    @Mock
    private AssetIdFilterFunctions assetIdFilterFunctions;
    @InjectMocks
    private PostFundAdV3Service postFundAdV3Service;
    @Mock
    private LendRouteV3FunctionService functionService;
    @Mock
    private PostCusStV3Service postCusStV3Service;
    @Mock
    private ApplicationContext applicationContext;

    @Mock
    private KafkaLendCostProducer kafkaLendCostProducer;

    @Before
    public void init() throws NoSuchFieldException, IllegalAccessException {
        MockitoAnnotations.initMocks(this);
        when(assetIdFilterFunctions.filterByStageAndAnnualFeeRate(any(), any(), any(), any(), any(), any()))
                .thenReturn(false);
        Field field = null;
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
    public void testDoProcessAction() {
        System.out.println(preFundStPollV3Service.getBizNodeName());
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
        LendUtilsTest test = new LendUtilsTest();
        test.isLightAssetMock(false);
        // 初始化还款方式及分期
        postFundAdV3Service.doProcessAction(processContext, context);
        // 1. 不支持还款方式
        ProcessResult processResult = null;
        processResult = preFundStPollV3Service.doProcessAction(processContext, context);
        assert (processResult.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
        // 2. 支持还款方式
        context.getLendRouteBoV3().setRepayType(RepaymentEnum.PLAN_REPAY.name());
        context.getFundInfoV3().setRepayTyeCode(RepaymentEnum.PLAN_REPAY.name());
        context.getFundInfoV3().setStage(context.getLendRouteBoV3().getStage());

        processResult = preFundStPollV3Service.doProcessAction(processContext, context);
        assert (processResult.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
    }
}