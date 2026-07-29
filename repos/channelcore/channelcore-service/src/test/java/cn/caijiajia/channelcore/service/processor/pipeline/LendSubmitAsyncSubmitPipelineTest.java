package cn.caijiajia.channelcore.service.processor.pipeline;

import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.integration.http.feign.lendengine.LendengineDelegator;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessRequest;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessResponse;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.TerminalProcessService;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
import cn.caijiajia.channelcore.service.common.credit.IBeforeLendSubmitService;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditQueryServiceImpl;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.lendengine.common.bo.UserCardBo;
import cn.caijiajia.lendengine.common.resp.GetLendResultResp;
import cn.caijiajia.lendengine.common.resp.LendConfirmResp;
import cn.caijiajia.lendengine.common.resp.LendSubmitResp;
import cn.caijiajia.lendengine.feignclient.LendFeignClient;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.tuple.Pair;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.reflect.Whitebox;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

/**
 * @author wuxiaoxing
 * @date 2023/12/6 16:26
 */
public class LendSubmitAsyncSubmitPipelineTest {

    @Mock
    private LendBasicServiceImpl lendBasicService;

    @Mock
    private CreditQueryServiceImpl creditQueryService;

    @InjectMocks
    private LendSubmitAsyncSubmitPipeline lendSubmitAsyncSubmitPipeline;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private LendengineDelegator lendengineDelegator;

    @Mock
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    @Mock
    private ChannelcoreProductImpl channelcoreProduct;

    @Mock
    private LendTrackingService lendTrackingService;
    @Mock
    private TrackingProducer trackingProducer;
    @Mock
    private LoanLifeTokenWrapMapper loanLifeTokenWrapMapper;
    @Mock
    private LendFeignClient lendFeignClient;

    @Mock
    private PipelineProcessRequest pipelineProcessRequest;

    @Mock
    private LendParams lendParams;

    @Mock
    private List<IBeforeLendSubmitService> beforeLendSubmitServiceList;

    @Mock
    private LendSyncAuditStatusV2Pipeline lendSyncAuditStatusV2Pipeline;

    @Mock
    private TerminalProcessService terminalProcessService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("lendProduct", "11111");
        Mockito.when(configsUtil.getChannelParam(Mockito.anyString())).thenReturn(jsonObject);
        Mockito.when(configsUtil.getChannelLendSource(Mockito.anyString())).thenReturn("1111");

        ReflectionTestUtils.setField(lendTrackingService, "trackingProducer", trackingProducer);
        ReflectionTestUtils.setField(lendTrackingService, "loanLifeTokenWrapMapper", loanLifeTokenWrapMapper);
        ReflectionTestUtils.setField(lendTrackingService, "configsUtil", configsUtil);

        // 设置默认值
        when(pipelineProcessRequest.getHandledTimes()).thenReturn(0);
        when(pipelineProcessRequest.getMaxTimes()).thenReturn(5);

        when(lendParams.getChannel()).thenReturn("test_channel");
        when(lendParams.getUid()).thenReturn("test_uid");
        when(lendParams.getInnerSerial()).thenReturn("inner_serial");
        when(lendParams.getBizSerial()).thenReturn("biz_serial");
        when(lendParams.getSerial()).thenReturn("serial");
        when(lendParams.getPrincipal()).thenReturn(1000);
        when(lendParams.getStage()).thenReturn(12);
        when(lendParams.getLendAt()).thenReturn(new Date());
        when(lendParams.getLoanLifeToken()).thenReturn("token");

