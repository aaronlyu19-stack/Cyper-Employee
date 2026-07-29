package cn.caijiajia.channelcore.components.service.lend;

import cn.caijiajia.channelcore.repository.entity.LendOrder;
import cn.caijiajia.channelcore.repository.settlerule.LendOrderRepo;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * <pre>
 * LendDbService 单元测试
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/12/11
 */
@RunWith(MockitoJUnitRunner.class)
public class LendDbServiceTest {

    @InjectMocks
    private LendDbService lendDbService;

    @Mock
    private LendOrderRepo lendOrderRepo;

    @Before
    public void setUp() {
        // MockitoJUnitRunner 会自动初始化 Mock 和 InjectMocks
    }

    /**
     * TC01: 正常情况 - 查询到订单
     */
    @Test
    public void testFindOneByChannelAndOrderNo_Success() {
        // 准备测试数据
        String channel = "HB";
        String orderNo = "ORDER123456";

        LendOrder expectedOrder = new LendOrder();
        expectedOrder.setChannel(channel);
        expectedOrder.setOrderNo(orderNo);
        expectedOrder.setChannelOrderNo("CHANNEL_ORDER_001");
        expectedOrder.setUid("user-001");
        expectedOrder.setSerial("SERIAL_001");

        // Mock 行为
        when(lendOrderRepo.findOneByChannelAndOrderNo(channel, orderNo))
                .thenReturn(expectedOrder);

        // 执行测试
        LendOrder result = lendDbService.findOneByChannelAndOrderNo(channel, orderNo);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(channel, result.getChannel());
        Assert.assertEquals(orderNo, result.getOrderNo());
        Assert.assertEquals("CHANNEL_ORDER_001", result.getChannelOrderNo());
        Assert.assertEquals("user-001", result.getUid());
        Assert.assertEquals("SERIAL_001", result.getSerial());

        // 验证方法调用
        verify(lendOrderRepo, times(1)).findOneByChannelAndOrderNo(channel, orderNo);
    }

    /**
     * TC02: 订单不存在 - 返回 null
     */
    @Test
    public void testFindOneByChannelAndOrderNo_OrderNotFound() {
        // 准备测试数据
        String channel = "HB";
        String orderNo = "NON_EXIST_ORDER";

        // Mock 行为 - 返回 null 表示订单不存在
        when(lendOrderRepo.findOneByChannelAndOrderNo(channel, orderNo))
                .thenReturn(null);

        // 执行测试
        LendOrder result = lendDbService.findOneByChannelAndOrderNo(channel, orderNo);

        // 验证结果
        Assert.assertNull(result);

        // 验证方法调用
        verify(lendOrderRepo, times(1)).findOneByChannelAndOrderNo(channel, orderNo);
    }

    /**
     * TC03: channel 为 null
     */
    @Test
    public void testFindOneByChannelAndOrderNo_ChannelNull() {
        // 准备测试数据
        String channel = null;
        String orderNo = "ORDER123456";

        // Mock 行为
        when(lendOrderRepo.findOneByChannelAndOrderNo(channel, orderNo))
                .thenReturn(null);

        // 执行测试
        LendOrder result = lendDbService.findOneByChannelAndOrderNo(channel, orderNo);

        // 验证结果
        Assert.assertNull(result);

        // 验证方法调用
        verify(lendOrderRepo, times(1)).findOneByChannelAndOrderNo(channel, orderNo);
    }

    /**
     * TC04: orderNo 为 null
     */
    @Test
    public void testFindOneByChannelAndOrderNo_OrderNoNull() {
        // 准备测试数据
        String channel = "HB";
        String orderNo = null;

        // Mock 行为
        when(lendOrderRepo.findOneByChannelAndOrderNo(channel, orderNo))
                .thenReturn(null);

        // 执行测试
        LendOrder result = lendDbService.findOneByChannelAndOrderNo(channel, orderNo);

        // 验证结果
        Assert.assertNull(result);

        // 验证方法调用
        verify(lendOrderRepo, times(1)).findOneByChannelAndOrderNo(channel, orderNo);
    }

    /**
     * TC05: 参数都为 null
     */
    @Test
    public void testFindOneByChannelAndOrderNo_AllParamsNull() {
        // 准备测试数据
        String channel = null;
        String orderNo = null;

        // Mock 行为
        when(lendOrderRepo.findOneByChannelAndOrderNo(channel, orderNo))
                .thenReturn(null);

        // 执行测试
        LendOrder result = lendDbService.findOneByChannelAndOrderNo(channel, orderNo);

        // 验证结果
        Assert.assertNull(result);

        // 验证方法调用
        verify(lendOrderRepo, times(1)).findOneByChannelAndOrderNo(channel, orderNo);
    }

