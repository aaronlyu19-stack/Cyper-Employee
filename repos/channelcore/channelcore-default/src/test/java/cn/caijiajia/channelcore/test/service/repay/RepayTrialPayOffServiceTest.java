package cn.caijiajia.channelcore.test.service.repay;

import cn.caijiajia.channelcore.integration.http.feign.repayengine.RepayengineFeignClient;
import cn.caijiajia.channelcore.service.bo.repay.RepayTrialReq;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayTrialPayOffServiceImpl;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

/**
* <p>
* </p>
*
* @author xun.wang
* @since 2020-11-06 12:05:28
*/
@Ignore
public class RepayTrialPayOffServiceTest extends PowerMockBaseTest {
@InjectMocks
private RepayTrialPayOffServiceImpl repayTrialPayOffServiceImpl;

    @Mock
    private IRepayPlanService iRepayPlanService;
    @Mock
    private RepayengineFeignClient repayengineFeignClient;
    @Test
    public void repayTrial() throws Exception {
    repayTrialPayOffServiceImpl.repayTrial(new RepayTrialReq());
    }
    @Test
    public void repayMode() throws Exception {
    repayTrialPayOffServiceImpl.repayMode();
    }
}

