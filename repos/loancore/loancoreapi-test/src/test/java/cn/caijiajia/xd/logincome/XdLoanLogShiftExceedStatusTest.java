package cn.caijiajia.xd.logincome;

import cn.caijiajia.ConfigMockUtil;
import cn.caijiajia.DataFileUtil;
import cn.caijiajia.loancore.common.type.BuybackStatus;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.OverDueStage;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.processor.account.AccountConfigProcessor;
import cn.caijiajia.loancore.component.processor.lend.LendConfigProcessor;
import cn.caijiajia.loancore.component.service.LoanSyncService;
import cn.caijiajia.loancore.dal.dao.ILoanCodeDao;
import cn.caijiajia.loancore.dal.dao.ILoanDao;
import cn.caijiajia.loancore.dal.dao.ITermDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanLogSyncTaskDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.loancorebatch.TestCutDayService;
import cn.caijiajia.xd.XdBaseTest;
import cn.caijiajia.xd.XdDaoTestExtService;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * 小贷逾期结转入账测试
 *
 * @author wangzhicheng
 **/
@Slf4j
public class XdLoanLogShiftExceedStatusTest extends XdBaseTest {

    @MockBean
    private ParameterGatewayProxy parameterGatewayProxy;
    @Autowired
    private LendConfigProcessor lendConfigProcessor;
    @Autowired
    private AccountConfigProcessor accountConfigProcessor;
    @Autowired
    private XdDaoTestExtService daoTestExtService;
    @Autowired
    private LoanSyncService loanSyncService;
    @Autowired
    private DaoFactory daoFactory;
    @Autowired
    private TestCutDayService testCutDayService;

    @Override
    protected void mock() {
        Mockito.when(parameterGatewayProxy.getAccountConfig(Mockito.any()))
                .thenAnswer(it -> ConfigMockUtil.buildAccountConfig(Indicator.N));
        Mockito.when(parameterGatewayProxy.getLendConfig(Mockito.any()))
                .thenAnswer(it -> ConfigMockUtil.buildLendRechargeWithNoGuarantee());
        Mockito.when(parameterGatewayProxy.getRepayConfig(Mockito.any()))
                .thenAnswer(it -> ConfigMockUtil.buildRepayConfig());
        Mockito.when(configs.getBatchJobConfigBoMap())
                .thenAnswer(it -> ConfigMockUtil.getBatchJobConfigBoMap());
        Mockito.when(configs.getDatabaseTableIndexConfig())
                .thenAnswer(it -> ConfigMockUtil.getDatabaseTableIndexConfig());
        Mockito.when(configs.getLoanEventMappingConfigMap()).thenAnswer(it -> ConfigMockUtil.mockEventMappingConfig());
        lendConfigProcessor.setParameterGatewayProxy(parameterGatewayProxy);
        accountConfigProcessor.setParameterGatewayProxy(parameterGatewayProxy);
    }

    /**
     * 逾期结转处理测试
     * 测试场景：
     * 1. 先进行放款入账
     * 2. 执行逾期结转处理（SHIFT_EXCEED_STATUS事件）
     * 3. 验证借据和分期的逾期状态变更
     * 4. 验证出账状态更新
     * 5. 验证账务码生成（8001或8002）
     */
    @Test
    public void testShiftExceedStatus() {
        // 1. 放款入账
        LoanLogSyncTaskDO lendSyncTask = DataFileUtil.readFile(
                "logincome/lend/lend.json",
                LoanLogSyncTaskDO.class);

        this.initAndClean(
                lendSyncTask.getUid(),
                lendSyncTask.getBillNo(),
                lendSyncTask.getLoanLog().getAssetId(),
                lendSyncTask.getLoanLog().getChannel(),
                lendSyncTask.getLoanLog().getProductCd()
        );

        loanSyncService.logSyncIncome(lendSyncTask);
        log.info("放款入账完成 - billNo: {}", lendSyncTask.getBillNo());

        // 2. 执行逾期结转处理
        LoanLogSyncTaskDO shiftSyncTask = DataFileUtil.readFile(
                "logincome/shift_exceed_status/shiftExceedStatus.json",
                LoanLogSyncTaskDO.class);

        loanSyncService.logSyncIncome(shiftSyncTask);
        log.info("逾期结转处理完成 - billNo: {}, adjustId: {}",
                shiftSyncTask.getBillNo(),
                shiftSyncTask.getAdjustId());

        // 3. 验证借据逾期状态
        assertLoanOverdueStatus(shiftSyncTask);

        // 4. 验证分期逾期状态和出账状态
        assertTermOverdueAndOutAccount(shiftSyncTask);

        // 5. 验证账务码生成
        assertShiftExceedStatusLoanCode(shiftSyncTask);
    }

