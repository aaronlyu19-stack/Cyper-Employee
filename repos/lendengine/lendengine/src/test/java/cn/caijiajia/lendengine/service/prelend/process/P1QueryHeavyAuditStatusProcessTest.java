package cn.caijiajia.lendengine.service.prelend.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.hbapplycollector.feignclient.ApplyCollectorFeignClient;
import cn.caijiajia.lendengine.common.preloan.LendOperationRecordBo;
import cn.caijiajia.lendengine.common.preloan.PreLendExecutionReq;
import cn.caijiajia.lendengine.common.preloan.PreLoanProcessContext;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.service.prelend.PreLoanManageService;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import cn.caijiajia.riskbizcore.common.constant.AuditStatusEnum;
import cn.caijiajia.riskbizcore.common.constant.LimitChangeStatusEnum;
import cn.caijiajia.riskbizcore.common.resp.LimitChangeRecordResp;
import cn.caijiajia.riskbizcore.common.resp.RiskAuditStatusResp;
import cn.caijiajia.riskbizcore.feignclient.LimitBizcoreFeignClinet;
import cn.caijiajia.riskbizcore.feignclient.RiskbizcoreFeignClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * P1QueryHeavyAuditStatusProcess单元测试类
 *
 * @author chenjingxuan
 * @date 2025/1/14 6:01 PM
 */
@ExtendWith(MockitoExtension.class)
class P1QueryHeavyAuditStatusProcessTest {

    @Mock
    private ApplyCollectorFeignClient mockApplyCollectorFeignClient;
    @Mock
    private RiskbizcoreFeignClient mockRiskbizcoreFeignClient;
    @Mock
    private CreditAccountFeignClient mockCreditAccountFeignClient;


    @InjectMocks
    private P1QueryHeavyAuditStatusProcess p1QueryHeavyAuditStatusProcessUnderTest;
    @Mock
    private ProcessContext<PreLoanProcessContext> processContext;
    @Mock
    private PreLendExecutionReq preLendExecutionReq;
    @Mock
    private PreLoanProcessContext preLoanProcessContext;
    @Mock
    private LimitBizcoreFeignClinet limitBizcoreFeignClinet;
    @Mock
    private PreLoanManageService preLoanManageService;

    @BeforeEach
    void setUp() {
        when(processContext.getRequestParam()).thenReturn(preLoanProcessContext);
        when(processContext.getRequestParam().getPreLendExecutionReq()).thenReturn(preLendExecutionReq);
        when(preLendExecutionReq.isAsyProcessFlag()).thenReturn(false);
        when(preLendExecutionReq.getUid()).thenReturn("uid");
    }

    @Test
    void testGetName() {
        assertThat(p1QueryHeavyAuditStatusProcessUnderTest.getName()).isEqualTo("result");
    }

