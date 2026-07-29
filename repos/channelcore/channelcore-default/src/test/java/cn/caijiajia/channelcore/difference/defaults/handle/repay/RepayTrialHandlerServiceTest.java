package cn.caijiajia.channelcore.difference.defaults.handle.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.repay.IRepayCheckService;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayCheckServiceImpl;
import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import com.alibaba.fastjson.JSON;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * 单元测试：RepayTrialHandlerService#repayCheck 方法
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({HttpReqContextLocal.class, JSON.class})
public class RepayTrialHandlerServiceTest {

    @InjectMocks
    private RepayTrialHandlerService repayTrialHandlerService;

    @Mock
    private ChannelConfigService channelConfigService;

    @Mock
    private RepayCheckServiceImpl repayCheckService;

    private static final Logger logger = LoggerFactory.getLogger(RepayTrialHandlerService.class);

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        // 注入依赖
        ReflectionTestUtils.setField(repayTrialHandlerService, "channelConfigService", channelConfigService);
        ReflectionTestUtils.setField(repayTrialHandlerService, "repayCheckService", repayCheckService);
    }

    /**
     * TC001: repayConfig 为 null，应默认执行 repayCheckService.repayCheck(...)
     */
    @Test
    public void testRepayCheck_WhenRepayConfigIsNull_ShouldCallRepayCheck() {
        String channel = "testChannel";
        LendOrder lendOrder = new LendOrder();
        lendOrder.setOrderNo("123456");
        List<Integer> stages = Arrays.asList(1, 2);
        OrderInfoResp orderInfoResp = new OrderInfoResp();

        // 模拟返回 null
        when(channelConfigService.getRepayConfigNotThrowException(channel)).thenReturn(null);

        // 执行方法
        repayTrialHandlerService.repayCheck(channel, lendOrder, stages, orderInfoResp);

        // 验证 repayCheck 被调用
        verify(repayCheckService, times(1)).repayCheck(channel, lendOrder.getOrderNo(), stages, orderInfoResp);
    }

    /**
     * TC002: loanCheckTrialSwitch 为 Y，应执行 repayCheckService.repayCheck(...)
     */
    @Test
    public void testRepayCheck_WhenLoanCheckTrialSwitchIsY_ShouldCallRepayCheck() {
        String channel = "testChannel";
        LendOrder lendOrder = new LendOrder();
        lendOrder.setOrderNo("123456");
        List<Integer> stages = Arrays.asList(1, 2);
        OrderInfoResp orderInfoResp = new OrderInfoResp();

        RepayConfig repayConfig = new RepayConfig();
        repayConfig.setLoanCheckTrialSwitch(Indicator.Y);

        // 模拟返回配置
        when(channelConfigService.getRepayConfigNotThrowException(channel)).thenReturn(repayConfig);

        // 执行方法
        repayTrialHandlerService.repayCheck(channel, lendOrder, stages, orderInfoResp);

        // 验证 repayCheck 被调用
        verify(repayCheckService, times(1)).repayCheck(channel, lendOrder.getOrderNo(), stages, orderInfoResp);
    }

    /**
     * TC003: loanCheckTrialSwitch 为 N，不应执行 repayCheckService.repayCheck(...)
     */
    @Test
    public void testRepayCheck_WhenLoanCheckTrialSwitchIsN_ShouldNotCallRepayCheck() {
        String channel = "testChannel";
        LendOrder lendOrder = new LendOrder();
        lendOrder.setOrderNo("123456");
        List<Integer> stages = Arrays.asList(1, 2);
        OrderInfoResp orderInfoResp = new OrderInfoResp();

        RepayConfig repayConfig = new RepayConfig();
        repayConfig.setLoanCheckTrialSwitch(Indicator.N);

        // 模拟返回配置
        when(channelConfigService.getRepayConfigNotThrowException(channel)).thenReturn(repayConfig);

        // 执行方法
        repayTrialHandlerService.repayCheck(channel, lendOrder, stages, orderInfoResp);

        // 验证 repayCheck 未被调用
        verify(repayCheckService, never()).repayCheck(anyString(), anyString(), anyList(), any());
    }
}
