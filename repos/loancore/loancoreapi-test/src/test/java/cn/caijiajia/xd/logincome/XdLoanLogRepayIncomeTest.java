package cn.caijiajia.xd.logincome;

import cn.caijiajia.ConfigMockUtil;
import cn.caijiajia.DataFileUtil;
import cn.caijiajia.loancore.common.dto.TermLogDTO;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.TermStatus;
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
import cn.caijiajia.xd.XdBaseTest;
import cn.caijiajia.xd.XdDaoTestExtService;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 小贷还款入账集成测试
 * 参考 LogIncomeRepayTest 的场景
 *
 * @author: zfl
 * @date: 2026-01-20
 **/
@Slf4j
public class XdLoanLogRepayIncomeTest extends XdBaseTest {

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

    @Override
    protected void mock() {
        Mockito.when(parameterGatewayProxy.getAccountConfig(Mockito.any()))
                .thenAnswer(it -> ConfigMockUtil.buildAccountConfig(Indicator.N));
        Mockito.when(parameterGatewayProxy.getLendConfig(Mockito.any()))
                .thenAnswer(it -> ConfigMockUtil.buildLendRechargeWithNoGuarantee());
        Mockito.when(parameterGatewayProxy.getRepayConfig(Mockito.any()))
                .thenAnswer(it -> ConfigMockUtil.buildRepayConfig());
        lendConfigProcessor.setParameterGatewayProxy(parameterGatewayProxy);
        accountConfigProcessor.setParameterGatewayProxy(parameterGatewayProxy);
    }

    /**
     * 场景1：提前结清第一期 + 调账
     * 对应单元测试：log_loan_payoff_accting_adjust
     *
     * 测试流程：
     * 1. 先进行放款入账
     * 2. 执行调账处理
     * 3. 执行提前结清还款
     * 4. 验证账务数据和账务码
     */
    @Test
    public void testLogRepayIncomeWithAcctingAdjust() {
        // 1. 准备放款数据并入账
        LoanLogSyncTaskDO lendSyncTask = DataFileUtil.readFile(
                "logincome/repay/log_loan_payoff_accting_adjust_lend.json",
                LoanLogSyncTaskDO.class);

        this.initAndClean(
                lendSyncTask.getUid(),
                "XDP20260120000001",
                lendSyncTask.getLoanLog().getAssetId(),
                lendSyncTask.getLoanLog().getChannel(),
                lendSyncTask.getLoanLog().getProductCd()
        );

        // 执行放款入账
        loanSyncService.logSyncIncome(lendSyncTask);
        log.info("放款入账完成 - billNo: {}", lendSyncTask.getBillNo());

        // 验证放款后的数据
        LoanDO loanAfterLend = daoFactory.getDao(ILoanDao.class)
                .findLoan(lendSyncTask.getUid(), lendSyncTask.getBillNo());
        Assert.assertNotNull("放款后借据不应为空", loanAfterLend);
        Assert.assertEquals("放款金额应相等",
                lendSyncTask.getLoanLog().getLoanPrin(),
                loanAfterLend.getLoanPrin());

        // 2. 执行调账（如果有调账流水）
        LoanLogSyncTaskDO adjustSyncTask = DataFileUtil.readFile(
                "logincome/repay/log_loan_payoff_accting_adjust_adjust.json",
                LoanLogSyncTaskDO.class);

        if (adjustSyncTask != null) {
            loanSyncService.logSyncIncome(adjustSyncTask);
            log.info("调账处理完成 - adjustId: {}", adjustSyncTask.getAdjustId());
        }

        // 3. 执行还款入账
        LoanLogSyncTaskDO repaySyncTask = DataFileUtil.readFile(
                "logincome/repay/log_loan_payoff_accting_adjust_repay.json",
                LoanLogSyncTaskDO.class);

        loanSyncService.logSyncIncome(repaySyncTask);
        log.info("还款入账完成 - billNo: {}, adjustId: {}",
                repaySyncTask.getBillNo(),
                repaySyncTask.getAdjustId());

        // 4. 验证还款后的数据
        assertRepayData(repaySyncTask);

        // 5. 验证账务码生成
        assertRepayLoanCode(repaySyncTask);
    }

