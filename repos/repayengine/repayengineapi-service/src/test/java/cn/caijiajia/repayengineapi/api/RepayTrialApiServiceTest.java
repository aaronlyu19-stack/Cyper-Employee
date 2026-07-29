package cn.caijiajia.repayengineapi.api;

import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.repayengine.common.api.req.RepayTrialApiReq;
import cn.caijiajia.repayengine.common.api.resp.RepayTrialApiResp;
import cn.caijiajia.repayengineapi.integration.LoanCoreClientService;
import cn.caijiajia.repayengineapi.integration.bo.PlanComponentInfo;
import cn.caijiajia.repayengineapi.integration.bo.RepayTrialReqBo;
import cn.caijiajia.repayengineapi.integration.bo.RepayTrialRespBo;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;


@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RepayTrialApiServiceTest {
    @InjectMocks
    private RepayTrialApiService repayTrialApiService;
    @Mock
    private LoanCoreClientService loanCoreClientService;

    @Test
    public void testRepayTrial() {
        // Setup
        final RepayTrialApiReq repayTrialApiReq = new RepayTrialApiReq("bizSerial", "uid", Arrays.asList(new RepayTrialApiReq.TrialOrder("orderNo", Arrays.asList("value"))), "inputAmount", 0, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        // Configure LoanCoreClientService.repayTrial(...).
        final List<RepayTrialRespBo> repayTrialRespBoList = Arrays.asList(new RepayTrialRespBo("stageOrderNo", "jointLoan", 0, Arrays.asList(new RepayTrialRespBo.StagePlanTrialResult("stageOrderNo", "stagePlanNo", 0, 0, Arrays.asList(new PlanComponentInfo(TermComponentType.PRINCIPAL, 0, 0)), "repayScene", "rechargeType")), Arrays.asList(new RepayTrialRespBo.SubOrderResult("subOrderNo", "subAssetId", 0, 0, 0, 0, 0, 0))));
        when(loanCoreClientService.repayTrial(any(RepayTrialReqBo.class))).thenReturn(repayTrialRespBoList);

        // Run the test
        final RepayTrialApiResp result = repayTrialApiService.repayTrial(repayTrialApiReq);

    }
}