package cn.caijiajia.lendengine.service.job;

import cn.caijiajia.lendengine.common.bo.OrderInfoBo;
import cn.caijiajia.lendengine.common.preloan.LendOperationRecordBo;
import cn.caijiajia.lendengine.common.preloan.PreLendStatusCheckBo;
import cn.caijiajia.lendengine.common.req.QueryOrderInfoReq;
import cn.caijiajia.lendengine.common.resp.QueryOrderInfoResp;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.domain.PendingLendRequest;
import cn.caijiajia.lendengine.domain.PendingLendRequestExample;
import cn.caijiajia.lendengine.feignclient.LendViewFeignClient;
import cn.caijiajia.lendengine.ldmapper.PendingLendRequestMapper;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CheckPreLoanStatusJobTest {

    @Mock
    private Configs mockConfigs;
    @Mock
    private LendViewFeignClient mockLendViewFeignClient;
    @Mock
    private PendingLendRequestMapper mockPendingLendRequestMapper;
    @Mock
    private LendengineProducer mockLendengineProducer;

    @InjectMocks
    private CheckPreLoanStatusJob checkPreLoanStatusJobUnderTest;

    @Test
    void testExecute() {
        // Setup
        // Configure Configs.getPreLendStatusCheckConfig(...).
        final PreLendStatusCheckBo preLendStatusCheckBo = PreLendStatusCheckBo.builder()
                .limit("limit")
                .preLoanExpireDay(1)
                .noOrderNoEndCount(0)
                .noOrderNoStartCount(0)
                .build();
        when(mockConfigs.getPreLendStatusCheckConfig()).thenReturn(preLendStatusCheckBo);

        // Configure PendingLendRequestMapper.selectByExample(...).
        final PendingLendRequest pendingLendRequest = new PendingLendRequest();
        pendingLendRequest.setId(0);
        pendingLendRequest.setLendToken("lendToken");
        pendingLendRequest.setUid("uid");
        pendingLendRequest.setOrderNo("orderNo");
        pendingLendRequest.setStatus("status");
        final List<PendingLendRequest> pendingLendRequests = Arrays.asList(pendingLendRequest);
        when(mockPendingLendRequestMapper.selectByExample(any(PendingLendRequestExample.class)))
                .thenReturn(pendingLendRequests);

        // Configure LendViewFeignClient.orderInfoQuery(...).
        final QueryOrderInfoResp queryOrderInfoResp = QueryOrderInfoResp.builder()
                .orderInfoBos(Arrays.asList(OrderInfoBo.builder()
                        .lendStatus("lendStatus")
                        .lendType("lendType")
                        .parentBizSerial("parentBizSerial")
                        .build()))
                .build();
        when(mockLendViewFeignClient.orderInfoQuery(QueryOrderInfoReq.builder()
                .uid("uid")
                .build())).thenReturn(queryOrderInfoResp);

        // Run the test
        final JobResult result = checkPreLoanStatusJobUnderTest.execute("s");

        // Verify the results
        verify(mockPendingLendRequestMapper).updateByExampleSelective(any(PendingLendRequest.class),
                any(PendingLendRequestExample.class));
        verify(mockLendengineProducer).sendPreLoanProcessMsg(LendOperationRecordBo.builder()
                .loanLifeToken("lendToken")
                .reasonCode("reasonCode")
                .reasonDesc("reasonDesc")
                .build());
    }

    @Test
    void testExecute_PendingLendRequestMapperSelectByExampleReturnsNoItems() {
        // Setup
        // Configure Configs.getPreLendStatusCheckConfig(...).
        final PreLendStatusCheckBo preLendStatusCheckBo = PreLendStatusCheckBo.builder()
                .limit("limit")
                .preLoanExpireDay(1)
                .noOrderNoEndCount(0)
                .noOrderNoStartCount(0)
                .build();
        when(mockConfigs.getPreLendStatusCheckConfig()).thenReturn(preLendStatusCheckBo);

        when(mockPendingLendRequestMapper.selectByExample(any(PendingLendRequestExample.class)))
                .thenReturn(Collections.emptyList());

        // Run the test
        final JobResult result = checkPreLoanStatusJobUnderTest.execute("s");

        // Verify the results
        verify(mockPendingLendRequestMapper).updateByExampleSelective(any(PendingLendRequest.class),
                any(PendingLendRequestExample.class));
        verify(mockLendengineProducer).sendPreLoanProcessMsg(LendOperationRecordBo.builder()
                .loanLifeToken("lendToken")
                .reasonCode("reasonCode")
                .reasonDesc("reasonDesc")
                .build());
    }

    @Test
    void testExecute_LendViewFeignClientReturnsNull() {
        // Setup
        // Configure Configs.getPreLendStatusCheckConfig(...).
        final PreLendStatusCheckBo preLendStatusCheckBo = PreLendStatusCheckBo.builder()
                .limit("limit")
                .preLoanExpireDay(1)
                .noOrderNoEndCount(0)
                .noOrderNoStartCount(0)
                .build();
        when(mockConfigs.getPreLendStatusCheckConfig()).thenReturn(preLendStatusCheckBo);

        // Configure PendingLendRequestMapper.selectByExample(...).
        final PendingLendRequest pendingLendRequest = new PendingLendRequest();
        pendingLendRequest.setId(0);
        pendingLendRequest.setLendToken("lendToken");
        pendingLendRequest.setUid("uid");
        pendingLendRequest.setOrderNo("orderNo");
        pendingLendRequest.setStatus("status");
        final List<PendingLendRequest> pendingLendRequests = Arrays.asList(pendingLendRequest);
        when(mockPendingLendRequestMapper.selectByExample(any(PendingLendRequestExample.class)))
                .thenReturn(pendingLendRequests);

        when(mockLendViewFeignClient.orderInfoQuery(QueryOrderInfoReq.builder()
                .uid("uid")
                .build())).thenReturn(null);

        // Run the test
        final JobResult result = checkPreLoanStatusJobUnderTest.execute("s");

        // Verify the results
        verify(mockPendingLendRequestMapper).updateByExampleSelective(any(PendingLendRequest.class),
                any(PendingLendRequestExample.class));
        verify(mockLendengineProducer).sendPreLoanProcessMsg(LendOperationRecordBo.builder()
                .loanLifeToken("lendToken")
                .reasonCode("reasonCode")
                .reasonDesc("reasonDesc")
                .build());
    }
}
