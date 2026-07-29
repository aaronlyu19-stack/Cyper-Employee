package cn.caijiajia.channelcore.controller.controller;

import cn.caijiajia.channelcore.components.constants.FeatureKey;
import cn.caijiajia.channelcore.components.service.lend.LendDbService;
import cn.caijiajia.channelcore.components.service.user.UserDbService;
import cn.caijiajia.channelcore.repository.entity.LendOrder;
import cn.caijiajia.channelcore.repository.entity.UserInfo;
import cn.caijiajia.channelcore.resp.XdFeatureResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.when;

/**
 * <pre>
 * XdFeatureController 单元测试
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/10/23
 */
public class XdFeatureControllerTest {

    @InjectMocks
    private XdFeatureController xdFeatureController;

    @Mock
    private UserDbService userDbService;

    @Mock
    private LendDbService lendDbService;

    @Before
    public void setUp() {
        // MockitoJUnitRunner 会自动初始化 Mock 和 InjectMocks
        MockitoAnnotations.initMocks(this);
    }

    /**
     * 测试获取渠道uid - 正常情况
     */
    @Test
    public void testGetChannelUid_Success() {
        // 准备测试数据
        String uid = "test-uid-001";
        String channel = "HB";
        String expectedCuid = "channel-uid-001";

        UserInfo userInfo = new UserInfo();
        userInfo.setUid(uid);
        userInfo.setCuid(expectedCuid);
        userInfo.setChannel(channel);

        // Mock 行为
        when(userDbService.queryUserInfo(channel, null, uid)).thenReturn(userInfo);

        // 执行测试
        XdFeatureResp response = xdFeatureController.getChannelUid(uid, channel);

        // 验证结果
        Assert.assertNotNull(response);
        Assert.assertNotNull(response.getResult());
        Assert.assertEquals(expectedCuid, response.getResult().get(FeatureKey.CHANNEL_UID.getKey()));
    }

    /**
     * 测试获取渠道uid - 用户不存在
     */
    @Test
    public void testGetChannelUid_UserNotFound() {
        // 准备测试数据
        String uid = "non-exist-uid";
        String channel = "HB";

        // Mock 行为 - 返回null表示用户不存在
        when(userDbService.queryUserInfo(channel, null, uid)).thenReturn(null);

        // 执行测试
        XdFeatureResp response = xdFeatureController.getChannelUid(uid, channel);

        // 验证结果 - 应返回空字符串
        Assert.assertNotNull(response);
        Assert.assertNotNull(response.getResult());
        Assert.assertEquals("", response.getResult().get(FeatureKey.CHANNEL_UID.getKey()));
    }

    /**
     * 测试获取渠道uid - uid为空
     */
    @Test(expected = CjjClientException.class)
    public void testGetChannelUid_UidIsBlank() {
        // 执行测试 - uid为空应抛出异常
        xdFeatureController.getChannelUid("", "HB");
    }

    /**
     * 测试获取渠道uid - channel为空
     */
    @Test(expected = CjjClientException.class)
    public void testGetChannelUid_ChannelIsBlank() {
        // 执行测试 - channel为空应抛出异常
        xdFeatureController.getChannelUid("test-uid", "");
    }

    /**
     * 测试获取渠道uid - 参数都为null
     */
    @Test(expected = CjjClientException.class)
    public void testGetChannelUid_AllParamsNull() {
        // 执行测试 - 参数为null应抛出异常
        xdFeatureController.getChannelUid(null, null);
    }

    /**
     * 测试获取渠道订单号 - 正常情况
     */
    @Test
    public void testGetChannelOrderNo_Success() {
        // 准备测试数据
        String orderNo = "order-001";
        String channel = "HB";
        String expectedChannelOrderNo = "channel-order-001";

        LendOrder lendOrder = new LendOrder();
        lendOrder.setOrderNo(orderNo);
        lendOrder.setChannelOrderNo(expectedChannelOrderNo);
        lendOrder.setChannel(channel);

        // Mock 行为
        when(lendDbService.findOneByChannelAndOrderNo(channel, orderNo)).thenReturn(lendOrder);

        // 执行测试
        XdFeatureResp response = xdFeatureController.getChannelOrderNo(orderNo, channel);

        // 验证结果
        Assert.assertNotNull(response);
        Assert.assertNotNull(response.getResult());
        Assert.assertEquals(expectedChannelOrderNo, response.getResult().get(FeatureKey.CHANNEL_ORDER_NO.getKey()));
    }

