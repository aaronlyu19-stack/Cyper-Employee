package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.producer.KafkaLendCostProducer;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowTestUtil;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteV3FunctionService;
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

public class AssemblyV3ServiceTest {

    @Mock
    KafkaLendCostProducer kafkaLendCostProducer;
    @InjectMocks
    private AssemblyV3Service assemblyV3Service;
    @Mock
    private ConfigFunctions configFunctions;
    @Mock
    private LendBizCacheProxyService lendBizCacheProxyService;
    @InjectMocks
    private PostFundAdV3Service postFundAdV3Service;
    @InjectMocks
    private PostCusStV3Service postCusStV3Service;
    @Mock
    private LendRouteV3FunctionService functionService;
    @Mock
    private Configs configs;
    @Mock
    private FundConfigService fundConfigService;
    @Mock
    private ApplicationContext applicationContext;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        when(configFunctions.isSwitchOnV2(any(), any())).thenReturn(false);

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
        System.out.println(assemblyV3Service.getBizNodeName());
        ProcessContext<LendRouteContextV3> processContext = BizFlowTestUtil.getProcessContext();
        LendRouteContextV3 context = processContext.getRequestParam();
        context.setCustomerStrategyV3Bo(BizFlowTestUtil.getCusStrategy());
        context.getFundInfoV3().setProcessAfterAdmission(Arrays.asList("HTBANK-HTBANK", "FOCUS_LOAN-FOCUS_LOAN", "JDJR-JDJR_ZSPH"));
        // 初始化资金配置
        Map<String, LendRule> lendRuleMap = new HashMap<>();
        LendRule rule = BizFlowTestUtil.getRule();
        lendRuleMap.put("HTBANK-HTBANK", rule);
        lendRuleMap.put("FOCUS_LOAN-FOCUS_LOAN", rule);
        lendRuleMap.put("JDJR-JDJR_ZSPH", rule);
        when(lendBizCacheProxyService.safetyLendRuleFromFundConfig(any(),
                any())).thenReturn(lendRuleMap);
        // 初始化还款方式及分期
        postFundAdV3Service.doProcessAction(processContext, context);
        postCusStV3Service.doProcessAction(processContext, context);
        ProcessResult processResult = assemblyV3Service.doProcessAction(processContext, context);
        assert (processResult.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
    }
}