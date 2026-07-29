package cn.caijiajia.channelcore.openapi.service.ksqb;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.defaults.handle.repay.RepayPlanHandlerService;
import cn.caijiajia.channelcore.entity.config.*;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2024/5/16 18:12
 */
public class KsqbRepayPlanServiceTest {

    @InjectMocks
    private KsqbRepayPlanService ksqbRepayPlanService;
    @Mock
    private ConfigNotifyService configNotifyService;
    @Mock
    private RepayPlanHandlerService repayPlanHandlerService;
    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }
    @Test
    public void repayPlanNotify() {
        LendOrder lendOrder = new LendOrder();
        ChannelConfig channelConfig = new ChannelConfig();
        AccessConfig accessConfig = new AccessConfig();
        accessConfig.setAccessStrategy(true);
        channelConfig.setAccessConfig(accessConfig);
        CreditConfig creditConfig = new CreditConfig();
        channelConfig.setCreditConfig(creditConfig);
        LendConfig lendConfig = new LendConfig();
        channelConfig.setLendConfig(lendConfig);
        RepayConfig repayConfig = new RepayConfig();
        channelConfig.setRepayConfig(repayConfig);
        ksqbRepayPlanService.repayPlanNotify(lendOrder,channelConfig);
    }
}