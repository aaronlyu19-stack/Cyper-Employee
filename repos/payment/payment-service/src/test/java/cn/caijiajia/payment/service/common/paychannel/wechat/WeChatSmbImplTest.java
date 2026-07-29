package cn.caijiajia.payment.service.common.paychannel.wechat;

import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.PaymentPayConfigFunctions;
import cn.caijiajia.payment.common.configuration.entity.UserPayConfigV2;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.ThirdPayParamsForm;
import cn.caijiajia.payment.domain.bo.userpay.PreUserPayBo;
import cn.caijiajia.payment.service.manage.payconfig.IPayConfigCommonGather;
import cn.caijiajia.payment.service.userpay.impl.SmbWechatPayUserPayServiceImpl;
import cn.caijiajia.sequence.client.SequenceClient;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;

import java.util.Date;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

// 创建测试专用子类来重写静态方法调用
class TestableWeChatSmbImpl extends WeChatSmbImpl {
    private String mockRequestChannel = "test_channel";
    private String mockOs = "test_os";

    public void setMockRequestChannel(String mockRequestChannel) {
        this.mockRequestChannel = mockRequestChannel;
    }

    public void setMockOs(String mockOs) {
        this.mockOs = mockOs;
    }


    protected String getRequestChannel() {
        return mockRequestChannel;
    }


    protected String getOs() {
        return mockOs;
    }
}

public class WeChatSmbImplTest {

    @InjectMocks
    private TestableWeChatSmbImpl weChatSmbImpl;

    @Mock
    private PaymentConfigs paymentConfigs;

    @Mock
    private SequenceClient sequenceClient;

    @Mock
    private IPayConfigCommonGather payConfigGather;

    @Mock
    private SmbWechatPayUserPayServiceImpl smbWechatPayUserPayServiceimpl;

    @Mock
    private PaymentPayConfigFunctions payConfigFunctions;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testBuildPreUserPayBo_Success() {
        // 准备测试数据 - 确保设置所有必要的字段
        ThirdPayParamsForm form = new ThirdPayParamsForm();
        form.setBizCode("test_biz_code");
        form.setTransactionChannelSource("test_source");
        form.setBody("test_body");
        form.setTransDetail("test_detail");
        form.setOpenid("test_openid");
        form.setTotalAmount("100"); // 添加必要的金额字段
        form.setPassbackParams("{\"uid\":\"test_uid\"}"); // 添加必要的回传参数

        // 设置模拟的请求渠道和系统
        weChatSmbImpl.setMockRequestChannel("test_channel");
        weChatSmbImpl.setMockOs("test_os");

        // 模拟配置信息
        UserPayConfigV2 userPayConfigV2 = mock(UserPayConfigV2.class);
        UserPayConfigV2.ThirdPartyConfig thirdPartyConfig = mock(UserPayConfigV2.ThirdPartyConfig.class);
        when(thirdPartyConfig.getTimeoutTimeInterval()).thenReturn(3600);
        when(userPayConfigV2.getThirdPartyChannelConfig(ThirdPartyChannel.WEIXINSMBPAY)).thenReturn(thirdPartyConfig);
        when(paymentConfigs.getUserPayConfigV2()).thenReturn(userPayConfigV2);

        // 模拟支付配置函数
        Pair<PayChannelEnum, BizTypeEnum> pairChannel = new ImmutablePair<>(PayChannelEnum.WEIXINSMBPAY, BizTypeEnum.USER_PAY);
        when(payConfigFunctions.parseChannelForUserPay(ThirdPartyChannel.WEIXINSMBPAY)).thenReturn(Optional.of(pairChannel));

        // 模拟商户ID查询 - 修正：返回Optional类型
        when(payConfigGather.merchantIdInitialize(anyString(), any(), any())).thenReturn(Optional.of("test_merchant_id"));

        // 模拟序列号生成
        JSONObject sequenceJson = new JSONObject();
        sequenceJson.put("date", new Date());
        sequenceJson.put("value", 12345L);
        when(sequenceClient.getBatchSeqNum(anyString())).thenReturn(sequenceJson);

        // 执行测试
        PreUserPayBo result = weChatSmbImpl.buildPreUserPayBo(form);

        // 验证结果
        assertNotNull(result);
        assertEquals(ThirdPartyChannel.WEIXINSMBPAY, result.getThirdPartyChannel());
        assertEquals(ThirdPartyChannel.WEIXINSMBPAY, result.getRealChannel());
        assertEquals("test_merchant_id", result.getThirdPartyMerchId());
        assertEquals("iOS", result.getOs()); // 注意：代码中硬编码为"iOS"
        assertEquals("test_source", result.getTransactionChannelSource());
        assertEquals("test_body", result.getRemark());
        assertEquals(3600, result.getTimeoutTimeInterval());
        assertEquals("test_detail", result.getTransDetail());
        assertEquals("test_openid", result.getOpenid());
        assertNotNull(result.getThirdPartyMerchSerial());
        assertNotNull(result.getPreUserPayApplyTime());
    }

