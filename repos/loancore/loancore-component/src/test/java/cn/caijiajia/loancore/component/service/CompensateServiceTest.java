package cn.caijiajia.loancore.component.service;

import cn.caijiajia.loancore.common.resp.JointRepayIncomeLoanDetail;
import cn.caijiajia.loancore.common.resp.RepayIncomeLoanDetail;
import cn.caijiajia.loancore.common.type.CompensateStatus;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.TermStatus;
import cn.caijiajia.loancore.component.bo.common.CompensateMsgBo;
import cn.caijiajia.loancore.component.bo.common.SubCompensateMsgBO;
import cn.caijiajia.loancore.component.bo.compensate.CompensateIncomeBO;
import cn.caijiajia.loancore.component.bo.cutday.CompensateBO;
import cn.caijiajia.loancore.component.bo.cutday.CompensateConfig;
import cn.caijiajia.loancore.component.gateway.MqClient;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.service.cutday.CompensateService;
import cn.caijiajia.loancore.component.service.cutday.ShiftOverDueStageService;
import cn.caijiajia.loancore.component.service.deduct.DeductService;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.component.service.repay.RepayService;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.repository.DailyRepositoryProxy;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;


/**
 * desc:
 *
 * @author 1+7
 * @date 2025/9/8 6:54 PM
 */

@RunWith(MockitoJUnitRunner.class)
public class CompensateServiceTest {

    @InjectMocks
    private CompensateService compensateService;

    @Mock
    private RepayService repayService;

    @Mock
    private DeductService deductService;

    @Mock
    private ShiftOverDueStageService shiftOverDueStageService;

    @Mock
    private LoanQueryService loanQueryService;

    @Mock
    private TermQueryService termQueryService;

    @Mock
    private LedgerManager ledgerManager;

    @Mock
    private DailyRepositoryProxy dailyRepositoryProxy;

    @Mock
    private MqClient mqClient;

    @Before
    public void setUp() {
        compensateService.setSpringApplicationName("test-app");
    }

    /**
     * TC001: TermDO为空，应直接返回不执行任何操作
     */
    @Test
    public void testCompensate_WhenTermDOIsNull_ShouldReturnDirectly() {
        // Given
        CompensateIncomeBO compensateBO = new CompensateIncomeBO();
        compensateBO.setTermDO(null);

        // When
        compensateService.compensate(compensateBO);

        // Then
        // 验证没有调用任何服务方法
        verifyZeroInteractions(deductService, repayService, shiftOverDueStageService, mqClient);
    }

    /**
     * TC002: TermDO不为空但已代偿(Y)，应直接返回不执行任何操作
     */
    @Test
    public void testCompensate_WhenTermDOIsCompensated_ShouldReturnDirectly() {
        // Given
        CompensateIncomeBO compensateBO = new CompensateIncomeBO();
        TermDO termDO = new TermDO();
        termDO.setCompensated(CompensateStatus.Y);
        compensateBO.setTermDO(termDO);

        // When
        compensateService.compensate(compensateBO);

        // Then
        // 验证没有调用任何服务方法
        verifyZeroInteractions(deductService, repayService, shiftOverDueStageService, mqClient);
    }

    /**
     * TC005: 没有子借据信息，构建基本代偿消息并发送
     */
    @Test
    public void testCompensateMessage_WhenNoSubLoanDetails_ShouldBuildBasicMessage() {
        // Givens
        String serialNo = "testSerialNo";
        LoanDO loanDO = new LoanDO();
        loanDO.setUid("1L");
        loanDO.setProductCd("PRODUCT001");
        loanDO.setChannel("CHANNEL001");
        loanDO.setAssetId("ASSET001");
        loanDO.setBillNo("BILL001");
        loanDO.setIsJointLoan(Indicator.N);

        Map<String, List<RepayIncomeLoanDetail>> repayIncomeLoanMap = new HashMap<>();
        RepayIncomeLoanDetail detail = buildRepayIncomeLoanDetail();
        detail.setBillNo("BILL001");
        repayIncomeLoanMap.put("key", Lists.newArrayList(detail));

        // When
        compensateService.compensateMessage(serialNo, loanDO, repayIncomeLoanMap);

        // Then
        // 验证消息客户端被调用了一次，并且参数正确
        ArgumentCaptor<CompensateMsgBo> messageCaptor = ArgumentCaptor.forClass(CompensateMsgBo.class);
        verify(mqClient, times(1)).sendMq(anyString(), messageCaptor.capture());

        CompensateMsgBo capturedMessage = messageCaptor.getValue();
        assertEquals("1L", capturedMessage.getUid());
        assertEquals("PRODUCT001", capturedMessage.getProductCd());
        assertEquals("CHANNEL001", capturedMessage.getChannel());
        assertEquals("ASSET001", capturedMessage.getAssetId());
        assertEquals("BILL001", capturedMessage.getBillNo());
        assertEquals(Indicator.N, capturedMessage.getIsJointLoan());
        assertNull(capturedMessage.getSubCompensateMsgBOList());
    }

