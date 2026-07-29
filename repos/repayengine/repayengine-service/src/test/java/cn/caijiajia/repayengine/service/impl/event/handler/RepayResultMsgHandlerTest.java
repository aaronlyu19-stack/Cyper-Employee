package cn.caijiajia.repayengine.service.impl.event.handler;

import cn.caijiajia.repayengine.common.constant.MessageTopic;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.msg.RepayApplyResultMsg;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

/**
 * RepayResultMsgHandler 单元测试
 *
 * @author: yuyizhao
 * @create: 2026/03/04
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RepayResultMsgHandlerTest {
    @InjectMocks
    private RepayResultMsgHandler repayResultMsgHandler;

    @Mock
    private Configs configs;

    @Mock
    private ConfigFunctions configFunctions;

    /**
     * 测试：消息类型不匹配，返回false
     */
    @Test
    public void testIfAsyncMsgSupported_WrongTopic() {
        // 准备测试数据
        String msgTopic = "other.topic";
        RepayApplyResultMsg msg = new RepayApplyResultMsg();

        // 执行测试
        boolean result = repayResultMsgHandler.ifAsyncMsgSupported(msgTopic, null, msg);

        // 验证结果
        Assert.assertFalse(result);
    }

    /**
     * 测试：消息对象类型错误（String类型），返回false
     */
    @Test
    public void testIfAsyncMsgSupported_WrongObjectType_String() {
        // 准备测试数据
        String msgTopic = MessageTopic.EXCHANGE_REPAY_RESULT;
        String msg = "test message";

        // 执行测试
        boolean result = repayResultMsgHandler.ifAsyncMsgSupported(msgTopic, null, msg);

        // 验证结果
        Assert.assertFalse(result);
    }

    /**
     * 测试：uid为空，RepayWay匹配，返回true（走异步）
     */
    @Test
    public void testIfAsyncMsgSupported_UidIsNull_RepayWayMatch() {
        // 准备测试数据
        String msgTopic = MessageTopic.EXCHANGE_REPAY_RESULT;
        RepayApplyResultMsg msg = new RepayApplyResultMsg();
        msg.setUid(null);
        msg.setRepayWay(RepayWay.AUTO_DEDUCT);

        List<String> repayWays = Lists.newArrayList(RepayWay.AUTO_DEDUCT.name());

        // Mock配置
        Mockito.when(configs.getRepayResultMsgAsynRepayWays()).thenReturn(repayWays);
        Mockito.when(configFunctions.checkRepayResultAsyncByUidPrefix(null)).thenReturn(true);

        // 执行测试
        boolean result = repayResultMsgHandler.ifAsyncMsgSupported(msgTopic, null, msg);

        // 验证结果：uid为空且RepayWay匹配，应该走异步
        Assert.assertTrue(result);
        Mockito.verify(configFunctions, Mockito.times(1)).checkRepayResultAsyncByUidPrefix(null);
    }

    /**
     * 测试：灰度配置为空，uid命中默认逻辑，RepayWay匹配，返回true（走异步）
     */
    @Test
    public void testIfAsyncMsgSupported_GrayConfigEmpty_RepayWayMatch() {
        // 准备测试数据
        String msgTopic = MessageTopic.EXCHANGE_REPAY_RESULT;
        RepayApplyResultMsg msg = new RepayApplyResultMsg();
        msg.setUid("123456");
        msg.setRepayWay(RepayWay.AUTO_DEDUCT);

        List<String> repayWays = Lists.newArrayList(RepayWay.AUTO_DEDUCT.name());

        // Mock配置：灰度配置为空，checkRepayResultAsyncByUidPrefix返回true
        Mockito.when(configs.getRepayResultMsgAsynRepayWays()).thenReturn(repayWays);
        Mockito.when(configFunctions.checkRepayResultAsyncByUidPrefix("123456")).thenReturn(true);

        // 执行测试
        boolean result = repayResultMsgHandler.ifAsyncMsgSupported(msgTopic, null, msg);

        // 验证结果：配置为空时全量走异步
        Assert.assertTrue(result);
        Mockito.verify(configFunctions, Mockito.times(1)).checkRepayResultAsyncByUidPrefix("123456");
    }

    /**
     * 测试：uid命中灰度（走异步），RepayWay匹配，返回true（走异步）
     */
    @Test
    public void testIfAsyncMsgSupported_UidMatchGray_RepayWayMatch() {
        // 准备测试数据
        String msgTopic = MessageTopic.EXCHANGE_REPAY_RESULT;
        RepayApplyResultMsg msg = new RepayApplyResultMsg();
        msg.setUid("123456");
        msg.setRepayWay(RepayWay.AUTO_DEDUCT);

        List<String> repayWays = Lists.newArrayList(RepayWay.AUTO_DEDUCT.name());

        // Mock配置：uid命中灰度
        Mockito.when(configs.getRepayResultMsgAsynRepayWays()).thenReturn(repayWays);
        Mockito.when(configFunctions.checkRepayResultAsyncByUidPrefix("123456")).thenReturn(true);

        // 执行测试
        boolean result = repayResultMsgHandler.ifAsyncMsgSupported(msgTopic, null, msg);

        // 验证结果：uid命中灰度且RepayWay匹配，走异步
        Assert.assertTrue(result);
        Mockito.verify(configFunctions, Mockito.times(1)).checkRepayResultAsyncByUidPrefix("123456");
    }

    /**
     * 测试：uid不命中灰度（走同步），RepayWay匹配，返回false（走同步）
     */
    @Test
    public void testIfAsyncMsgSupported_UidNotMatchGray_RepayWayMatch() {
        // 准备测试数据
        String msgTopic = MessageTopic.EXCHANGE_REPAY_RESULT;
        RepayApplyResultMsg msg = new RepayApplyResultMsg();
        msg.setUid("888888");
        msg.setRepayWay(RepayWay.AUTO_DEDUCT);

        List<String> repayWays = Lists.newArrayList(RepayWay.AUTO_DEDUCT.name());

        // Mock配置：uid不命中灰度
        Mockito.when(configs.getRepayResultMsgAsynRepayWays()).thenReturn(repayWays);
        Mockito.when(configFunctions.checkRepayResultAsyncByUidPrefix("888888")).thenReturn(false);

        // 执行测试
        boolean result = repayResultMsgHandler.ifAsyncMsgSupported(msgTopic, null, msg);

        // 验证结果：uid不命中灰度，走同步
        Assert.assertFalse(result);
        Mockito.verify(configFunctions, Mockito.times(1)).checkRepayResultAsyncByUidPrefix("888888");
    }

    /**
     * 测试：uid命中灰度，但RepayWay不匹配，返回false（走同步）
     */
    @Test
    public void testIfAsyncMsgSupported_UidMatchGray_RepayWayNotMatch() {
        // 准备测试数据
        String msgTopic = MessageTopic.EXCHANGE_REPAY_RESULT;
        RepayApplyResultMsg msg = new RepayApplyResultMsg();
        msg.setUid("123456");
        msg.setRepayWay(RepayWay.AO_OFFLINE);

        List<String> repayWays = Lists.newArrayList(RepayWay.AUTO_DEDUCT.name());

        // Mock配置
        Mockito.when(configs.getRepayResultMsgAsynRepayWays()).thenReturn(repayWays);
        // 执行测试
        boolean result = repayResultMsgHandler.ifAsyncMsgSupported(msgTopic, null, msg);
        // 验证结果：RepayWay不匹配，走同步
        Assert.assertFalse(result);
    }

    /**
     * 测试：MANUAL_REPAY方式，uid命中灰度，返回true（走异步）
     */
    @Test
    public void testIfAsyncMsgSupported_ManualRepay_UidMatchGray() {
        // 准备测试数据
        String msgTopic = MessageTopic.EXCHANGE_REPAY_RESULT;
        RepayApplyResultMsg msg = new RepayApplyResultMsg();
        msg.setUid("123456");
        msg.setRepayWay(RepayWay.MANUAL_REPAY);

        List<String> repayWays = Lists.newArrayList(RepayWay.AUTO_DEDUCT.name(), RepayWay.MANUAL_REPAY.name());

        // Mock配置
        Mockito.when(configs.getRepayResultMsgAsynRepayWays()).thenReturn(repayWays);
        Mockito.when(configFunctions.checkRepayResultAsyncByUidPrefix("123456")).thenReturn(true);

        // 执行测试
        boolean result = repayResultMsgHandler.ifAsyncMsgSupported(msgTopic, null, msg);

        // 验证结果：MANUAL_REPAY且uid命中灰度，走异步
        Assert.assertTrue(result);
        Mockito.verify(configFunctions, Mockito.times(1)).checkRepayResultAsyncByUidPrefix("123456");
    }

    /**
     * 测试：MANUAL_REPAY方式，uid不命中灰度，返回false（走同步）
     */
    @Test
    public void testIfAsyncMsgSupported_ManualRepay_UidNotMatchGray() {
        // 准备测试数据
        String msgTopic = MessageTopic.EXCHANGE_REPAY_RESULT;
        RepayApplyResultMsg msg = new RepayApplyResultMsg();
        msg.setUid("888888");
        msg.setRepayWay(RepayWay.MANUAL_REPAY);

        List<String> repayWays = Lists.newArrayList(RepayWay.AUTO_DEDUCT.name(), RepayWay.MANUAL_REPAY.name());

        // Mock配置
        Mockito.when(configs.getRepayResultMsgAsynRepayWays()).thenReturn(repayWays);
        Mockito.when(configFunctions.checkRepayResultAsyncByUidPrefix("888888")).thenReturn(false);

        // 执行测试
        boolean result = repayResultMsgHandler.ifAsyncMsgSupported(msgTopic, null, msg);

        // 验证结果：uid不命中灰度，走同步
        Assert.assertFalse(result);
        Mockito.verify(configFunctions, Mockito.times(1)).checkRepayResultAsyncByUidPrefix("888888");
    }
}