    /**
     * TC06: channel 为空字符串
     */
    @Test
    public void testFindOneByChannelAndOrderNo_ChannelEmpty() {
        // 准备测试数据
        String channel = "";
        String orderNo = "ORDER123456";

        // Mock 行为
        when(lendOrderRepo.findOneByChannelAndOrderNo(channel, orderNo))
                .thenReturn(null);

        // 执行测试
        LendOrder result = lendDbService.findOneByChannelAndOrderNo(channel, orderNo);

        // 验证结果
        Assert.assertNull(result);

        // 验证方法调用
        verify(lendOrderRepo, times(1)).findOneByChannelAndOrderNo(channel, orderNo);
    }

    /**
     * TC07: orderNo 为空字符串
     */
    @Test
    public void testFindOneByChannelAndOrderNo_OrderNoEmpty() {
        // 准备测试数据
        String channel = "HB";
        String orderNo = "";

        // Mock 行为
        when(lendOrderRepo.findOneByChannelAndOrderNo(channel, orderNo))
                .thenReturn(null);

        // 执行测试
        LendOrder result = lendDbService.findOneByChannelAndOrderNo(channel, orderNo);

        // 验证结果
        Assert.assertNull(result);

        // 验证方法调用
        verify(lendOrderRepo, times(1)).findOneByChannelAndOrderNo(channel, orderNo);
    }

    /**
     * TC08: 不同渠道查询相同订单号
     */
    @Test
    public void testFindOneByChannelAndOrderNo_DifferentChannels() {
        // 准备测试数据
        String channel1 = "HB";
        String channel2 = "ZA";
        String orderNo = "ORDER123456";

        LendOrder order1 = new LendOrder();
        order1.setChannel(channel1);
        order1.setOrderNo(orderNo);
        order1.setChannelOrderNo("HB_ORDER_001");

        LendOrder order2 = new LendOrder();
        order2.setChannel(channel2);
        order2.setOrderNo(orderNo);
        order2.setChannelOrderNo("ZA_ORDER_001");

        // Mock 行为 - 不同渠道返回不同结果
        when(lendOrderRepo.findOneByChannelAndOrderNo(channel1, orderNo))
                .thenReturn(order1);
        when(lendOrderRepo.findOneByChannelAndOrderNo(channel2, orderNo))
                .thenReturn(order2);

        // 执行测试 - 渠道1
        LendOrder result1 = lendDbService.findOneByChannelAndOrderNo(channel1, orderNo);
        Assert.assertNotNull(result1);
        Assert.assertEquals(channel1, result1.getChannel());
        Assert.assertEquals("HB_ORDER_001", result1.getChannelOrderNo());

        // 执行测试 - 渠道2
        LendOrder result2 = lendDbService.findOneByChannelAndOrderNo(channel2, orderNo);
        Assert.assertNotNull(result2);
        Assert.assertEquals(channel2, result2.getChannel());
        Assert.assertEquals("ZA_ORDER_001", result2.getChannelOrderNo());

        // 验证方法调用次数
        verify(lendOrderRepo, times(1)).findOneByChannelAndOrderNo(channel1, orderNo);
        verify(lendOrderRepo, times(1)).findOneByChannelAndOrderNo(channel2, orderNo);
    }

    /**
     * TC09: 查询返回的订单对象包含所有关键字段
     */
    @Test
    public void testFindOneByChannelAndOrderNo_CompleteOrderData() {
        // 准备测试数据
        String channel = "HB";
        String orderNo = "ORDER123456";

        LendOrder expectedOrder = new LendOrder();
        expectedOrder.setId(1L);
        expectedOrder.setChannel(channel);
        expectedOrder.setOrderNo(orderNo);
        expectedOrder.setChannelOrderNo("CHANNEL_ORDER_001");
        expectedOrder.setUid("user-001");
        expectedOrder.setSerial("SERIAL_001");
        expectedOrder.setLoanStatus("SUCCESS");

        // Mock 行为
        when(lendOrderRepo.findOneByChannelAndOrderNo(channel, orderNo))
                .thenReturn(expectedOrder);

        // 执行测试
        LendOrder result = lendDbService.findOneByChannelAndOrderNo(channel, orderNo);

        // 验证结果 - 检查所有字段
        Assert.assertNotNull(result);
        Assert.assertEquals(Long.valueOf(1L), result.getId());
        Assert.assertEquals(channel, result.getChannel());
        Assert.assertEquals(orderNo, result.getOrderNo());
        Assert.assertEquals("CHANNEL_ORDER_001", result.getChannelOrderNo());
        Assert.assertEquals("user-001", result.getUid());
        Assert.assertEquals("SERIAL_001", result.getSerial());
        Assert.assertEquals("SUCCESS", result.getLoanStatus());

        // 验证方法调用
        verify(lendOrderRepo, times(1)).findOneByChannelAndOrderNo(channel, orderNo);
    }

