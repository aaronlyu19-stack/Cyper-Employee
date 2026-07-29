package cn.caijiajia.channelcore.difference.defaults.bizflow.process.lend.submit;

import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.bizflow.client.api.NewBizFlowTask;
import cn.caijiajia.bizflow.common.api.BizFlowTask;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.config.AccessConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.LendConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.LendOrderExtStatusEnum;
import cn.caijiajia.channelcore.integration.http.feign.lendengine.LendengineDelegator;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.lendengine.common.bo.UserCardBo;
import cn.caijiajia.lendengine.common.resp.LendConfirmResp;
import cn.caijiajia.lendengine.common.resp.LendSubmitResp;
import cn.caijiajia.lendengine.feignclient.LendFeignClient;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.*;

/**
 * @author wuxiaoxing
 * @date 2024/3/15 14:14
 */
public class LendSubmitProcess006Test {

    @InjectMocks
    private LendSubmitProcess006 lendSubmitProcess006;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    @Mock
    private LendFeignClient lendFeignClient;

    @Mock
    private LendengineDelegator lendengineDelegator;

    @Mock
    private ILendBasicService lendBasicService;

    @Mock
    private ICreditQueryService creditQueryService;

    @Mock
    private LendTrackingService lendTrackingService;
    @Mock
    private TrackingProducer trackingProducer;
    @Mock
    private LoanLifeTokenWrapMapper loanLifeTokenWrapMapper;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        Mockito.when(lendengineDelegator.confirmLend(Mockito.any()))
                .thenAnswer(e -> {
                    LendConfirmResp lendConfirmResp = new LendConfirmResp();
                    lendConfirmResp.setRespCode(200);
                    return lendConfirmResp;
                });

        Mockito.when(lendengineDelegator.submitLend(Mockito.any()))
                .thenAnswer(e -> {
                    LendSubmitResp lendSubmitResp = new LendSubmitResp();
                    lendSubmitResp.setRespCode(200);
                    UserCardBo lendCard = new UserCardBo();
                    lendCard.setCardId("11111");
                    lendSubmitResp.setLendCard(lendCard);
                    return lendSubmitResp;
                });

        Mockito.when(lendOrderExtWrapMapper.queryExtByInnerSerial(Mockito.anyString()))
                .thenAnswer(e -> {
                    LendOrderExt lendOrderExt = new LendOrderExt();
                    lendOrderExt.setStatus(LendOrderExtStatusEnum.INIT.name());
                    return lendOrderExt;
                });

        ChannelConfig channelConfig = new ChannelConfig();
        AccessConfig accessConfig = new AccessConfig();
        accessConfig.setAccessStrategy(true);
        channelConfig.setAccessConfig(accessConfig);

        LendConfig lendConfig = new LendConfig();
        lendConfig.setStageList(Lists.newArrayList(3, 6, 12));
        lendConfig.setLendSubmitMaxTimes(1);
        channelConfig.setLendConfig(lendConfig);

        Mockito.when(configsUtil.fetchChannelConfigGray(Mockito.anyString())).thenReturn(channelConfig);