    /**
     * 场景2：正常还款（提前结清第一期）
     * 对应单元测试：logIncomeRepayTermPayOff
     *
     * 测试流程：
     * 1. 先进行放款入账
     * 2. 执行正常还款（提前结清）
     * 3. 验证期供状态和金额
     */
    @Test
    public void testLogRepayIncomeTermPayOff() {
        // 1. 准备放款数据并入账
        LoanLogSyncTaskDO lendSyncTask = DataFileUtil.readFile(
                "logincome/repay/logTermPayOff_lend.json",
                LoanLogSyncTaskDO.class);

        this.initAndClean(
                lendSyncTask.getUid(),
                "XDP20260120000002",
                lendSyncTask.getLoanLog().getAssetId(),
                lendSyncTask.getLoanLog().getChannel(),
                lendSyncTask.getLoanLog().getProductCd()
        );

        // 执行放款入账
        loanSyncService.logSyncIncome(lendSyncTask);
        log.info("放款入账完成 - billNo: {}", lendSyncTask.getBillNo());

        // 2. 执行还款入账
        LoanLogSyncTaskDO repaySyncTask = DataFileUtil.readFile(
                "logincome/repay/logTermPayOff_repay.json",
                LoanLogSyncTaskDO.class);

        loanSyncService.logSyncIncome(repaySyncTask);
        log.info("还款入账完成 - billNo: {}, repayAmount: {}",
                repaySyncTask.getBillNo(),
                repaySyncTask.getLoanLog().getRepayAmount());

        // 3. 验证还款数据
        LoanDO loanAfterRepay = daoFactory.getDao(ILoanDao.class)
                .findLoan(repaySyncTask.getUid(), repaySyncTask.getBillNo());
        Assert.assertNotNull("还款后借据不应为空", loanAfterRepay);

        // 验证分期状态
        List<TermDO> termList = daoFactory.getDao(ITermDao.class)
                .findTermList(repaySyncTask.getUid(), repaySyncTask.getBillNo());

        // 验证第一期是否结清
        TermDO firstTerm = termList.stream()
                .filter(term -> term.getTermNo() == 1)
                .findFirst()
                .orElse(null);

        Assert.assertNotNull("第一期不应为空", firstTerm);
        Assert.assertEquals("第一期应为已结清状态",
                TermStatus.S,
                firstTerm.getTermStatus());

        log.info("验证完成 - 第一期状态: {}, 未还本金: {}",
                firstTerm.getTermStatus(),
                firstTerm.getUnpaidPrin());

        // 验证账务码
        assertRepayLoanCode(repaySyncTask);
    }