    /**
     * TC10: Repository 层抛出异常
     */
    @Test
    public void testFindOneByChannelAndOrderNo_RepositoryException() {
        // 准备测试数据
        String channel = "HB";
        String orderNo = "ORDER123456";

        // Mock 行为 - 模拟 Repository 层抛出异常
        when(lendOrderRepo.findOneByChannelAndOrderNo(channel, orderNo))
                .thenThrow(new RuntimeException("Database connection error"));

        // 执行测试并验证异常
        try {
            lendDbService.findOneByChannelAndOrderNo(channel, orderNo);
            Assert.fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            Assert.assertEquals("Database connection error", e.getMessage());
        }

        // 验证方法调用
        verify(lendOrderRepo, times(1)).findOneByChannelAndOrderNo(channel, orderNo);
    }

    // ==================== findOneByChannelAndChannelOrderNo 测试 ====================

    /**
     * TC11: 根据渠道和渠道订单号查询 - 正常情况
     */
    @Test
    public void testFindOneByChannelAndChannelOrderNo_Success() {
        // 准备测试数据
        String channel = "YQG";
        String channelOrderNo = "CHANNEL_ORDER_YQG_001";

        LendOrder expectedOrder = new LendOrder();
        expectedOrder.setId(1L);
        expectedOrder.setChannel(channel);
        expectedOrder.setChannelOrderNo(channelOrderNo);
        expectedOrder.setOrderNo("ORDER123456");
        expectedOrder.setUid("user-001");
        expectedOrder.setSerial("SERIAL_001");

        // Mock 行为
        when(lendOrderRepo.findOneByChannelAndChannelOrderNo(channel, channelOrderNo))
                .thenReturn(expectedOrder);

        // 执行测试
        LendOrder result = lendDbService.findOneByChannelAndChannelOrderNo(channel, channelOrderNo);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(channel, result.getChannel());
        Assert.assertEquals(channelOrderNo, result.getChannelOrderNo());
        Assert.assertEquals("ORDER123456", result.getOrderNo());
        Assert.assertEquals("user-001", result.getUid());
        Assert.assertEquals("SERIAL_001", result.getSerial());

        // 验证方法调用
        verify(lendOrderRepo, times(1)).findOneByChannelAndChannelOrderNo(channel, channelOrderNo);
    }

    /**
     * TC12: 根据渠道和渠道订单号查询 - 订单不存在
     */
    @Test
    public void testFindOneByChannelAndChannelOrderNo_NotFound() {
        // 准备测试数据
        String channel = "YQG";
        String channelOrderNo = "NON_EXIST_CHANNEL_ORDER";

        // Mock 行为 - 返回 null 表示订单不存在
        when(lendOrderRepo.findOneByChannelAndChannelOrderNo(channel, channelOrderNo))
                .thenReturn(null);

        // 执行测试
        LendOrder result = lendDbService.findOneByChannelAndChannelOrderNo(channel, channelOrderNo);

        // 验证结果
        Assert.assertNull(result);

        // 验证方法调用
        verify(lendOrderRepo, times(1)).findOneByChannelAndChannelOrderNo(channel, channelOrderNo);
    }

    /**
     * TC13: 根据渠道和渠道订单号查询 - channel 为 null
     */
    @Test
    public void testFindOneByChannelAndChannelOrderNo_ChannelNull() {
        // 准备测试数据
        String channel = null;
        String channelOrderNo = "CHANNEL_ORDER_001";

        // Mock 行为
        when(lendOrderRepo.findOneByChannelAndChannelOrderNo(channel, channelOrderNo))
                .thenReturn(null);

        // 执行测试
        LendOrder result = lendDbService.findOneByChannelAndChannelOrderNo(channel, channelOrderNo);

        // 验证结果
        Assert.assertNull(result);

        // 验证方法调用
        verify(lendOrderRepo, times(1)).findOneByChannelAndChannelOrderNo(channel, channelOrderNo);
    }