    @Test
    public void testBuildPreUserPayBo_WithDefaultTransactionChannelSource() {
        // 准备测试数据，不设置transactionChannelSource
        ThirdPayParamsForm form = new ThirdPayParamsForm();
        form.setBizCode("test_biz_code");
        form.setBody("test_body");
        form.setTotalAmount("100"); // 添加必要的金额字段
        form.setPassbackParams("{\"uid\":\"test_uid\"}"); // 添加必要的回传参数

        // 设置模拟的请求渠道和系统
        weChatSmbImpl.setMockRequestChannel("test_channel");
        weChatSmbImpl.setMockOs("test_os");

        // 模拟配置信息
        UserPayConfigV2 userPayConfigV2 = mock(UserPayConfigV2.class);
        UserPayConfigV2.ThirdPartyConfig thirdPartyConfig = mock(UserPayConfigV2.ThirdPartyConfig.class);
        when(thirdPartyConfig.getTimeoutTimeInterval()).thenReturn(3600);
        when(userPayConfigV2.getThirdPartyChannelConfig(ThirdPartyChannel.WEIXINSMBPAY)).thenReturn(thirdPartyConfig);
        when(paymentConfigs.getUserPayConfigV2()).thenReturn(userPayConfigV2);

        // 模拟支付配置函数
        Pair<PayChannelEnum, BizTypeEnum> pairChannel = new ImmutablePair<>(PayChannelEnum.WEIXINSMBPAY, BizTypeEnum.USER_PAY);
        when(payConfigFunctions.parseChannelForUserPay(ThirdPartyChannel.WEIXINSMBPAY)).thenReturn(Optional.of(pairChannel));

        // 模拟商户ID查询 - 修正：返回Optional类型
        when(payConfigGather.merchantIdInitialize(anyString(), any(), any())).thenReturn(Optional.of("test_merchant_id"));

        // 模拟序列号生成
        JSONObject sequenceJson = new JSONObject();
        sequenceJson.put("date", new Date());
        sequenceJson.put("value", 12345L);
        when(sequenceClient.getBatchSeqNum(anyString())).thenReturn(sequenceJson);

        // 执行测试
        PreUserPayBo result = weChatSmbImpl.buildPreUserPayBo(form);

        // 验证结果 - 应该使用默认的交易来源
        assertEquals(WeChatSmbImpl.DEFAULT_CHANNEL_SOURCE, result.getTransactionChannelSource());
    }

    @Test
    public void testBuildPreUserPayBo_WithoutOpenid() {
        // 准备测试数据，不设置openid
        ThirdPayParamsForm form = new ThirdPayParamsForm();
        form.setBizCode("test_biz_code");
        form.setBody("test_body");
        form.setTotalAmount("100"); // 添加必要的金额字段
        form.setPassbackParams("{\"uid\":\"test_uid\"}"); // 添加必要的回传参数

        // 设置模拟的请求渠道和系统
        weChatSmbImpl.setMockRequestChannel("test_channel");
        weChatSmbImpl.setMockOs("test_os");

        // 模拟配置信息
        UserPayConfigV2 userPayConfigV2 = mock(UserPayConfigV2.class);
        UserPayConfigV2.ThirdPartyConfig thirdPartyConfig = mock(UserPayConfigV2.ThirdPartyConfig.class);
        when(thirdPartyConfig.getTimeoutTimeInterval()).thenReturn(3600);
        when(userPayConfigV2.getThirdPartyChannelConfig(ThirdPartyChannel.WEIXINSMBPAY)).thenReturn(thirdPartyConfig);
        when(paymentConfigs.getUserPayConfigV2()).thenReturn(userPayConfigV2);

        // 模拟支付配置函数
        Pair<PayChannelEnum, BizTypeEnum> pairChannel = new ImmutablePair<>(PayChannelEnum.WEIXINSMBPAY, BizTypeEnum.USER_PAY);
        when(payConfigFunctions.parseChannelForUserPay(ThirdPartyChannel.WEIXINSMBPAY)).thenReturn(Optional.of(pairChannel));

        // 模拟商户ID查询 - 修正：返回Optional类型
        when(payConfigGather.merchantIdInitialize(anyString(), any(), any())).thenReturn(Optional.of("test_merchant_id"));

        // 模拟序列号生成
        JSONObject sequenceJson = new JSONObject();
        sequenceJson.put("date", new Date());
        sequenceJson.put("value", 12345L);
        when(sequenceClient.getBatchSeqNum(anyString())).thenReturn(sequenceJson);

        // 执行测试
        PreUserPayBo result = weChatSmbImpl.buildPreUserPayBo(form);

        // 验证结果 - openid应该为null
        assertNull(result.getOpenid());
    }
}
