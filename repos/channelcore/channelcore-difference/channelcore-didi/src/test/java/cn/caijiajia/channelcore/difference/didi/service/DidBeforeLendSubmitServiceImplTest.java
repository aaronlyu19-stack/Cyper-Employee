package cn.caijiajia.channelcore.difference.didi.service;

import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.lend.DidiLendSubmitRequest;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
import cn.caijiajia.channelcore.service.common.delegator.CreditcoreDelegator;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * @author wuxiaoxing
 * @date 2024/12/23 14:56
 */
public class DidBeforeLendSubmitServiceImplTest {

    @InjectMocks
    private DidBeforeLendSubmitServiceImpl service;

    @Spy
    private LendTrackingService lendTrackingService;
    @Mock
    private TrackingProducer trackingProducer;
    @Mock
    private LoanLifeTokenWrapMapper loanLifeTokenWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private CreditcoreDelegator creditcoreDelegator;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        ReflectionTestUtils.setField(lendTrackingService, "trackingProducer", trackingProducer);
        ReflectionTestUtils.setField(lendTrackingService, "loanLifeTokenWrapMapper", loanLifeTokenWrapMapper);
        ReflectionTestUtils.setField(lendTrackingService, "configsUtil", configsUtil);

        Mockito.when(configsUtil.getChannelParam(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("stageList","[3,6,12]");
                    return jsonObject;
                });
    }

    @Test
    public void beforeLendSubmit() {
        LendParams lendParams = new LendParams();
        DidiLendSubmitRequest didiLendSubmitRequest = new DidiLendSubmitRequest();
        DidiLendSubmitRequest.WithdrawContactInfo withdrawContactInfo = DidiLendSubmitRequest.WithdrawContactInfo.builder()
                .city("安徽省合肥市庐阳区天一路")
                .education(1)
                .maritalStatus("10")
                .build();
        didiLendSubmitRequest.setWithdrawContactInfo(JSON.toJSONString(withdrawContactInfo));

        lendParams.setOriginRequest(JSON.toJSONString(didiLendSubmitRequest));
        service.beforeLendSubmit(lendParams);
    }
}