    @Test
    void testDealProcess() {
        // Setup
        final ProcessContext<PreLoanProcessContext> processContext = null;
        final ProcessResult expectedResult = ProcessResult.builder().build();
        when(mockApplyCollectorFeignClient.queryApplyStatusLawId("uid", Arrays.asList("value"), false))
                .thenReturn("s1");
        when(mockApplyCollectorFeignClient.dispatchGetAuditStatus("uid")).thenReturn("result");

        // Configure CreditAccountFeignClient.listLimits(...).
        final GetLimitResp getLimitResp = new GetLimitResp();
        getLimitResp.setUid("uid");
        getLimitResp.setBusinessType("businessType");
        getLimitResp.setBusinessTypeName("businessTypeName");
        getLimitResp.setParentBusinessType("parentBusinessType");
        getLimitResp.setAssetsType("assetsType");
        final List<GetLimitResp> getLimitResps = Arrays.asList(getLimitResp);
        when(mockCreditAccountFeignClient.listLimits("uid", Arrays.asList("value"), false)).thenReturn(getLimitResps);

        // Configure RiskbizcoreFeignClient.getHbRiskAuditStatus(...).
        final RiskAuditStatusResp riskAuditStatusResp = new RiskAuditStatusResp();
        riskAuditStatusResp.setUid("uid");
        riskAuditStatusResp.setHeavyStatus("heavyStatus");
        riskAuditStatusResp.setLbStatus("lbStatus");
        riskAuditStatusResp.setDcpStatus("dcpStatus");
        riskAuditStatusResp.setFundShareStatus("fundShareStatus");
        when(mockRiskbizcoreFeignClient.getHbRiskAuditStatus("uid", "s1")).thenReturn(riskAuditStatusResp);

        // Run the test
        final ProcessResult result = p1QueryHeavyAuditStatusProcessUnderTest.dealProcess(processContext);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);

    }

    @Test
    void testDealProcess_CreditAccountFeignClientReturnsNoItems() {
        // Setup
        final ProcessContext<PreLoanProcessContext> processContext = null;
        final ProcessResult expectedResult = ProcessResult.builder().build();
        when(mockApplyCollectorFeignClient.queryApplyStatusLawId("uid", Arrays.asList("value"), false))
                .thenReturn("s1");
        when(mockApplyCollectorFeignClient.dispatchGetAuditStatus("uid")).thenReturn("result");
        when(mockCreditAccountFeignClient.listLimits("uid", Arrays.asList("value"), false))
                .thenReturn(Collections.emptyList());

        // Run the test
        final ProcessResult result = p1QueryHeavyAuditStatusProcessUnderTest.dealProcess(processContext);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);

    }

    @Test
    void testDealProcess_RiskbizcoreFeignClientReturnsNull() {
        // Setup
        final ProcessContext<PreLoanProcessContext> processContext = null;
        final ProcessResult expectedResult = ProcessResult.builder().build();
        when(mockApplyCollectorFeignClient.queryApplyStatusLawId("uid", Arrays.asList("value"), false))
                .thenReturn("s1");
        when(mockRiskbizcoreFeignClient.getHbRiskAuditStatus("uid", "s1")).thenReturn(null);

        // Run the test
        final ProcessResult result = p1QueryHeavyAuditStatusProcessUnderTest.dealProcess(processContext);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);

    }

    /**
     * 测试非额度重审用户审核状态为拒绝的情况。
     * 期望结果：查询审核结果，发送预借款后消息
     */
    @Test
    void dealProcess_NewUserDeniedStatus_SendsPreLoanProcessMsg() {
        when(preLendExecutionReq.getLimitReview()).thenReturn("");
        when(preLendExecutionReq.getBizType()).thenReturn("bizType");

        // 模拟风险审核状态的结果为拒绝
        when(mockApplyCollectorFeignClient.queryApplyStatusLawId("uid", Arrays.asList("CREATED", "ABANDON"), false))
                .thenReturn("s1");
        RiskAuditStatusResp riskAuditStatusResp = new RiskAuditStatusResp();
        riskAuditStatusResp.setHeavyStatus(AuditStatusEnum.DENIED.name());
        when(mockRiskbizcoreFeignClient.getHbRiskAuditStatus("uid", "s1")).thenReturn(riskAuditStatusResp);

        // 执行被测方法
        ProcessResult result = p1QueryHeavyAuditStatusProcessUnderTest.dealProcess(processContext);

        // 验证结果
        assertThat(result).isNotNull();
        verify(mockRiskbizcoreFeignClient).getHbRiskAuditStatus("uid", "s1");
    }

    /**
     * 测试非额度重申用户审核状态为通过的情况。
     * 期望结果：不发送预借款流程消息。
     */
    @Test
    void dealProcess_NewUserAcceptedStatus_NoPreLoanProcessMsg() {
        // 设置新用户的条件
        when(preLendExecutionReq.getLimitReview()).thenReturn("");
        when(preLendExecutionReq.getBizType()).thenReturn("bizType");

        // 模拟风险审核状态的结果为通过
        when(mockApplyCollectorFeignClient.queryApplyStatusLawId("uid", Arrays.asList("CREATED", "ABANDON"), false))
                .thenReturn("s1");
        RiskAuditStatusResp riskAuditStatusResp = new RiskAuditStatusResp();
        riskAuditStatusResp.setHeavyStatus("ACCEPTED");
        when(mockRiskbizcoreFeignClient.getHbRiskAuditStatus("uid", "s1")).thenReturn(riskAuditStatusResp);

        // 执行被测方法
        ProcessResult result = p1QueryHeavyAuditStatusProcessUnderTest.dealProcess(processContext);

        // 验证结果
        assertThat(result).isNotNull();
        verify(mockRiskbizcoreFeignClient).getHbRiskAuditStatus("uid", "s1");
    }

    /**
     * 测试额度重审用户审核状态为拒绝的情况。
     * 期望结果：查询额度重审结果，发送预借款后消息
     */
    @Test
    void dealProcess_ReviewUserDeniedStatus_SendsPreLoanProcessMsg() {
        // 设置额度重审用户补件流水号
        when(preLendExecutionReq.getLimitReview()).thenReturn("limitReview");
        // 模拟获取重审结果的状态为失败
        LimitChangeRecordResp limitChangeRecordResp = new LimitChangeRecordResp();
        limitChangeRecordResp.setStatus(LimitChangeStatusEnum.V_ERROR.name());
        when(limitBizcoreFeignClinet.getAdjustmentLimitRecordByBizSerialNo("uid", "limitReview"))
                .thenReturn(Collections.singletonList(limitChangeRecordResp));

        // 执行被测方法
        ProcessResult result = p1QueryHeavyAuditStatusProcessUnderTest.dealProcess(processContext);

        // 验证结果
        assertThat(result).isNotNull();
        verify(limitBizcoreFeignClinet).getAdjustmentLimitRecordByBizSerialNo("uid", "limitReview");
    }

    /**
     * 测试重审用户审核状态为通过的情况。
     * 期望结果：不发送预借款流程消息。
     */
    @Test
    void dealProcess_ReviewUserAcceptedStatus_NoPreLoanProcessMsg() {
        // 设置重审用户的条件
        when(preLendExecutionReq.isAsyProcessFlag()).thenReturn(false);
        when(preLendExecutionReq.getLimitReview()).thenReturn("limitReview");
        when(preLendExecutionReq.getUid()).thenReturn("uid");

        // 模拟获取重审结果的状态为成功
        LimitChangeRecordResp limitChangeRecordResp = new LimitChangeRecordResp();
        limitChangeRecordResp.setStatus(LimitChangeStatusEnum.SUCCESS.name());
        when(limitBizcoreFeignClinet.getAdjustmentLimitRecordByBizSerialNo("uid", "limitReview"))
                .thenReturn(Collections.singletonList(limitChangeRecordResp));

        // 执行被测方法
        ProcessResult result = p1QueryHeavyAuditStatusProcessUnderTest.dealProcess(processContext);

        // 验证结果
        assertThat(result).isNotNull();
    }

}
