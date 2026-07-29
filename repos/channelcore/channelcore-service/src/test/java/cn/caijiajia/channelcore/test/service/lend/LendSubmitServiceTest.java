package cn.caijiajia.channelcore.test.service.lend;

import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LoanLifeTokenWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.integration.http.feign.lendengine.LendengineDelegator;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.trigger.DistributedPipelineServiceImpl;
import cn.caijiajia.channelcore.service.bo.account.AccountsResp;
import cn.caijiajia.channelcore.service.bo.lend.LendRouteOutBo;
import cn.caijiajia.channelcore.service.bo.lend.LendSubmitInBo;
import cn.caijiajia.channelcore.service.common.account.impl.AccountServiceImpl;
import cn.caijiajia.channelcore.service.common.card.impl.CardBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.lend.impl.LendSubmitServiceImpl;
import cn.caijiajia.channelcore.service.common.user.impl.UserServiceImpl;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.lendengine.common.bo.UserCardBo;
import cn.caijiajia.lendengine.common.resp.LendConfirmResp;
import cn.caijiajia.lendengine.common.resp.LendSubmitResp;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <p>
 * </p>
 *
 * @author xun.wang
 * @since 2020-11-06 12:05:27
 */
public class LendSubmitServiceTest {
    @InjectMocks
    private LendSubmitServiceImpl lendSubmitServiceImpl;

    @Mock
    private LendBasicServiceImpl iLendBasicService;
    @Mock
    private AccountServiceImpl iAccountService;
    @Mock
    private UserServiceImpl iUserService;
    @Mock
    private CardBasicServiceImpl iCardBasicService;
    @Mock
    private LoanDelegator loanDelegator;
    @Mock
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Mock
    private Configs configs;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private LendengineDelegator lendengineDelegator;

    @Spy
    private LendTrackingService lendTrackingService;
    @Mock
    private TrackingProducer trackingProducer;
    @Mock
    private LoanLifeTokenWrapMapper loanLifeTokenWrapMapper;

    @Mock
    private DistributedPipelineServiceImpl distributedPipelineService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        ReflectionTestUtils.setField(lendTrackingService, "trackingProducer", trackingProducer);
        ReflectionTestUtils.setField(lendTrackingService, "loanLifeTokenWrapMapper", loanLifeTokenWrapMapper);
        ReflectionTestUtils.setField(lendTrackingService, "configsUtil", configsUtil);
    }

    @Test
    public void lendSubmit() throws Exception {
        AccountsResp accountsResp = new AccountsResp();
        accountsResp.setAvailableLimit(10000);
        when(iAccountService, "getAccount", any(), any()).thenReturn(accountsResp);
        Map map = new HashMap<String, String>();
        map.put("HELLO", "");
        when(configs, "getChannelParams").thenReturn(map);
        when(iUserService, "queryByUidAndChannel", any(), any()).thenReturn(new UserInfo());

        CardWrapper cardWrapper = new CardWrapper();
        cardWrapper.setCard(new CardVo());
        Mockito.when(iCardBasicService.getCardByCardNo(Mockito.any(),Mockito.any()))
                .thenReturn(cardWrapper);

        LendSubmitInBo submitReq = new LendSubmitInBo();
        submitReq.setPrincipal(1111);
        submitReq.setChannel("HELLO");
        submitReq.setStage(3);
        LendSubmitResp lendSubmitResp = new LendSubmitResp();
        lendSubmitResp.setRespCode(200);
        UserCardBo userCardBo = new UserCardBo();
        lendSubmitResp.setLendCard(userCardBo);
        when(lendengineDelegator, "submitLend", any()).thenReturn(lendSubmitResp);

        LendConfirmResp lendConfirmResp = new LendConfirmResp();
        lendConfirmResp.setRespCode(200);
        when(lendengineDelegator, "confirmLend", any()).thenReturn(lendConfirmResp);
        lendSubmitServiceImpl.lendSubmit(submitReq, new LendRouteOutBo(), new BindCard());
    }

}

