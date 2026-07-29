package cn.caijiajia.hbloandeal.service.lendv3;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.ChannelInterceptConfBo;
import cn.caijiajia.hbloandeal.bo.LendPrepositionRecord;
import cn.caijiajia.hbloandeal.common.constant.HbloandealConstants;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2NextStep;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.LogMonitorService;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import org.junit.After;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * LendV3Resolver#checkChannelIntercept 渠道拦截校验单测
 *
 * @author 黄昊
 * @date 2026/3/12
 */
public class LendV3ResolverCheckChannelInterceptTest extends BaseMockTest {

    @InjectMocks
    private LendV3Resolver lendV3Resolver;

    @Mock
    private Configs configs;

    @Mock
    private LendPrepositionRecordService recordService;

    @Mock
    private LogMonitorService logMonitorService;

    @After
    public void tearDown() {
        ParameterThreadLocal.clear();
    }

    private TryLendV2Req buildReq() {
        return toObject("mockData/TryLendV2Req.json", TryLendV2Req.class);
    }

    private ChannelInterceptConfBo buildChannelInterceptConf() {
        return toObject("mockData/ChannelInterceptConfBo.json", ChannelInterceptConfBo.class);
    }

    private TryLendV2Resp invokeCheckChannelIntercept(TryLendV2Req req) throws Exception {
        Method method = LendV3Resolver.class.getDeclaredMethod("checkChannelIntercept", TryLendV2Req.class);
        method.setAccessible(true);
        return (TryLendV2Resp) method.invoke(lendV3Resolver, req);
    }

    /**
     * 配置为null时，不拦截
     */
    @Test
    public void checkChannelIntercept_configNull_returnNull() throws Exception {
        when(configs.getChannelInterceptConf()).thenReturn(null);

        TryLendV2Resp resp = invokeCheckChannelIntercept(buildReq());

        Assert.assertNull(resp);
        verify(recordService, never()).queryRecord();
    }

    /**
     * 配置开关关闭时，不拦截
     */
    @Test
    public void checkChannelIntercept_enabledFalse_returnNull() throws Exception {
        ChannelInterceptConfBo conf = buildChannelInterceptConf();
        conf.setEnabled(false);
        when(configs.getChannelInterceptConf()).thenReturn(conf);

        TryLendV2Resp resp = invokeCheckChannelIntercept(buildReq());

        Assert.assertNull(resp);
        verify(recordService, never()).queryRecord();
    }

    /**
     * 配置enabled为null时，不拦截
     */
    @Test
    public void checkChannelIntercept_enabledNull_returnNull() throws Exception {
        ChannelInterceptConfBo conf = buildChannelInterceptConf();
        conf.setEnabled(null);
        when(configs.getChannelInterceptConf()).thenReturn(conf);

        TryLendV2Resp resp = invokeCheckChannelIntercept(buildReq());

        Assert.assertNull(resp);
        verify(recordService, never()).queryRecord();
    }

    /**
     * 请求渠道为空时，不拦截
     */
    @Test
    public void checkChannelIntercept_requestChannelBlank_returnNull() throws Exception {
        ChannelInterceptConfBo conf = buildChannelInterceptConf();
        when(configs.getChannelInterceptConf()).thenReturn(conf);
        // 不设置requestChannel，默认为null

        TryLendV2Resp resp = invokeCheckChannelIntercept(buildReq());

        Assert.assertNull(resp);
        verify(recordService, never()).queryRecord();
    }

    /**
     * 拦截渠道列表为空时，不拦截
     */
    @Test
    public void checkChannelIntercept_interceptChannelsEmpty_returnNull() throws Exception {
        ChannelInterceptConfBo conf = buildChannelInterceptConf();
        conf.setInterceptChannels(Collections.emptyList());
        when(configs.getChannelInterceptConf()).thenReturn(conf);
        ParameterThreadLocal.setRequestChannel("APP");

        TryLendV2Resp resp = invokeCheckChannelIntercept(buildReq());

        Assert.assertNull(resp);
        verify(recordService, never()).queryRecord();
    }

    /**
     * 请求渠道不在拦截列表中时，不拦截
     */
    @Test
    public void checkChannelIntercept_channelNotInList_returnNull() throws Exception {
        ChannelInterceptConfBo conf = buildChannelInterceptConf();
        conf.setInterceptChannels(Arrays.asList("channel_a", "channel_b"));
        when(configs.getChannelInterceptConf()).thenReturn(conf);
        ParameterThreadLocal.setRequestChannel("OTHER_CHANNEL");

        TryLendV2Resp resp = invokeCheckChannelIntercept(buildReq());

        Assert.assertNull(resp);
        verify(recordService, never()).queryRecord();
    }

    /**
     * 命中渠道拦截，返回toast弹窗
     */
    @Test
    public void checkChannelIntercept_hitChannel_returnToastResp() throws Exception {
        ChannelInterceptConfBo conf = buildChannelInterceptConf();
        when(configs.getChannelInterceptConf()).thenReturn(conf);
        ParameterThreadLocal.setRequestChannel("APP");

        LendPrepositionRecord record = new LendPrepositionRecord();
        when(recordService.queryRecord()).thenReturn(record);
        doNothing().when(recordService).sendMetricsLogger(any());
        doNothing().when(logMonitorService).tryLendPreCheckIntercept(any(), any());

        TryLendV2Resp resp = invokeCheckChannelIntercept(buildReq());

        Assert.assertNotNull(resp);
        Assert.assertEquals(TryLendV2NextStep.NEXT_STEP_TOAST_TOOLTIP, resp.getNextStep());
        Assert.assertNotNull(resp.getToastInfo());
        Assert.assertEquals("提示", resp.getToastInfo().getTitle());
        Assert.assertEquals("当前渠道暂不支持借款", resp.getToastInfo().getMessage());
        Assert.assertEquals(HbloandealConstants.TRY_LEND_CHANNEL_INTERCEPT_CODE, resp.getReasonCode());
        Assert.assertEquals(HbloandealConstants.TRY_LEND_CHANNEL_INTERCEPT_MSG, resp.getReasonDesc());

        // 验证埋点和日志被调用
        verify(recordService).queryRecord();
        verify(recordService).sendMetricsLogger(any());
        Assert.assertEquals(HbloandealConstants.TRY_LEND_CHANNEL_INTERCEPT_CODE, record.getReasonCode());
        verify(logMonitorService).tryLendPreCheckIntercept(any(), eq(LogMonitorService.CHANNEL_INTERCEPT));
    }

    /**
     * 命中渠道拦截（channel_a），验证不同渠道也能命中
     */
    @Test
    public void checkChannelIntercept_hitChannelA_returnToastResp() throws Exception {
        ChannelInterceptConfBo conf = buildChannelInterceptConf();
        when(configs.getChannelInterceptConf()).thenReturn(conf);
        ParameterThreadLocal.setRequestChannel("channel_a");

        LendPrepositionRecord record = new LendPrepositionRecord();
        when(recordService.queryRecord()).thenReturn(record);
        doNothing().when(recordService).sendMetricsLogger(any());
        doNothing().when(logMonitorService).tryLendPreCheckIntercept(any(), any());

        TryLendV2Resp resp = invokeCheckChannelIntercept(buildReq());

        Assert.assertNotNull(resp);
        Assert.assertEquals(TryLendV2NextStep.NEXT_STEP_TOAST_TOOLTIP, resp.getNextStep());
        Assert.assertEquals("渠道拦截: channel_a", record.getReasonDesc());
    }
}