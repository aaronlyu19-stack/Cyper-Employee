package cn.caijiajia.channelcore.test.service.repay;

import cn.caijiajia.channelcore.integration.http.feign.repayengine.RepayengineFeignClient;
import cn.caijiajia.channelcore.service.bo.repay.RepayTrialReq;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayTrialSingleServiceImpl;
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
public class RepayTrialSingleServiceTest extends PowerMockBaseTest {
@InjectMocks
private RepayTrialSingleServiceImpl repayTrialSingleServiceImpl;

    @Mock
    private IRepayPlanService iRepayPlanService;
    @Mock
    private RepayengineFeignClient repayengineFeignClient;
    @Test
    public void repayTrial() throws Exception {
    repayTrialSingleServiceImpl.repayTrial(new RepayTrialReq());
    }
    @Test
    public void repayMode() throws Exception {
    repayTrialSingleServiceImpl.repayMode();
    }
}