    /**
     * TC14: 根据渠道和渠道订单号查询 - channelOrderNo 为 null
     */
    @Test
    public void testFindOneByChannelAndChannelOrderNo_ChannelOrderNoNull() {
        // 准备测试数据
        String channel = "YQG";
        String channelOrderNo = null;

        // Mock 行为
        when(lendOrderRepo.findOneByChannelAndChannelOrderNo(channel, channelOrderNo))
                .thenReturn(null);

        // 执行测试
        LendOrder result = lendDbService.findOneByChannelAndChannelOrderNo(channel, channelOrderNo);

        // 验证结果
        Assert.assertNull(result);

        // 验证方法调用
        verify(lendOrderRepo, times(1)).findOneByChannelAndChannelOrderNo(channel, channelOrderNo);
    }

    /**
     * TC15: 根据渠道和渠道订单号查询 - 参数都为 null
     */
    @Test
    public void testFindOneByChannelAndChannelOrderNo_AllParamsNull() {
        // 准备测试数据
        String channel = null;
        String channelOrderNo = null;

        // Mock 行为
        when(lendOrderRepo.findOneByChannelAndChannelOrderNo(channel, channelOrderNo))
                .thenReturn(null);

        // 执行测试
        LendOrder result = lendDbService.findOneByChannelAndChannelOrderNo(channel, channelOrderNo);

        // 验证结果
        Assert.assertNull(result);

        // 验证方法调用
        verify(lendOrderRepo, times(1)).findOneByChannelAndChannelOrderNo(channel, channelOrderNo);
    }

    /**
     * TC16: 根据渠道和渠道订单号查询 - channel 为空字符串
     */
    @Test
    public void testFindOneByChannelAndChannelOrderNo_ChannelEmpty() {
        // 准备测试数据
        String channel = "";
        String channelOrderNo = "CHANNEL_ORDER_001";

        // Mock 行为
        when(lendOrderRepo.findOneByChannelAndChannelOrderNo(channel, channelOrderNo))
                .thenReturn(null);

        // 执行测试
        LendOrder result = lendDbService.findOneByChannelAndChannelOrderNo(channel, channelOrderNo);

        // 验证结果
        Assert.assertNull(result);

        // 验证方法调用
        verify(lendOrderRepo, times(1)).findOneByChannelAndChannelOrderNo(channel, channelOrderNo);
    }

    /**
     * TC17: 根据渠道和渠道订单号查询 - channelOrderNo 为空字符串
     */
    @Test
    public void testFindOneByChannelAndChannelOrderNo_ChannelOrderNoEmpty() {
        // 准备测试数据
        String channel = "YQG";
        String channelOrderNo = "";

        // Mock 行为
        when(lendOrderRepo.findOneByChannelAndChannelOrderNo(channel, channelOrderNo))
                .thenReturn(null);

        // 执行测试
        LendOrder result = lendDbService.findOneByChannelAndChannelOrderNo(channel, channelOrderNo);

        // 验证结果
        Assert.assertNull(result);

        // 验证方法调用
        verify(lendOrderRepo, times(1)).findOneByChannelAndChannelOrderNo(channel, channelOrderNo);
    }

    /**
     * TC18: 根据渠道和渠道订单号查询 - 不同渠道查询相同渠道订单号
     */
    @Test
    public void testFindOneByChannelAndChannelOrderNo_DifferentChannels() {
        // 准备测试数据
        String channel1 = "YQG";
        String channel2 = "ZHX";
        String channelOrderNo = "CHANNEL_ORDER_001";

        LendOrder order1 = new LendOrder();
        order1.setChannel(channel1);
        order1.setChannelOrderNo(channelOrderNo);
        order1.setOrderNo("YQG_ORDER_001");

        LendOrder order2 = new LendOrder();
        order2.setChannel(channel2);
        order2.setChannelOrderNo(channelOrderNo);
        order2.setOrderNo("ZHX_ORDER_001");

        // Mock 行为 - 不同渠道返回不同结果
        when(lendOrderRepo.findOneByChannelAndChannelOrderNo(channel1, channelOrderNo))
                .thenReturn(order1);
        when(lendOrderRepo.findOneByChannelAndChannelOrderNo(channel2, channelOrderNo))
                .thenReturn(order2);

        // 执行测试 - 渠道1
        LendOrder result1 = lendDbService.findOneByChannelAndChannelOrderNo(channel1, channelOrderNo);
        Assert.assertNotNull(result1);
        Assert.assertEquals(channel1, result1.getChannel());
        Assert.assertEquals("YQG_ORDER_001", result1.getOrderNo());

        // 执行测试 - 渠道2
        LendOrder result2 = lendDbService.findOneByChannelAndChannelOrderNo(channel2, channelOrderNo);
        Assert.assertNotNull(result2);
        Assert.assertEquals(channel2, result2.getChannel());
        Assert.assertEquals("ZHX_ORDER_001", result2.getOrderNo());

        // 验证方法调用次数
        verify(lendOrderRepo, times(1)).findOneByChannelAndChannelOrderNo(channel1, channelOrderNo);
        verify(lendOrderRepo, times(1)).findOneByChannelAndChannelOrderNo(channel2, channelOrderNo);
    }