    /**
     * 验证还款后的数据
     */
    private void assertRepayData(LoanLogSyncTaskDO syncTask) {
        // 1. 验证借据数据
        LoanDO loan = daoFactory.getDao(ILoanDao.class)
                .findLoan(syncTask.getUid(), syncTask.getBillNo());

        Assert.assertNotNull("借据不应为空", loan);
        Assert.assertEquals("uid应相等", syncTask.getUid(), loan.getUid());
        Assert.assertEquals("billNo应相等", syncTask.getBillNo(), loan.getBillNo());

        log.info("借据验证通过 - uid: {}, billNo: {}",
                loan.getUid(),
                loan.getBillNo());

        // 2. 验证分期数据
        List<TermDO> termList = daoFactory.getDao(ITermDao.class)
                .findTermList(syncTask.getUid(), syncTask.getBillNo());

        Assert.assertNotNull("分期列表不应为空", termList);
        Assert.assertFalse("分期列表不应为空", termList.isEmpty());

        // 验证分期日志中的变更
        if (syncTask.getTermLog() != null && !syncTask.getTermLog().isEmpty()) {
            Map<Integer, TermLogDTO> termLogMap = syncTask.getTermLog().stream()
                    .collect(Collectors.toMap(TermLogDTO::getTermNo, t -> t));

            for (TermDO term : termList) {
                TermLogDTO termLog = termLogMap.get(term.getTermNo());
                if (termLog != null) {
                    // 验证还款后的未还本金
                    Assert.assertEquals(
                            String.format("第%d期未还本金应相等", term.getTermNo()),
                            termLog.getPostUnpaidPrin().intValue(),
                            term.getUnpaidPrin().intValue()
                    );

                    log.info("第{}期验证通过 - 未还本金: {}, 已还本金: {}, 状态: {}",
                            term.getTermNo(),
                            term.getUnpaidPrin(),
                            term.getPaidPrin(),
                            term.getTermStatus());
                }
            }
        }
    }

    /**
     * 验证还款账务码
     */
    private void assertRepayLoanCode(LoanLogSyncTaskDO syncTask) {
        List<LoanCodeDO> loanCodeList = daoFactory.getDao(ILoanCodeDao.class)
                .findByUidBizSerial(syncTask.getUid(), syncTask.getAdjustId());

        Assert.assertNotNull("账务码列表不应为空", loanCodeList);
        Assert.assertFalse("账务码列表不应为空", loanCodeList.isEmpty());

        log.info("账务码数量: {}", loanCodeList.size());

        // 验证还款相关的账务码
        // 3010 - 还款本金
        assertLoanCodeExists("3010", loanCodeList, "还款本金账务码应存在");

        // 2020 - 还款利息
        assertLoanCodeExists("2020", loanCodeList, "还款利息账务码应存在");

        // 打印所有账务码用于调试
        loanCodeList.forEach(code ->
            log.info("账务码 - loanCodeName: {}, termNo: {}, amount: {}, component: {}",
                    code.getLoanCodeName(),
                    code.getTermNo(),
                    code.getAmount(),
                    code.getBalanceComponent())
        );
    }

    /**
     * 验证指定账务码是否存在
     */
    private void assertLoanCodeExists(String loanCodeName, List<LoanCodeDO> loanCodeList, String message) {
        boolean exists = loanCodeList.stream()
                .anyMatch(code -> loanCodeName.equals(code.getLoanCodeName()));
        Assert.assertTrue(message, exists);
    }

    /**
     * ��证指定账务码的金额
     */
    private void assertLoanCode(String loanCodeName, Integer termNo, Integer expectedAmount,
                                String componentType, List<LoanCodeDO> loanCodeList) {
        LoanCodeDO loanCode = loanCodeList.stream()
                .filter(code -> loanCodeName.equals(code.getLoanCodeName())
                        && (termNo == null || termNo.equals(code.getTermNo()))
                        && (componentType == null || componentType.equals(code.getBalanceComponent())))
                .findFirst()
                .orElse(null);

        Assert.assertNotNull(
                String.format("账务码应存在: loanCodeName=%s, termNo=%s, componentType=%s",
                        loanCodeName, termNo, componentType),
                loanCode);

        if (expectedAmount != null) {
            Assert.assertEquals(
                    String.format("账务码金额应相等: loanCodeName=%s", loanCodeName),
                    expectedAmount.intValue(),
                    loanCode.getAmount()
            );
        }
    }

