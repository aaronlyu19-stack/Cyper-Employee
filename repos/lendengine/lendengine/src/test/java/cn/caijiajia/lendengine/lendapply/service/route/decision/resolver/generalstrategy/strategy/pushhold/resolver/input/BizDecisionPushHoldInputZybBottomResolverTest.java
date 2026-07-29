package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.pushhold.resolver.input;

import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.pushhold.constants.BizDecisionPushHoldElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.pushhold.dto.BizDecisionPushHoldReq;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

class BizDecisionPushHoldInputZybBottomResolverTest {

    @InjectMocks
    private BizDecisionPushHoldInputZybBottomResolver resolver;

    @Mock
    private LcConfigs configs;

    @Mock
    private BizDecisionPushHoldReq req;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testResolve_Success() {
        // 准备数据
        Map<String, String> assetMap = new HashMap<>();
        assetMap.put("ZYB", "6000");
        when(configs.getTcWeNaAssetMapNew()).thenReturn(assetMap);

        // 执行测试
        String result = resolver.resolve(req);

        // 验证结果
        assertEquals("true", result);
    }

    @Test
    void testResolve_AssetMapNull() {
        // 准备数据
        when(configs.getTcWeNaAssetMapNew()).thenReturn(null);

        // 执行测试并验证空
        assertEquals("false", resolver.resolve(req));
    }

    @Test
    void testResolve_AssetMapEmpty() {
        // 准备数据
        when(configs.getTcWeNaAssetMapNew()).thenReturn(new HashMap<>());

        // 执行测试并验证异常
        assertEquals("false", resolver.resolve(req));
    }

    @Test
    void testResolve_BankNull() {
        // 准备数据
        Map<String, String> assetMap = new HashMap<>();
        assetMap.put("ZYB", "1000");
        when(configs.getTcWeNaAssetMapNew()).thenReturn(assetMap);

        // 执行测试并验证异常
        assertEquals("false", resolver.resolve(req));
    }

    @Test
    void testElementProvided() {
        BizDecisionPushHoldElementEnum element = resolver.elementProvided();
        assertEquals(BizDecisionPushHoldElementEnum.TC_ZYB_BOTTOM, element);
    }
}