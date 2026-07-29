package cn.caijiajia.payment.service.common.paychannel;

import cn.caijiajia.payment.common.req.ThirdPayParamsForm;
import cn.caijiajia.payment.domain.bo.common.decision.input.PayChannelRouterInput;
import cn.caijiajia.payment.domain.bo.common.decision.output.PayChannelRouterOutput;
import cn.caijiajia.payment.service.common.decision.impl.PayChannelRouterDecisionService;
import cn.caijiajia.payment.service.common.factory.DecisionServiceFactory;
import cn.caijiajia.payment.service.common.paychannel.constants.ThirdAppPayEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.Setter;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Setter
class TestableAppPayService extends AppPayService {
    private String mockRequestChannel;


    protected String getRequestChannel() {
        return mockRequestChannel;
    }
}

public class AppPayServiceTest {
    @InjectMocks
    private TestableAppPayService appPayService;

    @Mock
    private DecisionServiceFactory decisionServiceFactory;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testGetThirdAppPayFromBizSys_WithWechatSmbChannel() {
        // 准备测试数据
        ThirdPayParamsForm form = new ThirdPayParamsForm();
        form.setBizCode("test_biz_code");
        form.setThirdPayType(ThirdAppPayEnum.WeChat.name());

        JSONObject passbackParams = new JSONObject();
        passbackParams.put("uid", "test_uid");
        form.setPassbackParams(passbackParams.toJSONString());

        // 设置模拟的请求渠道
        appPayService.setMockRequestChannel("hb");

        // 模拟决策服务返回 WECHAT_SMB 渠道
        PayChannelRouterDecisionService payChannelRouterDecisionService = mock(PayChannelRouterDecisionService.class);
        when(decisionServiceFactory.getPayChannelRouterDecisionService()).thenReturn(payChannelRouterDecisionService);

        PayChannelRouterOutput output = new PayChannelRouterOutput();
        output.setAvailableChannels("WECHAT_SMB");
        when(payChannelRouterDecisionService.execute(any(PayChannelRouterInput.class))).thenReturn(output);

        // 执行测试
        String result = appPayService.getThirdAppPayFromBizSys(form);

        // 验证结果
        assertEquals(ThirdAppPayEnum.WeChatSmb.name(), result);
    }

    @Test
    public void testGetThirdAppPayFromBizSys_WithOtherChannel() {
        // 准备测试数据
        ThirdPayParamsForm form = new ThirdPayParamsForm();
        form.setBizCode("test_biz_code");
        form.setThirdPayType(ThirdAppPayEnum.WeChat.name());

        JSONObject passbackParams = new JSONObject();
        passbackParams.put("uid", "test_uid");
        form.setPassbackParams(passbackParams.toJSONString());

        // 设置模拟的请求渠道
        appPayService.setMockRequestChannel("hb");

        // 模拟决策服务返回非 WECHAT_SMB 渠道
        PayChannelRouterDecisionService payChannelRouterDecisionService = mock(PayChannelRouterDecisionService.class);
        when(decisionServiceFactory.getPayChannelRouterDecisionService()).thenReturn(payChannelRouterDecisionService);

        PayChannelRouterOutput output = new PayChannelRouterOutput();
        output.setAvailableChannels("OTHER_CHANNEL");
        when(payChannelRouterDecisionService.execute(any(PayChannelRouterInput.class))).thenReturn(output);

        // 执行测试
        String result = appPayService.getThirdAppPayFromBizSys(form);

        // 验证结果
        assertEquals(ThirdAppPayEnum.WeChat.name(), result);
    }

    @Test
    public void testGetThirdAppPayFromBizSys_WithException() {
        // 准备测试数据
        ThirdPayParamsForm form = new ThirdPayParamsForm();
        form.setBizCode("test_biz_code");
        form.setThirdPayType(ThirdAppPayEnum.WeChat.name());

        JSONObject passbackParams = new JSONObject();
        passbackParams.put("uid", "test_uid");
        form.setPassbackParams(passbackParams.toJSONString());

        // 设置模拟的请求渠道
        appPayService.setMockRequestChannel("hb");

        // 模拟决策服务抛出异常
        PayChannelRouterDecisionService payChannelRouterDecisionService = mock(PayChannelRouterDecisionService.class);
        when(decisionServiceFactory.getPayChannelRouterDecisionService()).thenReturn(payChannelRouterDecisionService);

        when(payChannelRouterDecisionService.execute(any(PayChannelRouterInput.class))).thenThrow(new RuntimeException("Decision service error"));

        // 执行测试
        String result = appPayService.getThirdAppPayFromBizSys(form);

        // 验证结果
        assertEquals(ThirdAppPayEnum.WeChat.name(), result);
    }

    @Test
    public void testGetThirdAppPayFromBizSys_WithNullPassbackParams() {
        // 准备测试数据
        ThirdPayParamsForm form = new ThirdPayParamsForm();
        form.setBizCode("test_biz_code");
        form.setThirdPayType(ThirdAppPayEnum.WeChat.name());
        form.setPassbackParams(null);

        // 设置模拟的请求渠道
        appPayService.setMockRequestChannel("hb");

        // 模拟决策服务返回 WECHAT_SMB 渠道
        PayChannelRouterDecisionService payChannelRouterDecisionService = mock(PayChannelRouterDecisionService.class);
        when(decisionServiceFactory.getPayChannelRouterDecisionService()).thenReturn(payChannelRouterDecisionService);

        when(payChannelRouterDecisionService.execute(any(PayChannelRouterInput.class))).thenThrow(new RuntimeException("模拟异常"));

        // 执行测试
        String result = appPayService.getThirdAppPayFromBizSys(form);

        // 验证结果
        assertEquals(ThirdAppPayEnum.WeChat.name(), result);
    }
}