        ReflectionTestUtils.setField(lendTrackingService, "trackingProducer", trackingProducer);
        ReflectionTestUtils.setField(lendTrackingService, "loanLifeTokenWrapMapper", loanLifeTokenWrapMapper);
        ReflectionTestUtils.setField(lendTrackingService, "configsUtil", configsUtil);
    }

    @Test
    public void process() {
        Map<String, Object> facts = Maps.newHashMap();
        ProcessInfo<BizContext> processInfo = new ProcessInfo<>();
        processInfo.setFacts(facts);

        BizContext bizContext = new BizContext();
        LendParams lendParams = new LendParams();
        lendParams.setChannel("testChannel");
        bizContext.setLendParams(lendParams);
        processInfo.setRequestParam(bizContext);

        BizflowProcessContext<BizContext> processContext = BizflowProcessContext.<BizContext>builder().build();
        processContext.setProcessInfo(processInfo);

        processContext.getFacts().put(BizFact.PROCESS_HANDLE_SOURCE.getCode(), String.valueOf(11111));

        bizContext.setUserInfo(new UserInfo());

        BizFlowTask bizFlowTask = new NewBizFlowTask();
        bizFlowTask.setRequestParam(bizContext);

        processContext.setBizFlowTask(bizFlowTask);

        ProcessResult result = lendSubmitProcess006.process(processContext, bizContext);
    }


    @Test
    public void exceptionCaught() {

        Map<String, Object> facts = Maps.newHashMap();
        ProcessInfo<BizContext> processInfo = new ProcessInfo<>();
        processInfo.setFacts(facts);

        BizContext bizContext = new BizContext();
        LendParams lendParams = new LendParams();
        lendParams.setChannel("testChannel");
        bizContext.setLendParams(lendParams);
        processInfo.setRequestParam(bizContext);

        BizflowProcessContext processContext = BizflowProcessContext.builder().build();
        processContext.setProcessInfo(processInfo);

        processContext.getFacts().put(BizFact.PROCESS_HANDLE_SOURCE.getCode(), String.valueOf(11111));


        ProcessResult result = lendSubmitProcess006.process(processContext, bizContext);

    }


    @Test
    public void testProcess_WhenProcessHandleSourceIsNull_ShouldReturnErrorProcessResult() throws Exception {
        // Arrange
        ProcessContext<BizContext> processContext = mock(ProcessContext.class);
        BizContext bizContext = mock(BizContext.class);
        LendParams lendParams = mock(LendParams.class);

        when(processContext.getFacts()).thenReturn(new HashMap<>());
        when(bizContext.getLendParams()).thenReturn(lendParams);

        // Act
        ProcessResult result = lendSubmitProcess006.process(processContext, bizContext);

        // Assert
        Assertions.assertNotNull(result);
        Assertions.assertEquals("流程请求来源非设定来源，callback", result.getMessage());
    }

    @Test
    public void testProcess_WhenLendOrderExtNotInit_ShouldReturnSuccessProcessResult() throws Exception {
        // Arrange
        ProcessContext<BizContext> processContext = mock(ProcessContext.class);
        BizContext bizContext = mock(BizContext.class);
        LendParams lendParams = mock(LendParams.class);

        Map<String, Object> facts = new HashMap<>();
        facts.put(BizFact.PROCESS_HANDLE_SOURCE.getCode(), "test-source");
        facts.put(BizFact.LEND_SUBMIT_TIMES.getCode(), "1");

        when(processContext.getFacts()).thenReturn(facts);
        when(bizContext.getLendParams()).thenReturn(lendParams);
        when(lendParams.getInnerSerial()).thenReturn("inner-serial");

        LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setStatus(LendOrderExtStatusEnum.PROCESSING.name());
        when(lendOrderExtWrapMapper.queryExtByInnerSerial("inner-serial")).thenReturn(lendOrderExt);

        // Act
        ProcessResult result = lendSubmitProcess006.process(processContext, bizContext);

        // Assert
        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.getProcessExecStatus().toString().contains("SUCCESS"));
    }

    @Test
    public void testProcess_WhenLendConfirmRespIsNull_ShouldReturnCallbackProcessResult() throws Exception {
        // Arrange
        ProcessContext<BizContext> processContext = mock(ProcessContext.class);
        BizContext bizContext = mock(BizContext.class);
        LendParams lendParams = mock(LendParams.class);

        Map<String, Object> facts = new HashMap<>();
        facts.put(BizFact.PROCESS_HANDLE_SOURCE.getCode(), "test-source");
        facts.put(BizFact.LEND_SUBMIT_TIMES.getCode(), "1");

        when(processContext.getFacts()).thenReturn(facts);
        when(bizContext.getLendParams()).thenReturn(lendParams);
        when(lendParams.getInnerSerial()).thenReturn("inner-serial");
        when(lendParams.getChannel()).thenReturn("channel");
        when(lendParams.getUid()).thenReturn("uid");
        when(lendParams.getBizSerial()).thenReturn("biz-serial");
        when(lendParams.getLoanLifeToken()).thenReturn("token");

        LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setStatus(LendOrderExtStatusEnum.INIT.name());
        when(lendOrderExtWrapMapper.queryExtByInnerSerial("inner-serial")).thenReturn(lendOrderExt);

        when(lendTrackingService.trackingFunctionUpdateBizSerial(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(null);

        // Act
        ProcessResult result = lendSubmitProcess006.process(processContext, bizContext);

        // Assert
        Assertions.assertNotNull(result);
        Assertions.assertEquals("借款提交异常，稍后重试!", result.getMessage());
    }

    @Test
    public void testProcess_WhenSubmitTimesGreaterThanOne_ShouldReturnSuccessProcessResult() throws Exception {
        // Arrange
        ProcessContext<BizContext> processContext = mock(ProcessContext.class);
        BizContext bizContext = mock(BizContext.class);
        LendParams lendParams = mock(LendParams.class);

        Map<String, Object> facts = new HashMap<>();
        facts.put(BizFact.PROCESS_HANDLE_SOURCE.getCode(), "test-source");
        facts.put(BizFact.LEND_SUBMIT_TIMES.getCode(), "2");

        when(processContext.getFacts()).thenReturn(facts);
        when(bizContext.getLendParams()).thenReturn(lendParams);
        when(lendParams.getInnerSerial()).thenReturn("inner-serial");
        when(lendParams.getChannel()).thenReturn("channel");
        when(lendParams.getUid()).thenReturn("uid");
        when(lendParams.getBizSerial()).thenReturn("biz-serial");
        when(lendParams.getLoanLifeToken()).thenReturn("token");

        LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setStatus(LendOrderExtStatusEnum.INIT.name());
        when(lendOrderExtWrapMapper.queryExtByInnerSerial("inner-serial")).thenReturn(lendOrderExt);

        LendConfirmResp lendConfirmResp = new LendConfirmResp();
        lendConfirmResp.setOrderNo("order-123");
        when(lendTrackingService.trackingFunctionUpdateBizSerial(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(lendConfirmResp);

        when(creditQueryService.creditQuery(any(), any())).thenReturn(mock(QueryCreditResponse.class));

        // Act
        ProcessResult result = lendSubmitProcess006.process(processContext, bizContext);

        // Assert
        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.getProcessExecStatus().toString().contains("SUCCESS"));
    }

    @Test
    public void testProcess_WhenExceptionOccursAndReachMaxRetry_ShouldReturnSuccessProcessResult() throws Exception {
        // Arrange
        ProcessContext<BizContext> processContext = mock(ProcessContext.class);
        BizContext bizContext = mock(BizContext.class);
        LendParams lendParams = mock(LendParams.class);

        Map<String, Object> facts = new HashMap<>();
        facts.put(BizFact.PROCESS_HANDLE_SOURCE.getCode(), "test-source");
        facts.put(BizFact.LEND_SUBMIT_TIMES.getCode(), "5");

        when(processContext.getFacts()).thenReturn(facts);
        when(bizContext.getLendParams()).thenReturn(lendParams);
        when(lendParams.getInnerSerial()).thenReturn("inner-serial");
        when(lendParams.getChannel()).thenReturn("channel");
        when(lendParams.getUid()).thenReturn("uid");
        when(lendParams.getBizSerial()).thenReturn("biz-serial");
        when(lendParams.getLoanLifeToken()).thenReturn("token");

        LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setStatus(LendOrderExtStatusEnum.INIT.name());
        when(lendOrderExtWrapMapper.queryExtByInnerSerial("inner-serial")).thenReturn(lendOrderExt);

        doThrow(new RuntimeException("Test exception"))
                .when(lendTrackingService).trackingFunctionUpdateBizSerial(any(), any(), any(), anyString(), anyString(), anyString(), anyString());

        ChannelConfig channelConfig = mock(ChannelConfig.class);
        when(configsUtil.fetchChannelConfigGray("channel")).thenReturn(channelConfig);

        when(channelConfig.getLendConfig()).thenReturn(mock(cn.caijiajia.channelcore.entity.config.LendConfig.class));
        when(channelConfig.getLendConfig().getLendSubmitMaxTimes()).thenReturn(5);

        // Act
        ProcessResult result = lendSubmitProcess006.process(processContext, bizContext);

        // Assert
        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.getProcessExecStatus().toString().contains("SUCCESS"));
    }

    @Test
    public void testProcess_WhenExceptionOccursButNotReachMaxRetry_ShouldReturnCallbackProcessResult() throws Exception {
        // Arrange
        ProcessContext<BizContext> processContext = mock(ProcessContext.class);
        BizContext bizContext = mock(BizContext.class);
        LendParams lendParams = mock(LendParams.class);

        Map<String, Object> facts = new HashMap<>();
        facts.put(BizFact.PROCESS_HANDLE_SOURCE.getCode(), "test-source");
        facts.put(BizFact.LEND_SUBMIT_TIMES.getCode(), "3");

        when(processContext.getFacts()).thenReturn(facts);
        when(bizContext.getLendParams()).thenReturn(lendParams);
        when(lendParams.getInnerSerial()).thenReturn("inner-serial");
        when(lendParams.getChannel()).thenReturn("channel");
        when(lendParams.getUid()).thenReturn("uid");
        when(lendParams.getBizSerial()).thenReturn("biz-serial");
        when(lendParams.getLoanLifeToken()).thenReturn("token");

        LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setStatus(LendOrderExtStatusEnum.INIT.name());
        when(lendOrderExtWrapMapper.queryExtByInnerSerial("inner-serial")).thenReturn(lendOrderExt);

        doThrow(new RuntimeException("Test exception"))
                .when(lendTrackingService).trackingFunctionUpdateBizSerial(any(), any(), any(), anyString(), anyString(), anyString(), anyString());

        ChannelConfig channelConfig = mock(ChannelConfig.class);
        when(configsUtil.fetchChannelConfigGray("channel")).thenReturn(channelConfig);

        when(channelConfig.getLendConfig()).thenReturn(mock(cn.caijiajia.channelcore.entity.config.LendConfig.class));
        when(channelConfig.getLendConfig().getLendSubmitMaxTimes()).thenReturn(5);

        // Act
        ProcessResult result = lendSubmitProcess006.process(processContext, bizContext);

        // Assert
        Assertions.assertNotNull(result);
        Assertions.assertEquals("借款提交异常，稍后重试!", result.getMessage());
    }

}