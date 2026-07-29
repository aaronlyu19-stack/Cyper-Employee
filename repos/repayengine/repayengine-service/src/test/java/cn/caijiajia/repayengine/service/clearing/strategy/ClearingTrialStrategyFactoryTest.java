package cn.caijiajia.repayengine.service.clearing.strategy;

import cn.caijiajia.repayengine.common.enums.SplitBizType;
import cn.caijiajia.repayengine.service.clearing.strategy.impl.AmcClearingTrialStrategy;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.HashMap;
import java.util.Map;

/**
 * 清分试算策略工厂单元测试
 *
 * @author wuqingwu
 * @date 2026-01-28
 */
@RunWith(MockitoJUnitRunner.class)
public class ClearingTrialStrategyFactoryTest {

    @InjectMocks
    private ClearingTrialStrategyFactory strategyFactory;

    @Mock
    private AmcClearingTrialStrategy amcClearingTrialStrategy;

    private Map<SplitBizType, AbstractClearingTrialStrategy> strategyMap;

    @Before
    public void setUp() {
        // 模拟策略Map
        strategyMap = new HashMap<>();
        strategyMap.put(SplitBizType.AMC, amcClearingTrialStrategy);

        // 使用反射设置私有字段
        try {
            java.lang.reflect.Field field = ClearingTrialStrategyFactory.class.getDeclaredField("strategyMap");
            field.setAccessible(true);
            field.set(strategyFactory, strategyMap);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set strategyMap", e);
        }

    }

    /**
     * 测试获取AMC策略
     */
    @Test
    public void testGetStrategy_AMC() {
        AbstractClearingTrialStrategy strategy = strategyFactory.getStrategy(SplitBizType.AMC);

        Assert.assertNotNull(strategy);
        Assert.assertEquals(amcClearingTrialStrategy, strategy);
        Assert.assertEquals(SplitBizType.AMC, strategy.getSplitBizType());
    }

    /**
     * 测试获取不存在的策略类型
     */
    @Test(expected = IllegalArgumentException.class)
    public void testGetStrategy_NotFound() {
        // DEFAULT策略不存在,应该抛出异常
        strategyFactory.getStrategy(SplitBizType.DEFAULT);
    }

    /**
     * 测试null参数
     */
    @Test(expected = IllegalArgumentException.class)
    public void testGetStrategy_Null() {
        strategyFactory.getStrategy(null);
    }
}