    /**
     * TC006: 有子借据信息，构建包含子代偿消息的完整消息并发送
     */
    @Test
    public void testCompensateMessage_WhenHasSubLoanDetails_ShouldBuildCompleteMessage() {
        // Given
        String serialNo = "testSerialNo";
        LoanDO loanDO = new LoanDO();
        loanDO.setUid("1L");
        loanDO.setProductCd("PRODUCT001");
        loanDO.setChannel("CHANNEL001");
        loanDO.setAssetId("ASSET001");
        loanDO.setBillNo("BILL001");
        loanDO.setIsJointLoan(Indicator.Y);

        Map<String, List<RepayIncomeLoanDetail>> repayIncomeLoanMap = new HashMap<>();
        RepayIncomeLoanDetail detail = buildRepayIncomeLoanDetail();
        detail.setBillNo("BILL001");

        // 添加子借据详情
        List<JointRepayIncomeLoanDetail> subDetails = Lists.newArrayList();
        JointRepayIncomeLoanDetail subDetail = new JointRepayIncomeLoanDetail();
        subDetail.setSubBillNo("SUB_BILL001");
        subDetail.setSubAssetId("SUB_ASSET001");
        subDetail.setRepayPrincipal(1000);
        subDetail.setBackup(Indicator.Y);
        subDetails.add(subDetail);
        detail.setJointRepayIncomeLoanDetails(subDetails);

        repayIncomeLoanMap.put("key", Lists.newArrayList(detail));

        // When
        compensateService.compensateMessage(serialNo, loanDO, repayIncomeLoanMap);

        // Then
        // 验证消息客户端被调用了一次，并且参数正确
        ArgumentCaptor<CompensateMsgBo> messageCaptor = ArgumentCaptor.forClass(CompensateMsgBo.class);
        verify(mqClient, times(1)).sendMq(anyString(), messageCaptor.capture());

        CompensateMsgBo capturedMessage = messageCaptor.getValue();
        assertEquals("1L", capturedMessage.getUid());
        assertEquals("PRODUCT001", capturedMessage.getProductCd());
        assertEquals("CHANNEL001", capturedMessage.getChannel());
        assertEquals("ASSET001", capturedMessage.getAssetId());
        assertEquals("BILL001", capturedMessage.getBillNo());
        assertEquals(Indicator.Y, capturedMessage.getIsJointLoan());
        assertNotNull(capturedMessage.getSubCompensateMsgBOList());
        assertEquals(1, capturedMessage.getSubCompensateMsgBOList().size());

        SubCompensateMsgBO subMsg = capturedMessage.getSubCompensateMsgBOList().get(0);
        assertEquals("SUB_BILL001", subMsg.getSubBillNo());
        assertEquals("SUB_ASSET001", subMsg.getSubAssetId());
        assertEquals(Integer.valueOf(1000), subMsg.getCompensatePrincipal());
        assertEquals(Indicator.Y, subMsg.getBackup());
    }