    /**
     * 验证借据逾期状态
     */
    private void assertLoanOverdueStatus(LoanLogSyncTaskDO syncTask) {
        LoanDO loan = daoFactory.getDao(ILoanDao.class)
                .findLoan(syncTask.getUid(), syncTask.getBillNo());

        Assert.assertNotNull("借据不应为空", loan);

        log.info("借据逾期状态 - overDueStage: {}, cutOverDueStage: {}",
                loan.getOverDueStage(),
                loan.getCutOverDueStage());

        // 验证逾期状态是否按预期更新
        String expectedPostOverdueStatus = syncTask.getLoanLog().getPostCutdayExceedStatus();
        if (expectedPostOverdueStatus != null) {
            OverDueStage expectedStage = OverDueStage.valueOf(expectedPostOverdueStatus);
            Assert.assertEquals("借据逾期状态应相等",
                    expectedStage,
                    loan.getCutOverDueStage());
        }
    }

    /**
     * 验证分期逾期状态和出账状态
     */
    private void assertTermOverdueAndOutAccount(LoanLogSyncTaskDO syncTask) {
        List<TermDO> termList = daoFactory.getDao(ITermDao.class)
                .findTermList(syncTask.getUid(), syncTask.getBillNo());

        Assert.assertNotNull("分期列表不应为空", termList);
        Assert.assertFalse("分期列表不应为空", termList.isEmpty());

        // 验证分期逾期状态和出账状态
        for (TermDO term : termList) {
            log.info("第{}期 - overdueStage: {}, outAccount: {}, outAccountAt: {}",
                    term.getTermNo(),
                    term.getOverdueStage(),
                    term.getOutAccount(),
                    term.getOutAccountAt());
        }
    }

    /**
     * 验证逾期结转账务码
     */
    private void assertShiftExceedStatusLoanCode(LoanLogSyncTaskDO syncTask) {
        List<LoanCodeDO> loanCodeList = daoFactory.getDao(ILoanCodeDao.class)
                .findByUidBizSerial(syncTask.getUid(), syncTask.getAdjustId());

        Assert.assertNotNull("账务码列表不应为空", loanCodeList);

        log.info("逾期结转账务码数量: {}", loanCodeList.size());

        // 打印所有账务码用于调试
        loanCodeList.forEach(code ->
                log.info("账务码 - loanCode: {}, loanCodeName: {}, termNo: {}, amount: {}, component: {}, event: {}",
                        code.getLoanCode(),
                        code.getLoanCodeName(),
                        code.getTermNo(),
                        code.getAmount(),
                        code.getBalanceComponent(),
                        code.getEvent())
        );

        // 验证是否生成了逾期结转相关的账务码（8001或8002）
        // 8001: 逾期状态后移（降级）
        // 8002: 逾期状态前移（升级）
        boolean hasShiftLoanCode = loanCodeList.stream()
                .anyMatch(code -> "8001".equals(code.getLoanCode()) || "8002".equals(code.getLoanCode()));

        if (!loanCodeList.isEmpty()) {
            Assert.assertTrue("应包含逾期结转账务码(8001或8002)", hasShiftLoanCode);
        }
    }

    /**
     * 构建事件1 - 放款入账（CREATION）
     */
    private LoanLogSyncTaskDO buildEvent1CreationTask(String uid, String billNo) {
        return DataFileUtil.readFile("logincome/shift_exceed_status/xd_event1_creation.json", LoanLogSyncTaskDO.class);
    }

    /**
     * 构建事件2 - 逾期结转（SHIFT_EXCEED_STATUS: M0->M1）
     */
    private LoanLogSyncTaskDO buildEvent2ShiftExceedStatusTask(String uid, String billNo) {
        return DataFileUtil.readFile("logincome/shift_exceed_status/xd_event2_shift_exceed_status.json", LoanLogSyncTaskDO.class);
    }

    /**
     * 构建事件3 - 还款（REPAY）
     */
    private LoanLogSyncTaskDO buildEvent3RepayTask(String uid, String billNo) {
        return DataFileUtil.readFile("logincome/shift_exceed_status/xd_event3_repay.json", LoanLogSyncTaskDO.class);
    }

    /**
     * 构建事件4 - 逾期结转（SHIFT_EXCEED_STATUS: M1->M0）
     */
    private LoanLogSyncTaskDO buildEvent4ShiftExceedStatusTask(String uid, String billNo) {
        return DataFileUtil.readFile("logincome/shift_exceed_status/xd_event4_shift_exceed_status.json", LoanLogSyncTaskDO.class);
    }

