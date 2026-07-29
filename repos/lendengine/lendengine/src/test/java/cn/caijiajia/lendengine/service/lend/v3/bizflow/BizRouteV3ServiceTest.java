package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.bo.LendV3AdGrayTransSwitch;
import cn.caijiajia.lendengine.common.config.LendEngineConfig;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.producer.KafkaLendCostProducer;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowTestUtil;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteV3FunctionService;
import cn.sunline.common.spring.SpringContextUtil;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.context.ApplicationContext;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

public class BizRouteV3ServiceTest {

    @Mock
    LendRouteV3FunctionService functionService;
    @Mock
    KafkaLendCostProducer kafkaLendCostProducer;
    @InjectMocks
    private BizRouteV3Service bizRouteV3Service;
    @Mock
    private ApplicationContext applicationContext;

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
        Mockito.when(configs.getLendEngineConfig()).thenReturn(lendEngineConfig);
    }

    @Test
    public void testDoProcess() {
        ProcessContext<LendRouteContextV3> processContext = BizFlowTestUtil.getProcessContext();
        LendRouteContextV3 requestParam = processContext.getRequestParam();
        ProcessResult process = bizRouteV3Service.doProcessAction(processContext, requestParam);
        assert (process.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
    }

}