    /**
     * TC007: 配置不支持代偿，不应打任何标记
     */
    @Test
    public void testPrepareCompensate_WhenNotSupportCompensate_ShouldNotMarkAnyTerm() {
        // Given
        CompensateBO compensateBO = new CompensateBO();
        CompensateConfig config = new CompensateConfig();
        config.setSupportCompensate(Indicator.N);
        compensateBO.setCompensateConfig(config);

        TermDO termDO = new TermDO();
        termDO.setTermStatus(TermStatus.S);
        termDO.setCompensated(CompensateStatus.N);
        termDO.setOverdueDays(30);
        termDO.setPmtDueDate(LocalDate.now().minusDays(30));
        compensateBO.setTermDOList(Lists.newArrayList(termDO));

        // When
        compensateService.prepareCompensate(compensateBO);

        // Then
        // 验证期供状态未改变
        assertEquals(CompensateStatus.N, termDO.getCompensated());
    }

    /**
     * TC008: 配置支持代偿但无满足条件的期供，不应打任何标记
     */
    @Test
    public void testPrepareCompensate_WhenNoQualifiedTerms_ShouldNotMarkAnyTerm() {
        // Given
        CompensateBO compensateBO = new CompensateBO();
        CompensateConfig config = new CompensateConfig();
        config.setSupportCompensate(Indicator.Y);
        config.setCompensateDays(30);
        compensateBO.setCompensateConfig(config);
        compensateBO.setBizDate(LocalDate.now());

        TermDO termDO = new TermDO();
        termDO.setTermStatus(TermStatus.S);
        termDO.setCompensated(CompensateStatus.N);
        termDO.setOverdueDays(20); // 小于配置的30天
        termDO.setPmtDueDate(LocalDate.now().minusDays(20));
        compensateBO.setTermDOList(Lists.newArrayList(termDO));

        // When
        compensateService.prepareCompensate(compensateBO);

        // Then
        // 验证期供状态未改变
        assertEquals(CompensateStatus.N, termDO.getCompensated());
    }

    /**
     * TC009: 配置支持代偿且有满足条件的期供，应打预代偿标记
     */
    @Test
    public void testPrepareCompensate_WhenHasQualifiedTerms_ShouldMarkPreCompensate() {
        // Given
        CompensateBO compensateBO = new CompensateBO();
        CompensateConfig config = new CompensateConfig();
        config.setSupportCompensate(Indicator.Y);
        config.setCompensateDays(30);
        compensateBO.setCompensateConfig(config);
        compensateBO.setBizDate(LocalDate.now());

        TermDO termDO = new TermDO();
        termDO.setTermStatus(TermStatus.U);
        termDO.setCompensated(CompensateStatus.N);
        termDO.setOverdueDays(35); // 大于配置的30天
        termDO.setPmtDueDate(LocalDate.now().minusDays(35));
        compensateBO.setTermDOList(Lists.newArrayList(termDO));
        LoanDO loanDO = new LoanDO();
        compensateBO.setLoanDO(loanDO);

        // When
        compensateService.prepareCompensate(compensateBO);

        // Then
        // 验证期供被打上了预代偿标记
        assertEquals(CompensateStatus.P, termDO.getCompensated());
    }

    // Helper methods

    private CompensateIncomeBO buildBaseCompensateIncomeBO(boolean isJointLoan) {
        CompensateIncomeBO compensateBO = new CompensateIncomeBO();
        compensateBO.setBizDate(LocalDate.now());

        LoanDO loanDO = new LoanDO();
        loanDO.setUid("1L");
        loanDO.setBillNo("testBillNo");
        loanDO.setGuarPartnerCd("GUAR_PARTNER");
        loanDO.setIsJointLoan(isJointLoan ? Indicator.Y : Indicator.N);
        compensateBO.setLoanDO(loanDO);

        TermDO termDO = new TermDO();
        termDO.setCompensated(CompensateStatus.P);
        termDO.setTermNo(1);
        termDO.setTermId("1L");
        compensateBO.setTermDO(termDO);

        compensateBO.setLoanCodeConfigMap(new HashMap<>());

        return compensateBO;
    }

    private RepayIncomeLoanDetail buildRepayIncomeLoanDetail() {
        RepayIncomeLoanDetail detail = new RepayIncomeLoanDetail();
        detail.setRepayPrincipal(10000);
        return detail;
    }

}
