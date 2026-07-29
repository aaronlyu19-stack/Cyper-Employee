package cn.caijiajia.channelcore.difference.defaults.bizflow.process.lend.submit;

import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.bizflow.client.api.NewBizFlowTask;
import cn.caijiajia.bizflow.common.api.BizFlowTask;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
import cn.caijiajia.channelcore.service.bo.lend.LendRouteOutBo;
import cn.caijiajia.channelcore.service.common.lend.impl.LendSubmitServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2024/12/23 18:01
 */
public class LendSubmitInitProcess004Test {

    @InjectMocks
    private LendSubmitInitProcess004 process;

    @Spy
    private LendTrackingService lendTrackingService;
    @Mock
    private TrackingProducer trackingProducer;
    @Mock
    private LoanLifeTokenWrapMapper loanLifeTokenWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private LendSubmitServiceImpl lendSubmitServiceImpl;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        ReflectionTestUtils.setField(lendTrackingService, "trackingProducer", trackingProducer);
        ReflectionTestUtils.setField(lendTrackingService, "loanLifeTokenWrapMapper", loanLifeTokenWrapMapper);
        ReflectionTestUtils.setField(lendTrackingService, "configsUtil", configsUtil);

        Mockito.doNothing().when(lendSubmitServiceImpl).lendSubmitV2(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any());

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

        LendSubmitRequest lendSubmitRequest = new LendSubmitRequest();
        lendSubmitRequest.setAmount(100000);
        bizContext.setLendSubmitRequest(lendSubmitRequest);

        bizContext.setLendRouteOutBo(new LendRouteOutBo());

        ProcessResult result = process.process(processContext, bizContext);
    }
}