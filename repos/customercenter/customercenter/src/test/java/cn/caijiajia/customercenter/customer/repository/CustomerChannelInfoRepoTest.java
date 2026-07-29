package cn.caijiajia.customercenter.customer.repository;

import base.BaseMockTest;
import cn.caijiajia.customercenter.customer.mapper.CustomerChannelInfoMapper;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Mockito.*;

/**
 * CustomerChannelInfoRepo单元测试类
 * 测试客户渠道信息Repository的方法
 *
 * @author 林选伟
 * @date 2025/11/19
 */
public class CustomerChannelInfoRepoTest extends BaseMockTest {

    @InjectMocks
    private CustomerChannelInfoRepo customerChannelInfoRepo;

    @Mock
    private CustomerChannelInfoMapper baseMapper;

    private final String testUid = "test_uid_456";

    @Before
    public void setUp() {
        // 初始化测试数据
    }

    // ==================== updateIncomeRange 测试 ====================

    /**
     * 测试更新客户渠道收入上下限（正常情况）
     */
    @Test
    public void testUpdateIncomeRange() {
        Integer incomeLowerLimit = 5000;
        Integer incomeUpperLimit = 10000;

        customerChannelInfoRepo.updateIncomeRange(testUid, incomeLowerLimit, incomeUpperLimit);

        verify(baseMapper, times(1)).updateIncomeRange(testUid, incomeLowerLimit, incomeUpperLimit);
    }

    /**
     * 测试更新客户渠道收入上下限（收入下限为null）
     */
    @Test
    public void testUpdateIncomeRangeWithNullLowerLimit() {
        Integer incomeUpperLimit = 10000;

        customerChannelInfoRepo.updateIncomeRange(testUid, null, incomeUpperLimit);

        verify(baseMapper, times(1)).updateIncomeRange(testUid, null, incomeUpperLimit);
    }

    /**
     * 测试更新客户渠道收入上下限（收入上限为null）
     */
    @Test
    public void testUpdateIncomeRangeWithNullUpperLimit() {
        Integer incomeLowerLimit = 5000;

        customerChannelInfoRepo.updateIncomeRange(testUid, incomeLowerLimit, null);

        verify(baseMapper, times(1)).updateIncomeRange(testUid, incomeLowerLimit, null);
    }

    /**
     * 测试更新客户渠道收入上下限（上下限都为null）
     */
    @Test
    public void testUpdateIncomeRangeWithBothNull() {
        customerChannelInfoRepo.updateIncomeRange(testUid, null, null);

        verify(baseMapper, times(1)).updateIncomeRange(testUid, null, null);
    }

    /**
     * 测试更新客户渠道收入上下限（收入下限为0）
     */
    @Test
    public void testUpdateIncomeRangeWithZeroLowerLimit() {
        Integer incomeLowerLimit = 0;
        Integer incomeUpperLimit = 5000;

        customerChannelInfoRepo.updateIncomeRange(testUid, incomeLowerLimit, incomeUpperLimit);

        verify(baseMapper, times(1)).updateIncomeRange(testUid, incomeLowerLimit, incomeUpperLimit);
    }

    /**
     * 测试更新客户渠道收入上下限（收入上限为0）
     */
    @Test
    public void testUpdateIncomeRangeWithZeroUpperLimit() {
        Integer incomeLowerLimit = 0;
        Integer incomeUpperLimit = 0;

        customerChannelInfoRepo.updateIncomeRange(testUid, incomeLowerLimit, incomeUpperLimit);

        verify(baseMapper, times(1)).updateIncomeRange(testUid, incomeLowerLimit, incomeUpperLimit);
    }

    /**
     * 测试更新客户渠道收入上下限（大额收入）
     */
    @Test
    public void testUpdateIncomeRangeWithLargeAmount() {
        Integer incomeLowerLimit = 100000;
        Integer incomeUpperLimit = 500000;

        customerChannelInfoRepo.updateIncomeRange(testUid, incomeLowerLimit, incomeUpperLimit);

        verify(baseMapper, times(1)).updateIncomeRange(testUid, incomeLowerLimit, incomeUpperLimit);
    }

    /**
     * 测试更新客户渠道收入上下限（下限等于上限）
     */
    @Test
    public void testUpdateIncomeRangeWithEqualLimits() {
        Integer incomeLimit = 10000;

        customerChannelInfoRepo.updateIncomeRange(testUid, incomeLimit, incomeLimit);

        verify(baseMapper, times(1)).updateIncomeRange(testUid, incomeLimit, incomeLimit);
    }

    /**
     * 测试更新客户渠道收入上下限（下限大于上限，业务逻辑应该在Service层校验）
     */
    @Test
    public void testUpdateIncomeRangeWithInvertedLimits() {
        Integer incomeLowerLimit = 20000;
        Integer incomeUpperLimit = 10000;

        customerChannelInfoRepo.updateIncomeRange(testUid, incomeLowerLimit, incomeUpperLimit);

        verify(baseMapper, times(1)).updateIncomeRange(testUid, incomeLowerLimit, incomeUpperLimit);
    }
}