        when(beforeLendSubmitServiceList.iterator()).thenReturn(Collections.singletonList(mock(IBeforeLendSubmitService.class)).iterator());

    }

    @Test
    public void pipelineProcess() {
        // Arrange
        PipelineProcessRequest request = PipelineProcessRequest.builder().build();
        request.setFacts("{\"uid\":123,\"channel\":\"channel\",\"innerSerial\":\"innerSerial\",\"bizSerial\":456}");
        request.setContextParam("contextParam");
        request.setMaxTimes(3);
        request.setHandledTimes(2);

        LendParams lendParams = new LendParams();
        lendParams.setUid("123321");
        lendParams.setChannel("channel");
        lendParams.setInnerSerial("innerSerial");
        lendParams.setBizSerial("123321");
        lendParams.setExtInfo("{}");


        UserCardBo lendCard = new UserCardBo();

        LendSubmitResp lendSubmitResp = new LendSubmitResp();
        lendSubmitResp.setRespCode(200);
        lendSubmitResp.setLendCard(lendCard);
        Mockito.when(lendengineDelegator.submitLend(Mockito.any())).thenReturn(lendSubmitResp);

        LendConfirmResp lendConfirmResp = new LendConfirmResp();
        lendConfirmResp.setRespCode(200);
        Mockito.when(lendengineDelegator.confirmLend(Mockito.any())).thenReturn(lendConfirmResp);

        QueryCreditResponse queryCreditResponse = new QueryCreditResponse();

        Mockito.when(lendOrderExtWrapMapper.updateOrderNoAndBankAndAssetIdByInnerSerial(Mockito.anyString(), Mockito.anyString(),
                Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.anyString())).thenReturn(1);

        Mockito.doNothing().when(channelcoreProduct).sendRouterEventExceedMsg(Mockito.anyString(), Mockito.anyString(), Mockito.any());

        // Act
        PipelineProcessResponse result = lendSubmitAsyncSubmitPipeline.pipelineProcess(request);

    }


    /**
     * 测试幂等性检查通过的情况
     */
    @Test
    public void testLendSubmit_IdempotentCheckPass() {
        PipelineProcessRequest request = PipelineProcessRequest.builder().build();
        request.setFacts("{\"uid\":123,\"channel\":\"channel\",\"innerSerial\":\"innerSerial\",\"bizSerial\":456}");
        request.setContextParam("contextParam");
        request.setMaxTimes(3);
        request.setHandledTimes(2);

        LendParams lendParams = new LendParams();
        lendParams.setUid("123321");
        lendParams.setChannel("channel");
        lendParams.setInnerSerial("innerSerial");
        lendParams.setBizSerial("123321");
        lendParams.setExtInfo("{}");

        // mock 数据-幂等
        GetLendResultResp resultBO = new GetLendResultResp();
        resultBO.setOrderNo("EXISTING_ORDER");
        resultBO.setAssetBank("ICBC");
        resultBO.setAssetProductId("ASSET_001");
        when(lendFeignClient.getLendResult(any())).thenReturn(resultBO);
        Mockito.when(lendOrderExtWrapMapper.updateOrderNoAndBankAndAssetIdByInnerSerial(Mockito.anyString(), Mockito.anyString(),
                Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.anyString())).thenReturn(1);
        Mockito.doNothing().when(channelcoreProduct).sendRouterEventExceedMsg(Mockito.anyString(), Mockito.anyString(), Mockito.any());

        final LendTrackingService lendTrackingServiceSpy = spy(LendTrackingService.class);
        ReflectionTestUtils.setField(lendSubmitAsyncSubmitPipeline, "lendTrackingService", lendTrackingServiceSpy);

        // Act
        PipelineProcessResponse result = lendSubmitAsyncSubmitPipeline.pipelineProcess(request);

        // 验证结果
        assertNotNull(result);
    }

    /**
     * 测试正常借款提交流程
     */
    @Test
    public void testHandle_NormalFlow() throws Exception {
        // 准备数据
        LendConfirmResp lendConfirmResp = new LendConfirmResp();
        lendConfirmResp.setOrderNo("order_123");
        lendConfirmResp.setAssetBank("bank_abc");
        lendConfirmResp.setAssetProductId("product_123");

        QueryCreditResponse queryCreditResponse = new QueryCreditResponse();
        queryCreditResponse.setMaxAmount(5000);

        // 设置模拟行为
        when(lendTrackingService.trackingFunctionUpdateBizSerial(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(lendConfirmResp);

        when(creditQueryService.creditQuery(any(), any())).thenReturn(queryCreditResponse);

        // 执行测试
        Pair<PipelineProcessRequest, LendParams> pair = Pair.of(pipelineProcessRequest, lendParams);
        PipelineProcessResponse response = Whitebox.invokeMethod(lendSubmitAsyncSubmitPipeline, "handle", pair);

        // 验证行为
        assertNotNull(response);
        assertEquals(PipelineExecStatus.DONE, response.getProcessExecStatus());
        assertEquals(lendSyncAuditStatusV2Pipeline, response.getNextProcess());

        verify(lendBasicService).updateOrderNoAndStatusBySerialAndChannel(any(), any(), any(), any());
        verify(lendOrderExtWrapMapper).updateOrderNoAndBankAndAssetIdByInnerSerial(any(), any(), any(), any(), any(), any());
    }

    /**
     * 测试借款提交返回空响应的情况
     */
    @Test
    public void testHandle_LendConfirmRespIsNull() throws Exception {
        // 设置模拟行为
        when(lendTrackingService.trackingFunctionUpdateBizSerial(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(null);

        // 执行测试
        Pair<PipelineProcessRequest, LendParams> pair = Pair.of(pipelineProcessRequest, lendParams);
        PipelineProcessResponse response = Whitebox.invokeMethod(lendSubmitAsyncSubmitPipeline, "handle", pair);

        // 验证行为
        assertNotNull(response);
        assertEquals(PipelineExecStatus.PAUSED, response.getProcessExecStatus());
        assertNull(response.getNextProcess());
    }

    /**
     * 测试借款提交返回空订单号的情况
     */
    @Test
    public void testHandle_OrderNoIsEmpty() throws Exception {
        // 准备数据
        LendConfirmResp lendConfirmResp = new LendConfirmResp();

        // 设置模拟行为
        when(lendTrackingService.trackingFunctionUpdateBizSerial(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(lendConfirmResp);

        // 执行测试
        Pair<PipelineProcessRequest, LendParams> pair = Pair.of(pipelineProcessRequest, lendParams);
        PipelineProcessResponse response = Whitebox.invokeMethod(lendSubmitAsyncSubmitPipeline, "handle", pair);

        // 验证行为
        assertNotNull(response);
        assertEquals(PipelineExecStatus.PAUSED, response.getProcessExecStatus());
        assertNull(response.getNextProcess());
    }

    /**
     * 测试发生异常且达到最大重试次数的情况
     */
    @Test
    public void testHandle_ExceptionWithMaxRetry() throws Exception {
        // 修改模拟行为
        when(pipelineProcessRequest.getHandledTimes()).thenReturn(4); // 第五次执行
        when(pipelineProcessRequest.getMaxTimes()).thenReturn(5);

        doThrow(new RuntimeException("测试异常")).when(lendTrackingService).trackingFunctionUpdateBizSerial(any(), any(), any(), any(), any(), any(), any());

        // 执行测试
        Pair<PipelineProcessRequest, LendParams> pair = Pair.of(pipelineProcessRequest, lendParams);
        PipelineProcessResponse response = Whitebox.invokeMethod(lendSubmitAsyncSubmitPipeline, "handle", pair);

        // 验证行为
        assertNotNull(response);
        assertEquals(PipelineExecStatus.DONE, response.getProcessExecStatus());
        assertEquals(terminalProcessService, response.getNextProcess());

        verify(channelcoreProduct).sendRouterEventExceedMsg(any(), any(), any(LendResultRabbitMqRequest.class));
    }

    /**
     * 测试发生异常但未达到最大重试次数的情况
     */
    @Test
    public void testHandle_ExceptionWithoutMaxRetry() throws Exception {
        // 修改模拟行为
        when(pipelineProcessRequest.getHandledTimes()).thenReturn(2); // 第三次执行
        when(pipelineProcessRequest.getMaxTimes()).thenReturn(5);

        doThrow(new RuntimeException("测试异常")).when(lendTrackingService).trackingFunctionUpdateBizSerial(any(), any(), any(), any(), any(), any(), any());

        // 执行测试
        Pair<PipelineProcessRequest, LendParams> pair = Pair.of(pipelineProcessRequest, lendParams);
        PipelineProcessResponse response = Whitebox.invokeMethod(lendSubmitAsyncSubmitPipeline, "handle", pair);

        // 验证行为
        assertNotNull(response);
        assertEquals(PipelineExecStatus.PAUSED, response.getProcessExecStatus());
        assertNull(response.getNextProcess());
    }
}