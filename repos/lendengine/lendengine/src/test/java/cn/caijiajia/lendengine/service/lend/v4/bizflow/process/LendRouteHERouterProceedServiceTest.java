package cn.caijiajia.lendengine.service.lend.v4.bizflow.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.lendengine.common.bo.HERouterOutput;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.producer.KafkaLendCostProducer;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowTestUtil;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Constants;
import cn.sunline.common.spring.SpringContextUtil;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.context.ApplicationContext;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

public class LendRouteHERouterProceedServiceTest {
    @InjectMocks
    private LendRouteHERouterProceedService lendRouteHERouterProceedService;
    @Mock
    private ApplicationContext applicationContext;

    @Mock
    private KafkaLendCostProducer kafkaLendCostProducer;

    @Mock
    private Configs configs;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        Field field = null;
        try {
            field = SpringContextUtil.class.getDeclaredField("applicationContext");
            field.setAccessible(true);
            field.set(null, applicationContext);
        } catch (Exception e) {
            e.printStackTrace();
        }
        Mockito.when(applicationContext.getBean(KafkaLendCostProducer.class)).thenReturn(kafkaLendCostProducer);
    }

    private void routerOutput(ProcessContext<LendRouteContextV3> processContext, HERouterOutput output, LendRouteContextV3 context) throws Exception {
        Method method = LendRouteHERouterProceedService.class.getDeclaredMethod("invokeRouterOutput", ProcessContext.class, HERouterOutput.class, LendRouteContextV3.class);
        method.setAccessible(true);
        method.invoke(lendRouteHERouterProceedService,processContext, output, context);
    }

    @Test
    public void testDoProcessAction() {
        System.out.println(lendRouteHERouterProceedService.getBizNodeName());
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
        processContext.getFacts().put("outputAssetId", "FOCUS_LOAN");
        lendRouteHERouterProceedService.doProcessAction(processContext, context);
        processContext.getFacts().remove("outputAssetId");
        lendRouteHERouterProceedService.doProcessAction(processContext, context);
    }

    @Test
    public void testInvokeRouterOutput() throws Exception {
        ProcessContext<LendRouteContextV3> processContext = BizFlowTestUtil.getProcessContext();
        LendRouteContextV3 context = processContext.getRequestParam();

        // 准备参数
        String fundCode = "HTBANK";
        String expectedOutput = "HTBANK"; // 替换为期望的结果
        HERouterOutput output = new HERouterOutput();
        output.setOutputAssetId(fundCode);
        when(configs.getRouteDefaultAssetId()).thenReturn("ZYB-ZYB");
        // 调用被测试方法
        routerOutput(processContext, output, context);

        // 验证结果
        assertEquals(expectedOutput, processContext.getFacts().get(LendRouteV3Constants.YI_DUN_ROUTE_RESULT));
    }

    @Test
    public void testInvokeRouterOutputDefault() throws Exception {
        ProcessContext<LendRouteContextV3> processContext = BizFlowTestUtil.getProcessContext();
        LendRouteContextV3 context = processContext.getRequestParam();

        // 准备参数
        String fundCode = "";
        String expectedOutput = "ZYB"; // 替换为期望的结果
        HERouterOutput output = new HERouterOutput();
        output.setOutputAssetId(fundCode);
        when(configs.getRouteDefaultAssetId()).thenReturn("ZYB-ZYB");
        // 调用被测试方法
        routerOutput(processContext, output, context);

        // 验证结果
        assertEquals(expectedOutput, processContext.getFacts().get(LendRouteV3Constants.YI_DUN_ROUTE_RESULT));
    }

}