    /**
     * 测试获取渠道订单号 - 订单不存在
     */
    @Test
    public void testGetChannelOrderNo_OrderNotFound() {
        // 准备测试数据
        String orderNo = "non-exist-order";
        String channel = "HB";

        // Mock 行为 - 返回null表示订单不存在
        when(lendDbService.findOneByChannelAndOrderNo(channel, orderNo)).thenReturn(null);

        // 执行测试
        XdFeatureResp response = xdFeatureController.getChannelOrderNo(orderNo, channel);

        // 验证结果 - 应返回空字符串
        Assert.assertNotNull(response);
        Assert.assertNotNull(response.getResult());
        Assert.assertEquals("", response.getResult().get(FeatureKey.CHANNEL_ORDER_NO.getKey()));
    }

    /**
     * 测试获取渠道订单号 - orderNo为空
     */
    @Test(expected = CjjClientException.class)
    public void testGetChannelOrderNo_OrderNoIsBlank() {
        // 执行测试 - orderNo为空应抛出异常
        xdFeatureController.getChannelOrderNo("", "HB");
    }

    /**
     * 测试获取渠道订单号 - channel为空
     */
    @Test(expected = CjjClientException.class)
    public void testGetChannelOrderNo_ChannelIsBlank() {
        // 执行测试 - channel为空应抛出异常
        xdFeatureController.getChannelOrderNo("order-001", "");
    }

    /**
     * 测试获取渠道订单号 - 参数都为null
     */
    @Test(expected = CjjClientException.class)
    public void testGetChannelOrderNo_AllParamsNull() {
        // 执行测试 - 参数为null应抛出异常
        xdFeatureController.getChannelOrderNo(null, null);
    }

    /**
     * 测试获取渠道uid - cuid为null的情况
     */
    @Test
    public void testGetChannelUid_CuidIsNull() {
        // 准备测试数据
        String uid = "test-uid-002";
        String channel = "ZA";

        UserInfo userInfo = new UserInfo();
        userInfo.setUid(uid);
        userInfo.setCuid(null);
        userInfo.setChannel(channel);

        // Mock 行为
        when(userDbService.queryUserInfo(channel, null, uid)).thenReturn(userInfo);

        // 执行测试
        XdFeatureResp response = xdFeatureController.getChannelUid(uid, channel);

        // 验证结果 - cuid为null应返回空字符串
        Assert.assertNotNull(response);
        Assert.assertNotNull(response.getResult());
        Assert.assertEquals("", response.getResult().get(FeatureKey.CHANNEL_UID.getKey()));
    }

    /**
     * 测试获取渠道订单号 - channelOrderNo为null的情况
     */
    @Test
    public void testGetChannelOrderNo_ChannelOrderNoIsNull() {
        // 准备测试数据
        String orderNo = "order-002";
        String channel = "ZA";

        LendOrder lendOrder = new LendOrder();
        lendOrder.setOrderNo(orderNo);
        lendOrder.setChannelOrderNo(null);
        lendOrder.setChannel(channel);

        // Mock 行为
        when(lendDbService.findOneByChannelAndOrderNo(channel, orderNo)).thenReturn(lendOrder);

        // 执行测试
        XdFeatureResp response = xdFeatureController.getChannelOrderNo(orderNo, channel);

        // 验证结果 - channelOrderNo为null应返回空字符串
        Assert.assertNotNull(response);
        Assert.assertNotNull(response.getResult());
        Assert.assertEquals("", response.getResult().get(FeatureKey.CHANNEL_ORDER_NO.getKey()));
    }
}
