package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.bo.LendRouteV3Bo;
import cn.caijiajia.lendengine.service.lend.light.LightLendFunctionService;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowTestUtil;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static cn.caijiajia.lendengine.common.constant.ErrorRspCode.STRATEGY_RESULT_EMPTY;
import static org.mockito.Mockito.when;

public class PreLightRouteBottomServiceTest {

    @InjectMocks
    private PreLightRouteBottomService preLightRouteBottomService;

    @Mock
    private LightLendFunctionService lightLendTcService;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        when(lightLendTcService.bankTcStatus()).thenReturn(Maps.newHashMap());
    }

    @Test
    public void testDoProcessAction() {
        System.out.println(preLightRouteBottomService.getBizNodeName());
        ProcessContext<LendRouteContextV3> processContext = BizFlowTestUtil.getProcessContext();
        LendRouteContextV3 contextV3 = processContext.getRequestParam();
        LendRouteV3Bo lendRouteBoV3 = contextV3.getLendRouteBoV3();
        contextV3.getLendRouteV3Resp().setRespCode(STRATEGY_RESULT_EMPTY.getCode());
        contextV3.getLendRouteV3Resp().setRespMsg(STRATEGY_RESULT_EMPTY.getMsg());
        assert doProcess(preLightRouteBottomService, processContext);
    }

    private boolean doProcess(PreLightRouteBottomService preLightRouteBottomService, ProcessContext<LendRouteContextV3> processContext) {
        try {
            preLightRouteBottomService.doProcessAction(processContext, processContext.getRequestParam());
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

}