    /**
     * 场景3: 提前结清返现冲销测试
     * 测试场景：
     * 1. 放款入账（CREATION事件）- 带返现优惠券
     * 2. 第1期还款（REPAY事件）
     * 3. 返现发放（REFUNDED_AMOUNT事件）
     * 4. 返现冲销（ADJUST事件）- 核心场景
     * 5. 第2期还款（REPAY事件）
     * 6. 提前结清（REPAY事件）- 还清剩余所有期次
     * 7. 退款处理（REFUND_AMOUNT事件）
     */
    @Test
    public void testEarlySettlementRebateReversal() {
        String billNo = "XDCH202601291000004";
        String uid = "cc5975ca220c409e93940bd5b6e30e0axd";

        // 1. 准备测试数据 - 放款入账（事件1: CREATION）
        LoanLogSyncTaskDO event1 = DataFileUtil.readFile(
                "logincome/rebate_reversal/rebate_reversal_event1_creation.json",
                LoanLogSyncTaskDO.class);

        this.initAndClean(
                event1.getUid(),
                event1.getBillNo(),
                event1.getLoanLog().getAssetId(),
                event1.getLoanLog().getChannel(),
                event1.getLoanLog().getProductCd()
        );

        // 清理批处理任务执行状态
        daoTestExtService.cleanBatchJobExecutions(billNo);

        // 执行放款入账
        loanSyncService.logSyncIncome(event1);
        log.info("事件1-放款入账完成(带返现) - billNo: {}, adjustId: {}", billNo, event1.getAdjustId());

        // 验证放款后状态
        verifyLoanAndTermStatus(event1, "放款入账后");

        // 2. 第1期还款（事件2: REPAY）
        LoanLogSyncTaskDO event2 = DataFileUtil.readFile(
                "logincome/rebate_reversal/rebate_reversal_event2_repay.json",
                LoanLogSyncTaskDO.class);
        loanSyncService.logSyncIncome(event2);
        log.info("事件2-第1期还款完成 - billNo: {}, adjustId: {}, repayAmount: {}",
                billNo, event2.getAdjustId(), event2.getLoanLog().getRepayAmount());

        verifyLoanAndTermStatus(event2, "第1期还款后");

        // 3. 返现发放（事件3: REFUNDED_AMOUNT）
        LoanLogSyncTaskDO event3 = DataFileUtil.readFile(
                "logincome/rebate_reversal/rebate_reversal_event3_refunded_amount.json",
                LoanLogSyncTaskDO.class);
        loanSyncService.logSyncIncome(event3);
        log.info("事件3-返现发放完成 - billNo: {}, adjustId: {}, refundedAmount: {}",
                billNo, event3.getAdjustId(), event3.getLoanLog().getRefundedAmount());

        verifyLoanAndTermStatus(event3, "返现发放后");

        // 4. 返现冲销（事件4: ADJUST）- 核心测试场景
        LoanLogSyncTaskDO event4 = DataFileUtil.readFile(
                "logincome/rebate_reversal/rebate_reversal_event4_adjust.json",
                LoanLogSyncTaskDO.class);
        loanSyncService.logSyncIncome(event4);
        log.info("事件4-返现冲销完成 - billNo: {}, adjustId: {}", billNo, event4.getAdjustId());

        // 验证返现冲销后状态 - 这是核心验证点
        verifyRebateReversalResult(event4);

        // 5. 第2期还款（事件5: REPAY）
        LoanLogSyncTaskDO event5 = DataFileUtil.readFile(
                "logincome/rebate_reversal/rebate_reversal_event5_repay.json",
                LoanLogSyncTaskDO.class);
        loanSyncService.logSyncIncome(event5);
        log.info("事件5-第2期还款完成 - billNo: {}, adjustId: {}, repayAmount: {}",
                billNo, event5.getAdjustId(), event5.getLoanLog().getRepayAmount());

        verifyLoanAndTermStatus(event5, "第2期还款后");

        // 6. 提前结清（事件6: REPAY）
        LoanLogSyncTaskDO event6 = DataFileUtil.readFile(
                "logincome/rebate_reversal/rebate_reversal_event6_early_settlement.json",
                LoanLogSyncTaskDO.class);
        loanSyncService.logSyncIncome(event6);
        log.info("事件6-提前结清完成 - billNo: {}, adjustId: {}, repayAmount: {}",
                billNo, event6.getAdjustId(), event6.getLoanLog().getRepayAmount());

        verifyLoanAndTermStatus(event6, "提前结清后");

        // 7. 退款处理（事件7: REFUND_AMOUNT）
        LoanLogSyncTaskDO event7 = DataFileUtil.readFile(
                "logincome/rebate_reversal/rebate_reversal_event7_refund_amount.json",
                LoanLogSyncTaskDO.class);
        loanSyncService.logSyncIncome(event7);
        log.info("事件7-退款处理完成 - billNo: {}, adjustId: {}, refundedAmount: {}",
                billNo, event7.getAdjustId(), event7.getLoanLog().getRefundedAmount());

        verifyLoanAndTermStatus(event7, "退款处理后");
    }

