package cn.caijiajia.channelcore.test.service.lend;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

import java.util.Date;
import java.util.List;

import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import com.google.common.collect.Lists;

import cn.caijiajia.channelcore.dal.mybatis.dao.LendTrailLogMapper;
import cn.caijiajia.channelcore.integration.http.feign.lendengine.LendengineDelegator;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeOutBo;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.impl.LendTrialServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.lendengine.common.bo.RepayPlanBo;
import cn.caijiajia.lendengine.common.resp.LendGetUserLendDataResp;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;

/**
 * <p>
 * </p>
 *
 * @author xun.wang
 * @since 2020-11-06 12:05:27
 */
@Ignore
public class LendTrialServiceTest extends PowerMockBaseTest {
    @InjectMocks
    private LendTrialServiceImpl lendTrialServiceImpl;

    @Mock
    private ILendBasicService iLendBasicService;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private LendengineDelegator lendengineDelegator;
    @Mock
    private LendTrailLogMapper lendTrailLogMapper;
    @Test
    public void lendTrial() throws Exception {
        LendGetUserLendDataResp lendGetUserLendDataResp=new LendGetUserLendDataResp();
        lendGetUserLendDataResp.setRespCode(200);
        when(iLendBasicService,"getUserLendData",any(),any()).thenReturn(lendGetUserLendDataResp);

        LendSchemeTrailResp trailResp=new LendSchemeTrailResp();
        trailResp.setRespCode(200);
        RepayPlanBo planBo=new RepayPlanBo();
        planBo.setRepayDate(new Date());
        List<RepayPlanBo> repayPlanBos= Lists.newArrayList(planBo);
        trailResp.setRepayPlans(repayPlanBos);
        trailResp.setTotalRepayAmount(10);
        trailResp.setTotalLendAmount(2);
        trailResp.setTotalLendAmount(2);
        when(lendengineDelegator,"trailLendScheme",any()).thenReturn(trailResp);

        LendTrialReq trialReq=new LendTrialReq();
        trialReq.setAmount(111);
        lendTrialServiceImpl.lendTrial(trialReq,new UserTradBusineTypeOutBo());
    }
}

