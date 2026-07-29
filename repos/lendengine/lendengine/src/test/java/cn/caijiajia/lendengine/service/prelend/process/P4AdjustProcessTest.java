package cn.caijiajia.lendengine.service.prelend.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.lendengine.common.preloan.PreLoanProcessContext;
import cn.caijiajia.lendengine.common.preloan.PreLendExecutionReq;
import cn.caijiajia.riskbizcore.common.req.PreLendAdjustReq;
import cn.caijiajia.riskbizcore.feignclient.LimitBizcoreFeignClinet;
import com.google.common.util.concurrent.MoreExecutors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class P4AdjustProcessTest {

    @Mock
    private LimitBizcoreFeignClinet mockBizCoreFeignClient;

    @InjectMocks
    private P4AdjustProcess p4AdjustProcessUnderTest;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(p4AdjustProcessUnderTest, "threadPoolTaskExecutorForBizFlow",
                MoreExecutors.directExecutor());
    }

    @Test
    void testGetName() {
        assertThat(p4AdjustProcessUnderTest.getName()).isEqualTo("result");
    }

    @Test
    void testDealProcess() {
        // Setup
        final ProcessContext<PreLoanProcessContext> context = null;
        final ProcessResult expectedResult = ProcessResult.builder().processExecStatus(BizFlowStatus.INIT).message("message").isSaveProcessInfo(false).build();

        // Run the test
        final ProcessResult result = p4AdjustProcessUnderTest.dealProcess(context);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);

        // Confirm LimitBizcoreFeignClinet.preLendAdjust(...).
        final PreLendAdjustReq preLendAdjustReq = new PreLendAdjustReq();
        preLendAdjustReq.setSerialNo("loanLifeToken");
        preLendAdjustReq.setUid("uid");
        preLendAdjustReq.setAmount(0);
        preLendAdjustReq.setStage(0);
        preLendAdjustReq.setRepayWay("repaymentWayType");
        preLendAdjustReq.setChannel("channel");
        preLendAdjustReq.setExtendParams(new HashMap<>());
        verify(mockBizCoreFeignClient).preLendAdjust(preLendAdjustReq);
    }

    @Test
    void testBuildAdjustParam() {
        // Setup
        final PreLendExecutionReq req = PreLendExecutionReq.builder()
                .uid("uid")
                .bizType("bizType")
                .lendAmount(0)
                .stage(0)
                .loanLifeToken("loanLifeToken")
                .repaymentWayType("repaymentWayType")
                .build();
        final PreLendAdjustReq expectedResult = new PreLendAdjustReq();
        expectedResult.setSerialNo("loanLifeToken");
        expectedResult.setUid("uid");
        expectedResult.setAmount(0);
        expectedResult.setStage(0);
        expectedResult.setRepayWay("repaymentWayType");
        expectedResult.setChannel("channel");
        expectedResult.setExtendParams(new HashMap<>());

        // Run the test
        final PreLendAdjustReq result = p4AdjustProcessUnderTest.buildAdjustParam("uid", req,
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
    }
}