    /**
     * 验证借据和分期状态
     */
    private void verifyLoanAndTermStatus(LoanLogSyncTaskDO syncTask, String stage) {
        // 验证借据状态
        LoanDO loan = daoFactory.getDao(ILoanDao.class)
                .findLoan(syncTask.getUid(), syncTask.getBillNo());
        Assert.assertNotNull("借据不应为空", loan);
        log.info("{} - 借据状态: loanStatus={}, overDueStage={}, cutOverDueStage={}",
                stage, loan.getLoanStatus(), loan.getOverDueStage(), loan.getCutOverDueStage());

        // 验证分期状态
        List<TermDO> termList = daoFactory.getDao(ITermDao.class)
                .findTermList(syncTask.getUid(), syncTask.getBillNo());
        Assert.assertNotNull("分期列表不应为空", termList);

        for (TermDO term : termList) {
            log.info("{} - 第{}期: termStatus={}, unpaidPrin={}, unpaidInt={}, schdTotalInt={}, adjInt={}",
                    stage, term.getTermNo(), term.getTermStatus(),
                    term.getUnpaidPrin(), term.getUnpaidInt(),
                    term.getSchdTotalInt(), term.getAdjInt());
        }
    }

    /**
     * 验证返现冲销结果 - 核心验证
     */
    private void verifyRebateReversalResult(LoanLogSyncTaskDO syncTask) {
        log.info("========== 开始验证返现冲销结果 ==========");

        // 验证分期状态变化
        List<TermDO> termList = daoFactory.getDao(ITermDao.class)
                .findTermList(syncTask.getUid(), syncTask.getBillNo());
        Assert.assertNotNull("分期列表不应为空", termList);

        // 重点验证第2期（返现冲销发生在第2期）
        TermDO term2 = termList.stream()
                .filter(t -> t.getTermNo() == 2)
                .findFirst()
                .orElse(null);
        Assert.assertNotNull("第2期应存在", term2);

        log.info("第2期返现冲销后状态:");
        log.info("  - schdTotalInt: {} (应还总利息)", term2.getSchdTotalInt());
        log.info("  - adjInt: {} (调整利息)", term2.getAdjInt());
        log.info("  - unpaidInt: {} (未还利息)", term2.getUnpaidInt());
        log.info("  - termStatus: {}", term2.getTermStatus());

        // 验证账务码
        List<LoanCodeDO> loanCodeList = daoFactory.getDao(ILoanCodeDao.class)
                .findByUidBizSerial(syncTask.getUid(), syncTask.getAdjustId());
        Assert.assertNotNull("账务码列表不应为空", loanCodeList);

        log.info("返现冲销账务码数量: {}", loanCodeList.size());
        loanCodeList.forEach(code ->
                log.info("  账务码: loanCode={}, loanCodeName={}, termNo={}, amount={}, component={}",
                        code.getLoanCode(), code.getLoanCodeName(),
                        code.getTermNo(), code.getAmount(), code.getBalanceComponent())
        );

        log.info("========== 返现冲销结果验证完成 ==========");
    }
}
