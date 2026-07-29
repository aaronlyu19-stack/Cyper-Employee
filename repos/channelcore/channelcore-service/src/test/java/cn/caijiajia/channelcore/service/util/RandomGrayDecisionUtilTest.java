package cn.caijiajia.channelcore.service.util;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;

import org.powermock.modules.junit4.PowerMockRunner;

import java.util.concurrent.ThreadLocalRandom;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

/**
 * 灰度决策工具类-随机数灰度-测试
 *
 * @author liuchenglong
 * @date 2025-07-01 17:03
 */
@RunWith(PowerMockRunner.class)
public class RandomGrayDecisionUtilTest {
    private RandomGrayDecisionUtil randomGrayDecisionUtil;

    @Before
    public void setUp() {
        PowerMockito.mockStatic(ThreadLocalRandom.class);
        randomGrayDecisionUtil = new RandomGrayDecisionUtil();
    }

    /**
     * 测试用例: 灰度比例为 0.0
     * 预期结果: 始终不命中 (返回 false)
     */
    @Test
    public void testInGray_withZeroRatio_shouldNotHit() {
        ThreadLocalRandom threadLocalRandomMock = Mockito.mock(ThreadLocalRandom.class);
        when(ThreadLocalRandom.current()).thenReturn(threadLocalRandomMock);
        when(threadLocalRandomMock.nextDouble()).thenReturn(0.0);

        boolean result = randomGrayDecisionUtil.inGray(0.0);

        assertFalse(result);
    }

    /**
     * 测试用例: 灰度比例为 1.0
     * 预期结果: 始终命中 (返回 true)
     */
    @Test
    public void testInGray_withFullRatio_shouldAlwaysHit() {
        ThreadLocalRandom threadLocalRandomMock = Mockito.mock(ThreadLocalRandom.class);
        when(ThreadLocalRandom.current()).thenReturn(threadLocalRandomMock);
        // 小于 1.0 的任意值都应该命中
        when(threadLocalRandomMock.nextDouble()).thenReturn(0.5);

        boolean result = randomGrayDecisionUtil.inGray(1.0);

        assertTrue(result);
    }

    /**
     * 测试用例: 灰度比例为 0.5
     * 预期结果: 根据随机数决定是否命中
     */
    @Test
    public void testInGray_withHalfRatio_shouldHitBasedOnRandomValue() {
        ThreadLocalRandom threadLocalRandomMock = Mockito.mock(ThreadLocalRandom.class);
        when(ThreadLocalRandom.current()).thenReturn(threadLocalRandomMock);

        // 模拟命中情况 (随机数 < 1.0)
        when(threadLocalRandomMock.nextDouble()).thenReturn(0.4);
        assertTrue(randomGrayDecisionUtil.inGray(1.0));

        // 模拟未命中情况 (随机数 >= 0)
        when(threadLocalRandomMock.nextDouble()).thenReturn(0.6);
        assertFalse(randomGrayDecisionUtil.inGray(0));
    }

    /**
     * 测试用例: 灰度比例为负数
     * 预期结果: 不命中 (返回 false)
     */
    @Test
    public void testInGray_withNegativeRatio_shouldNotHit() {
        ThreadLocalRandom threadLocalRandomMock = Mockito.mock(ThreadLocalRandom.class);
        when(ThreadLocalRandom.current()).thenReturn(threadLocalRandomMock);
        // 实际不会影响结果
        when(threadLocalRandomMock.nextDouble()).thenReturn(0.0);

        boolean result = randomGrayDecisionUtil.inGray(-0.5);

        assertFalse(result);
    }

    /**
     * 测试用例: 灰度比例大于 1.0
     * 预期结果: 始终命中 (返回 true)
     */
    @Test
    public void testInGray_withRatioGreaterThanOne_shouldAlwaysHit() {
        ThreadLocalRandom threadLocalRandomMock = Mockito.mock(ThreadLocalRandom.class);
        when(ThreadLocalRandom.current()).thenReturn(threadLocalRandomMock);
        // 实际不会影响结果
        when(threadLocalRandomMock.nextDouble()).thenReturn(0.0);

        boolean result = randomGrayDecisionUtil.inGray(1.5);

        assertTrue(result);
    }
}