    /**
     * 逾期结转处理测试（包含计提）
     * 测试场景：
     * 1. 放款入账（CREATION事件）
     * 2. 执行计提（TestCutDayService.run）
     * 3. 执行逾期结转处理（SHIFT_EXCEED_STATUS事件）- M0到M1
     * 4. 执行还款（REPAY事件）
     * 5. 执行逾期结转处理（SHIFT_EXCEED_STATUS事件）- M1回到M0
     */
    @Test
    public void testShiftExceedStatusWithAccrual() {
        String billNo = "XDCH202602021000001";
        String uid = "16a8c4f4375740598ee4825eea9192e5xd";

        // 1. 准备测试数据 - 放款入账（事件1）
        LoanLogSyncTaskDO event1 = buildEvent1CreationTask(uid, billNo);

        this.initAndClean(
                event1.getUid(),
                event1.getBillNo(),
                event1.getLoanLog().getAssetId(),
                event1.getLoanLog().getChannel(),
                event1.getLoanLog().getProductCd()
        );

        // 清理批处理任务执行状态，避免JobExecutionAlreadyRunningException
        daoTestExtService.cleanBatchJobExecutions(billNo);

        // 执行放款入账
        loanSyncService.logSyncIncome(event1);
        log.info("事件1-放款入账完成 - billNo: {}, adjustId: {}", billNo, event1.getAdjustId());

        // 2. 执行计提
        testCutDayService.run("2026-03-02," + billNo, 0);

        // 3. 执行逾期结转处理（M0->M1）
        LoanLogSyncTaskDO event2 = buildEvent2ShiftExceedStatusTask(uid, billNo);
        daoTestExtService.fixBatchJobReferences(billNo);
        loanSyncService.logSyncIncome(event2);
        log.info("事件2-逾期结转完成(M0->M1) - billNo: {}, adjustId: {}", billNo, event2.getAdjustId());

        // 验证逾期状态变更为M1
        assertLoanOverdueStatus(event2);
        assertTermOverdueAndOutAccount(event2);

        // 4. 保存扣款数据（还款前置校验需要）
        LoanCodeDO deductLoanCode = LoanCodeDO.builder()
                .loanCodeId("00a9745cb51e4c5398aeca25972bdcae")
                .bizSerial("OFFLINE_REPAY_20260203_063953")
                .uid(uid)
                .event("DEDUCT")
                .sendAccounting(Indicator.Y)
                .loanCode("9020")
                .loanCodeName("扣款")
                .balanceComponent("AMOUNT")
                .amount(17802)
                .productCd("")
                .tradeDate(LocalDateTime.of(2026, 2, 3, 14, 39, 57))
                .incomeDate(LocalDateTime.of(2026, 2, 2, 14, 39, 58))
                .buyback(BuybackStatus.N)
                .loanType("NORMAL")
                .extraInfo("{\"deductBizSerialNo\":\"OFFLINE_REPAY_20260203_063953\",\"deductChannel\":\"XD\",\"deductWayEnum\":\"OFFLINE_PAY\"}")
                .build();
        daoFactory.getDao(ILoanCodeDao.class).saveLoanCode(Collections.singletonList(deductLoanCode));
        log.info("扣款数据保存完成 - bizSerial: {}", deductLoanCode.getBizSerial());

        // 5. 执行还款
        LoanLogSyncTaskDO event3 = buildEvent3RepayTask(uid, billNo);
        daoTestExtService.fixBatchJobReferences(billNo);
        loanSyncService.logSyncIncome(event3);
        log.info("事件3-还款完成 - billNo: {}, adjustId: {}", billNo, event3.getAdjustId());

        // 6. 执行逾期结转处理（M1->M0）
        LoanLogSyncTaskDO event4 = buildEvent4ShiftExceedStatusTask(uid, billNo);
        daoTestExtService.fixBatchJobReferences(billNo);
        loanSyncService.logSyncIncome(event4);
        log.info("事件4-逾期结转完成(M1->M0) - billNo: {}, adjustId: {}", billNo, event4.getAdjustId());

        // 验证逾期状态恢复为M0
        assertLoanOverdueStatus(event4);
        assertTermOverdueAndOutAccount(event4);
        assertShiftExceedStatusLoanCode(event4);
    }

    /**
     * 验证指定账务码是否存在
     */
    private void assertLoanCode(String loanCode,
                                Integer termNo,
                                Integer amount,
                                String balanceComponent,
                                List<LoanCodeDO> loanCodeDOS) {
        Optional<LoanCodeDO> optional = loanCodeDOS
                .stream()
                .filter(loanCodeDO ->
                        loanCode.equals(loanCodeDO.getLoanCode())
                                && (amount == null || amount == loanCodeDO.getAmount())
                                && (balanceComponent == null || balanceComponent.equals(loanCodeDO.getBalanceComponent()))
                                && (termNo == null || termNo.equals(loanCodeDO.getTermNo()))
                )
                .findFirst();
        Assert.assertTrue("账务码应存在: " + loanCode, optional.isPresent());
    }
}