    /**
     * TC19: 根据渠道和渠道订单号查询 - 返回完整订单数据
     */
    @Test
    public void testFindOneByChannelAndChannelOrderNo_CompleteData() {
        // 准备测试数据
        String channel = "YQG";
        String channelOrderNo = "CHANNEL_ORDER_YQG_001";

        LendOrder expectedOrder = new LendOrder();
        expectedOrder.setId(100L);
        expectedOrder.setChannel(channel);
        expectedOrder.setChannelOrderNo(channelOrderNo);
        expectedOrder.setOrderNo("ORDER987654");
        expectedOrder.setUid("user-999");
        expectedOrder.setSerial("SERIAL_999");
        expectedOrder.setLoanStatus("LEND_SUCCESS");
        expectedOrder.setAmount(50000L);
        expectedOrder.setStage(12);

        // Mock 行为
        when(lendOrderRepo.findOneByChannelAndChannelOrderNo(channel, channelOrderNo))
                .thenReturn(expectedOrder);

        // 执行测试
        LendOrder result = lendDbService.findOneByChannelAndChannelOrderNo(channel, channelOrderNo);

        // 验证结果 - 检查所有字段
        Assert.assertNotNull(result);
        Assert.assertEquals(Long.valueOf(100L), result.getId());
        Assert.assertEquals(channel, result.getChannel());
        Assert.assertEquals(channelOrderNo, result.getChannelOrderNo());
        Assert.assertEquals("ORDER987654", result.getOrderNo());
        Assert.assertEquals("user-999", result.getUid());
        Assert.assertEquals("SERIAL_999", result.getSerial());
        Assert.assertEquals("LEND_SUCCESS", result.getLoanStatus());
        Assert.assertEquals(Long.valueOf(50000L), result.getAmount());
        Assert.assertEquals(Integer.valueOf(12), result.getStage());

        // 验证方法调用
        verify(lendOrderRepo, times(1)).findOneByChannelAndChannelOrderNo(channel, channelOrderNo);
    }

    /**
     * TC20: 根据渠道和渠道订单号查询 - Repository 层抛出异常
     */
    @Test
    public void testFindOneByChannelAndChannelOrderNo_RepositoryException() {
        // 准备测试数据
        String channel = "YQG";
        String channelOrderNo = "CHANNEL_ORDER_001";

        // Mock 行为 - 模拟 Repository 层抛出异常
        when(lendOrderRepo.findOneByChannelAndChannelOrderNo(channel, channelOrderNo))
                .thenThrow(new RuntimeException("Database connection error"));

        // 执行测试并验证异常
        try {
            lendDbService.findOneByChannelAndChannelOrderNo(channel, channelOrderNo);
            Assert.fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            Assert.assertEquals("Database connection error", e.getMessage());
        }

        // 验证方法调用
        verify(lendOrderRepo, times(1)).findOneByChannelAndChannelOrderNo(channel, channelOrderNo);
    }

    /**
     * TC21: 根据渠道和渠道订单号查询 - 测试参数传递正确性
     */
    @Test
    public void testFindOneByChannelAndChannelOrderNo_ParameterPassing() {
        // 准备测试数据
        String channel = "FQL";
        String channelOrderNo = "FQL_CHANNEL_ORDER_12345";

        LendOrder expectedOrder = new LendOrder();
        expectedOrder.setChannel(channel);
        expectedOrder.setChannelOrderNo(channelOrderNo);

        // Mock 行为
        when(lendOrderRepo.findOneByChannelAndChannelOrderNo(channel, channelOrderNo))
                .thenReturn(expectedOrder);

        // 执行测试
        LendOrder result = lendDbService.findOneByChannelAndChannelOrderNo(channel, channelOrderNo);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(channel, result.getChannel());
        Assert.assertEquals(channelOrderNo, result.getChannelOrderNo());

        // 验证方法调用，确保参数传递正确
        verify(lendOrderRepo, times(1)).findOneByChannelAndChannelOrderNo(channel, channelOrderNo);
    }
}
