package cn.caijiajia.channelcore.difference.defaults.bizflow.process.lend.submit;

import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.bizflow.client.api.NewBizFlowTask;
import cn.caijiajia.bizflow.common.api.BizFlowTask;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.user.impl.UserServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2024/12/23 16:44
 */
public class LendSubmitCheckProcess001Test {

    @InjectMocks
    private LendSubmitCheckProcess001 process;
    @Spy
    private LendTrackingService lendTrackingService;
    @Mock
    private TrackingProducer trackingProducer;
    @Mock
    private LoanLifeTokenWrapMapper loanLifeTokenWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private UserServiceImpl userService;
    @Mock
    private LendBasicServiceImpl lendBasicService;
    @Mock
    private RiskAccountService riskAccountService;
    @Mock
    private LoanDelegator loanDelegator;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        ReflectionTestUtils.setField(lendTrackingService, "trackingProducer", trackingProducer);
        ReflectionTestUtils.setField(lendTrackingService, "loanLifeTokenWrapMapper", loanLifeTokenWrapMapper);
        ReflectionTestUtils.setField(lendTrackingService, "configsUtil", configsUtil);

        Mockito.when(userService.queryByCuidAndChannel(Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    UserInfo userInfo = new UserInfo();
                    userInfo.setUid("11111");
                    return userInfo;
                });

        Mockito.when(lendBasicService.queryLendingOrdersByUid(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    return Lists.newArrayList();
                });

        Mockito.when(riskAccountService.queryRiskAccountBlockCodeList(Mockito.any()))
                .thenAnswer(invocationOnMock -> Lists.newArrayList());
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

        BizFlowTask bizFlowTask = new NewBizFlowTask();
        bizFlowTask.setRequestParam(bizContext);

        processContext.setBizFlowTask(bizFlowTask);

        UserInfo userInfo = new UserInfo();
        userInfo.setChannel("test");
        bizContext.setUserInfo(userInfo);

        LendSubmitRequest lendSubmitRequest = new LendSubmitRequest();

        lendSubmitRequest.setAmount(100000);

        bizContext.setLendSubmitRequest(lendSubmitRequest);

        process.process(processContext,bizContext);
    }
}