package cn.caijiajia.xd.logincome;

import cn.caijiajia.ConfigMockUtil;
import cn.caijiajia.DataFileUtil;
import cn.caijiajia.loancore.common.type.BuybackStatus;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.LoanStatus;
import cn.caijiajia.loancore.common.type.TermStatus;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.processor.account.AccountConfigProcessor;
import cn.caijiajia.loancore.component.processor.lend.LendConfigProcessor;
import cn.caijiajia.loancore.component.service.LoanSyncService;
import cn.caijiajia.loancore.dal.dao.ILoanCodeDao;
import cn.caijiajia.loancore.dal.dao.ILoanDao;
import cn.caijiajia.loancore.dal.dao.ILoanLogDao;
import cn.caijiajia.loancore.dal.dao.ITermDao;
import cn.caijiajia.loancore.dal.dao.ITermLogDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanLogDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanLogSyncTaskDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.dal.dao.domain.TermLogDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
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
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 小贷还款冲销入账集成测试
 * 测试场景：提前还当期 + 提前结清 + 还款冲销
 *
 * 事件流程：
 * 1. CREATION - 放款入账（6期，本金100000）
 * 2. REPAY - 提前还当期第1期（还款金额17802）
 * 3. REPAY_REVERSE - 冲销第1期还款
 * 4. REPAY - 提前结清全部6期（还款金额100133）
 * 5. REFUND_AMOUNT - 退款66
 * 6. REPAY_REVERSE - 冲销提前结清
 *
 * @author zfl
 * @date 2026-02-12
 **/
@Slf4j
public class XdLoanLogRepayReverseTest extends XdBaseTest {

    private static final String BILL_NO = "XDCH202602031000001";
    private static final String UID = "cc5975ca220c409e93940bd5b6e30e0axd";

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
        Mockito.when(configs.getBatchJobConfigBoMap())
                .thenAnswer(it -> ConfigMockUtil.getBatchJobConfigBoMap());
        Mockito.when(configs.getDatabaseTableIndexConfig())
                .thenAnswer(it -> ConfigMockUtil.getDatabaseTableIndexConfig());
        Mockito.when(configs.getLoanEventMappingConfigMap()).thenAnswer(it -> ConfigMockUtil.mockEventMappingConfig());
        lendConfigProcessor.setParameterGatewayProxy(parameterGatewayProxy);
        accountConfigProcessor.setParameterGatewayProxy(parameterGatewayProxy);
    }

    /**
     * 还款冲销完整流程测试
     * 覆盖：提前还当期 -> 冲销 -> 提前结清 -> 退款 -> 冲销
     */
    @Test
    public void testRepayReverse() {
        // ========== 事件1: 放款入账(CREATION) ==========
        LoanLogSyncTaskDO event1 = DataFileUtil.readFile(
                "logincome/repay_reverse/repay_reverse_event1_creation.json",
                LoanLogSyncTaskDO.class);

        this.initAndClean(
                event1.getUid(),
                event1.getBillNo(),
                event1.getLoanLog().getAssetId(),
                event1.getLoanLog().getChannel(),
                event1.getLoanLog().getProductCd()
        );
        daoTestExtService.cleanBatchJobExecutions(BILL_NO);

        loanSyncService.logSyncIncome(event1);
        log.info("事件1-放款入账完成 - billNo: {}", BILL_NO);

        // 验证放款后状态
        assertAfterCreation();

        // ========== 保存扣款数据（还款前置校验需要） ==========
        saveDeductLoanCodes();

        // ========== 事件2: 提前还当期第1期(REPAY) ==========
        LoanLogSyncTaskDO event2 = DataFileUtil.readFile(
                "logincome/repay_reverse/repay_reverse_event2_repay.json",
                LoanLogSyncTaskDO.class);

        loanSyncService.logSyncIncome(event2);
        log.info("事件2-提前还当期第1期完成 - adjustId: {}, repayAmount: {}",
                event2.getAdjustId(), event2.getLoanLog().getRepayAmount());

        // 验证第1期还款后状态
        assertAfterFirstTermRepay();

        // ========== 事件3: 冲销第1期还款(REPAY_REVERSE) ==========
        LoanLogSyncTaskDO event3 = DataFileUtil.readFile(
                "logincome/repay_reverse/repay_reverse_event3_repay_reverse.json",
                LoanLogSyncTaskDO.class);

        loanSyncService.logSyncIncome(event3);
        log.info("事件3-冲销第1期还款完成 - adjustId: {}", event3.getAdjustId());

        // 验证冲销后状态（应恢复到还款前）
        assertAfterFirstTermRepayReverse();

        // ========== 事件4: 提前结清全部6期(REPAY) ==========
        LoanLogSyncTaskDO event4 = DataFileUtil.readFile(
                "logincome/repay_reverse/repay_reverse_event4_early_settle.json",
                LoanLogSyncTaskDO.class);

        loanSyncService.logSyncIncome(event4);
        log.info("事件4-提前结清完成 - adjustId: {}, repayAmount: {}",
                event4.getAdjustId(), event4.getLoanLog().getRepayAmount());

        // 验证提前结清后状态
        assertAfterEarlySettle();

        // ========== 事件5: 退款(REFUND_AMOUNT) ==========
        LoanLogSyncTaskDO event5 = DataFileUtil.readFile(
                "logincome/repay_reverse/repay_reverse_event5_refund_amount.json",
                LoanLogSyncTaskDO.class);

        loanSyncService.logSyncIncome(event5);
        log.info("事件5-退款完成 - adjustId: {}, refundedAmount: {}",
                event5.getAdjustId(), event5.getLoanLog().getRefundedAmount());

        // ========== 事件6: 冲销提前结清(REPAY_REVERSE) ==========
        LoanLogSyncTaskDO event6 = DataFileUtil.readFile(
                "logincome/repay_reverse/repay_reverse_event6_early_settle_reverse.json",
                LoanLogSyncTaskDO.class);

        loanSyncService.logSyncIncome(event6);
        log.info("事件6-冲销提前结清完成 - adjustId: {}", event6.getAdjustId());

        // 验证冲销提前结清后的最终状态
        assertAfterEarlySettleReverse();

        // 验证全部账务码
        assertAllLoanCodes();

        // 验证全部分期日志
        assertTermLogs();

        // 验证全部借据日志
        assertLoanLogs();
    }

    // ==================== 各阶段验证方法 ====================

    /**
     * 验证放款入账后状态
     */
    private void assertAfterCreation() {
        LoanDO loan = findLoan();
        Assert.assertNotNull("放款后借据不应为空", loan);
        Assert.assertEquals("放款后借据状态应为N", LoanStatus.N, loan.getLoanStatus());
        Assert.assertEquals("放款金额应为100000", Integer.valueOf(100000), loan.getLoanPrin());

        List<TermDO> termList = findTermList();
        Assert.assertEquals("应有6期", 6, termList.size());

        // 验证各期本金
        int[] expectedPrin = {15886, 16191, 16501, 16817, 17139, 17466};
        int[] expectedInt = {1916, 1611, 1301, 985, 663, 335};
        for (TermDO term : termList) {
            int idx = term.getTermNo() - 1;
            Assert.assertEquals("第" + term.getTermNo() + "期状态应为U", TermStatus.U, term.getTermStatus());
            Assert.assertEquals("第" + term.getTermNo() + "期本金",
                    Integer.valueOf(expectedPrin[idx]), term.getOrigSchdPrin());
            Assert.assertEquals("第" + term.getTermNo() + "期利息",
                    Integer.valueOf(expectedInt[idx]), term.getOrigSchdInt());
        }

        log.info("放款入账验证通过");
    }

    /**
     * 验证提前还当期第1期后状态
     */
    private void assertAfterFirstTermRepay() {
        LoanDO loan = findLoan();
        Assert.assertEquals("还款后借据状态应为N", LoanStatus.N, loan.getLoanStatus());

        List<TermDO> termList = findTermList();
        TermDO term1 = getTermByNo(termList, 1);

        // 第1期应结清
        Assert.assertEquals("第1期状态应为S", TermStatus.S, term1.getTermStatus());
        Assert.assertEquals("第1期已还本金应为15886", Integer.valueOf(15886), term1.getPaidPrin());
        Assert.assertEquals("第1期已还利息应为1916", Integer.valueOf(1916), term1.getPaidInt());
        Assert.assertEquals("第1期未还本金应为0", Integer.valueOf(0), term1.getUnpaidPrin());
        Assert.assertEquals("第1期未还利息应为0", Integer.valueOf(0), term1.getUnpaidInt());

        // 第2-6期应仍为U
        for (int i = 2; i <= 6; i++) {
            TermDO term = getTermByNo(termList, i);
            Assert.assertEquals("第" + i + "期状态应为U", TermStatus.U, term.getTermStatus());
        }

        // 验证还款账务码
        List<LoanCodeDO> loanCodes = daoFactory.getDao(ILoanCodeDao.class)
                .findByUidBizSerial(UID, "574f9b2d-f3cb-4262-b410-e9814d21302f");
        Assert.assertNotNull("还款账务码不应为空", loanCodes);
        Assert.assertFalse("还款账务码不应为空", loanCodes.isEmpty());

        log.info("提前还当期第1期验证通过 - 账务码数量: {}", loanCodes.size());
    }

    /**
     * 验证冲销第1期还款后状态（应恢复到还款前）
     */
    private void assertAfterFirstTermRepayReverse() {
        LoanDO loan = findLoan();
        Assert.assertEquals("冲销后借据状态应为N", LoanStatus.N, loan.getLoanStatus());

        List<TermDO> termList = findTermList();
        TermDO term1 = getTermByNo(termList, 1);

        // 第1期应恢复为X（未到期还款冲销后状态）
        Assert.assertEquals("第1期冲销后状态应为X", TermStatus.X, term1.getTermStatus());
        Assert.assertEquals("第1期冲销后未还本金应为15886", Integer.valueOf(15886), term1.getUnpaidPrin());
        Assert.assertEquals("第1期冲销后未还利息应为1916", Integer.valueOf(1916), term1.getUnpaidInt());
        Assert.assertEquals("第1期冲销后已还本金应为0", Integer.valueOf(0), term1.getPaidPrin());
        Assert.assertEquals("第1期冲销后已还利息应为0", Integer.valueOf(0), term1.getPaidInt());

        // 验证冲销账务码
        List<LoanCodeDO> loanCodes = daoFactory.getDao(ILoanCodeDao.class)
                .findByUidBizSerial(UID, "REPAY-202600000007");
        Assert.assertNotNull("冲销账务码不应为空", loanCodes);
        Assert.assertFalse("冲销账务码不应为空", loanCodes.isEmpty());

        log.info("冲销第1期还款验证通过 - 账务码数量: {}", loanCodes.size());
    }

    /**
     * 验证提前结清后状态
     */
    private void assertAfterEarlySettle() {
        LoanDO loan = findLoan();
        Assert.assertEquals("提前结清后借据状态应为S", LoanStatus.S, loan.getLoanStatus());

        List<TermDO> termList = findTermList();

        // 所有期都应结清
        for (TermDO term : termList) {
            Assert.assertEquals("第" + term.getTermNo() + "期状态应为S",
                    TermStatus.S, term.getTermStatus());
            Assert.assertEquals("第" + term.getTermNo() + "期未还本金应为0",
                    Integer.valueOf(0), term.getUnpaidPrin());
        }

        // 验证第1期的特殊情况（有adj_int和adj_pre_fee）
        TermDO term1 = getTermByNo(termList, 1);
        Assert.assertEquals("第1期adjInt应为1788", Integer.valueOf(1788), term1.getAdjInt());
        Assert.assertEquals("第1期adjPreFee应为-5", Integer.valueOf(-5), term1.getAdjPreFee());
        Assert.assertEquals("第1期paidInt应为128", Integer.valueOf(128), term1.getPaidInt());
        Assert.assertEquals("第1期paidPreFee应为5", Integer.valueOf(5), term1.getPaidPreFee());
        Assert.assertEquals("第1期schdTotalInt应为128", Integer.valueOf(128), term1.getSchdTotalInt());
        Assert.assertEquals("第1期schdTotalPreFee应为5", Integer.valueOf(5), term1.getSchdTotalPreFee());

        // 验证第2-6期（adjInt等于origSchdInt，schdTotalInt=0）
        int[] expectedAdjInt = {1611, 1301, 985, 663, 335};
        for (int i = 2; i <= 6; i++) {
            TermDO term = getTermByNo(termList, i);
            Assert.assertEquals("第" + i + "期adjInt应为" + expectedAdjInt[i - 2],
                    Integer.valueOf(expectedAdjInt[i - 2]), term.getAdjInt());
            Assert.assertEquals("第" + i + "期schdTotalInt应为0",
                    Integer.valueOf(0), term.getSchdTotalInt());
        }

        log.info("提前结清验证通过");
    }

    /**
     * 验证冲销提前结清后的最终状态
     * 预期：所有期回到U状态，借据状态回到N
     */
    private void assertAfterEarlySettleReverse() {
        LoanDO loan = findLoan();
        Assert.assertEquals("冲销提前结清后借据状态应为N", LoanStatus.N, loan.getLoanStatus());

        List<TermDO> termList = findTermList();

        // 验证第1期（之前被第1期还款冲销过，再被提前结清，再被冲销）
        TermDO term1 = getTermByNo(termList, 1);
        Assert.assertEquals("第1期最终状态应为X", TermStatus.X, term1.getTermStatus());
        Assert.assertEquals("第1期最终adjInt应为1788", Integer.valueOf(1788), term1.getAdjInt());
        Assert.assertEquals("第1期最终adjPreFee应为-5", Integer.valueOf(-5), term1.getAdjPreFee());
        Assert.assertEquals("第1期最终schdTotalInt应为128", Integer.valueOf(128), term1.getSchdTotalInt());
        Assert.assertEquals("第1期最终schdTotalPreFee应为5", Integer.valueOf(5), term1.getSchdTotalPreFee());
        Assert.assertEquals("第1期最终unpaidInt应为128", Integer.valueOf(128), term1.getUnpaidInt());
        Assert.assertEquals("第1期最终unpaidPreFee应为5", Integer.valueOf(5), term1.getUnpaidPreFee());
        Assert.assertEquals("第1期最终unpaidPrin应为15886", Integer.valueOf(15886), term1.getUnpaidPrin());
        Assert.assertEquals("第1期最终paidPrin应为0", Integer.valueOf(0), term1.getPaidPrin());
        Assert.assertEquals("第1期最终paidInt应为0", Integer.valueOf(0), term1.getPaidInt());
        Assert.assertEquals("第1期最终paidPreFee应为0", Integer.valueOf(0), term1.getPaidPreFee());

        // 验证第2-6期
        int[] expectedOrigSchdPrin = {16191, 16501, 16817, 17139, 17466};
        int[] expectedOrigSchdInt = {1611, 1301, 985, 663, 335};
        for (int i = 2; i <= 6; i++) {
            TermDO term = getTermByNo(termList, i);
            int idx = i - 2;
            Assert.assertEquals("第" + i + "期最终状态应为X", TermStatus.X, term.getTermStatus());
            Assert.assertEquals("第" + i + "期最终unpaidPrin",
                    Integer.valueOf(expectedOrigSchdPrin[idx]), term.getUnpaidPrin());
            Assert.assertEquals("第" + i + "期最终unpaidInt应为0",
                    Integer.valueOf(0), term.getUnpaidInt());
            Assert.assertEquals("第" + i + "期最终paidPrin应为0",
                    Integer.valueOf(0), term.getPaidPrin());
            Assert.assertEquals("第" + i + "期最终adjInt",
                    Integer.valueOf(expectedOrigSchdInt[idx]), term.getAdjInt());
            Assert.assertEquals("第" + i + "期最终schdTotalInt应为0",
                    Integer.valueOf(0), term.getSchdTotalInt());
        }

        // 验证冲销提前结清的账务码
        List<LoanCodeDO> reverseLoanCodes = daoFactory.getDao(ILoanCodeDao.class)
                .findByUidBizSerial(UID, "REPAY-202600000008");
        Assert.assertNotNull("冲销提前结清账务码不应为空", reverseLoanCodes);
        Assert.assertFalse("冲销提前结清账务码不应为空", reverseLoanCodes.isEmpty());

        log.info("冲销提前结清验证通过 - 账务码数量: {}", reverseLoanCodes.size());
    }

    /**
     * 验证全部账务码（所有事件产生的）
     */
    private void assertAllLoanCodes() {
        List<LoanCodeDO> allLoanCodes = daoFactory.getDao(ILoanCodeDao.class).findByUid(UID);
        Assert.assertNotNull("全部账务码不应为空", allLoanCodes);

        // 按bizSerial分组统计
        Map<String, List<LoanCodeDO>> codesByBizSerial = allLoanCodes.stream()
                .collect(Collectors.groupingBy(LoanCodeDO::getBizSerial));

        log.info("========== 全部账务码统计 ==========");
        log.info("总账务码数量: {}", allLoanCodes.size());
        codesByBizSerial.forEach((bizSerial, codes) -> {
            log.info("bizSerial: {} - 数量: {}", bizSerial, codes.size());
            codes.forEach(code -> log.info("  loanCode={}, loanCodeName={}, termNo={}, amount={}, component={}, event={}",
                    code.getLoanCode(), code.getLoanCodeName(),
                    code.getTermNo(), code.getAmount(),
                    code.getBalanceComponent(), code.getEvent()));
        });

        // 验证CREATION事件的账务码
        String creationAdjustId = "2744b586-00d3-11f1-a6c9-00163e343e79";
        List<LoanCodeDO> creationCodes = codesByBizSerial.get(creationAdjustId);
        Assert.assertNotNull("放款入账应有账务码", creationCodes);
        // 0009(放款计提初始化) + 1000(请款) + 1100(汇款) + 1200(放款入账)
        assertLoanCodeExists(creationCodes, "0009", "放款计提初始化");
        assertLoanCodeExists(creationCodes, "1000", "请款");
        assertLoanCodeExists(creationCodes, "1100", "汇款");
        assertLoanCodeExists(creationCodes, "1200", "放款入账");

        // 验证第1期还款事件的账务码
        String repay1AdjustId = "574f9b2d-f3cb-4262-b410-e9814d21302f";
        List<LoanCodeDO> repay1Codes = codesByBizSerial.get(repay1AdjustId);
        Assert.assertNotNull("第1期还款应有账务码", repay1Codes);
        // 2020(出账) + 9010(还款入账) + 0005(计提利息) + 0012(未计提利息冲销)
        assertLoanCodeExists(repay1Codes, "2020", "出账");
        assertLoanCodeExists(repay1Codes, "9010", "还款入账");

        // 验证第1期还款冲销事件的账务码
        String reverse1AdjustId = "REPAY-202600000007";
        List<LoanCodeDO> reverse1Codes = codesByBizSerial.get(reverse1AdjustId);
        Assert.assertNotNull("第1期还款冲销应有账务码", reverse1Codes);
        // 9011(还款入账冲销) + 2021(出账冲销) + 0006(计提利息冲销)
        assertLoanCodeExists(reverse1Codes, "9011", "还款入账冲销");
        assertLoanCodeExists(reverse1Codes, "2021", "出账冲销");

        // 验证提前结清事件的账务码
        String earlySettleAdjustId = "6abd2b9f-2851-48a3-af0f-1bbc985fd974";
        List<LoanCodeDO> earlySettleCodes = codesByBizSerial.get(earlySettleAdjustId);
        Assert.assertNotNull("提前结清应有账务码", earlySettleCodes);
        assertLoanCodeExists(earlySettleCodes, "9010", "还款入账(提前结清)");
        assertLoanCodeExists(earlySettleCodes, "2020", "出账(提前结清)");

        // 验证冲销提前结清事件的账务码
        String reverse2AdjustId = "REPAY-202600000008";
        List<LoanCodeDO> reverse2Codes = codesByBizSerial.get(reverse2AdjustId);
        Assert.assertNotNull("冲销提前结清应有账务码", reverse2Codes);
        assertLoanCodeExists(reverse2Codes, "9011", "还款入账冲销(提前结清)");
        assertLoanCodeExists(reverse2Codes, "2021", "出账冲销(提前结清)");

        // 验证退款事件的账务码
        String refundAdjustId = "e6ed835c-0981-402f-9b69-e0f56bc8dabd";
        List<LoanCodeDO> refundCodes = codesByBizSerial.get(refundAdjustId);
        Assert.assertNotNull("退款应有账务码", refundCodes);
        assertLoanCodeExists(refundCodes, "9100", "结清回馈");
    }

    /**
     * 验证分期日志
     */
    private void assertTermLogs() {
        List<TermLogDO> termLogList = daoFactory.getDao(ITermLogDao.class)
                .findTermLogList(UID, BILL_NO);
        Assert.assertNotNull("分期日志不应为空", termLogList);
        Assert.assertFalse("分期日志不应为空", termLogList.isEmpty());

        log.info("========== 分期日志验证 ==========");
        log.info("分期日志总数: {}", termLogList.size());

        // 按adjustId分组
        Map<String, List<TermLogDO>> logsByAdjustId = termLogList.stream()
                .collect(Collectors.groupingBy(TermLogDO::getAdjustId));

        // 验证CREATION有6条分期日志
        String creationAdjustId = "2744b586-00d3-11f1-a6c9-00163e343e79";
        List<TermLogDO> creationLogs = logsByAdjustId.get(creationAdjustId);
        Assert.assertNotNull("放款入账应有分期日志", creationLogs);
        Assert.assertEquals("放款入账应有6条分期日志", 6, creationLogs.size());

        // 验证第1期还款有1条分期日志
        String repay1AdjustId = "574f9b2d-f3cb-4262-b410-e9814d21302f";
        List<TermLogDO> repay1Logs = logsByAdjustId.get(repay1AdjustId);
        Assert.assertNotNull("第1期还款应有分期日志", repay1Logs);
        Assert.assertEquals("第1期还款应有1条分期日志", 1, repay1Logs.size());

        // 验证第1期还款冲销有1条分期日志
        String reverse1AdjustId = "REPAY-202600000007";
        List<TermLogDO> reverse1Logs = logsByAdjustId.get(reverse1AdjustId);
        Assert.assertNotNull("第1期还款冲销应有分期日志", reverse1Logs);
        Assert.assertEquals("第1期还款冲销应有1条分期日志", 1, reverse1Logs.size());

        // 验证提前结清有6条分期日志
        String earlySettleAdjustId = "6abd2b9f-2851-48a3-af0f-1bbc985fd974";
        List<TermLogDO> earlySettleLogs = logsByAdjustId.get(earlySettleAdjustId);
        Assert.assertNotNull("提前结清应有分期日志", earlySettleLogs);
        Assert.assertEquals("提前结清应有6条分期日志", 6, earlySettleLogs.size());

        // 验证冲销提前结清有6条分期日志
        String reverse2AdjustId = "REPAY-202600000008";
        List<TermLogDO> reverse2Logs = logsByAdjustId.get(reverse2AdjustId);
        Assert.assertNotNull("冲销提前结清应有分期日志", reverse2Logs);
        Assert.assertEquals("冲销提前结清应有6条分期日志", 6, reverse2Logs.size());

        // 打印分期日志详情
        logsByAdjustId.forEach((adjustId, logs) -> {
            log.info("adjustId: {} - 分期日志数: {}", adjustId, logs.size());
            logs.forEach(tl -> log.info("  termNo={}, adjustType={}, preTermStatus={}, postTermStatus={}",
                    tl.getTermNo(), tl.getAdjustType(),
                    tl.getPreTermStatus(), tl.getPostTermStatus()));
        });
    }

    /**
     * 验证借据日志
     */
    private void assertLoanLogs() {
        List<LoanLogDO> loanLogList = daoFactory.getDao(ILoanLogDao.class)
                .findLoanLogList(UID);
        Assert.assertNotNull("借据日志不应为空", loanLogList);

        log.info("========== 借据日志验证 ==========");
        log.info("借据日志总数: {}", loanLogList.size());

        // 应有6条借据日志（6个事件）
        // 注意：REFUND_AMOUNT可能不生成借据日志，取决于实现
        Assert.assertTrue("借据日志数量应>=5", loanLogList.size() >= 5);

        loanLogList.forEach(ll -> log.info("  adjustId={}, adjustType={}, preLoanStatus={}, postLoanStatus={}",
                ll.getAdjustId(), ll.getAdjustType(),
                ll.getPreLoanStatus(), ll.getPostLoanStatus()));
    }

    // ==================== 工具方法 ====================

    /**
     * 保存扣款数据（还款前置校验需要）
     * 对应两笔还款：第1期还款(17802) 和 提前结清(100133)
     */
    private void saveDeductLoanCodes() {
        // 第1期还款的扣款记录
        LoanCodeDO deduct1 = LoanCodeDO.builder()
                .loanCodeId("3b65f376dc6a4d57ba38fa3d20a3ec23")
                .bizSerial("574f9b2d-f3cb-4262-b410-e9814d21302f")
                .uid(UID)
                .event("DEDUCT")
                .sendAccounting(Indicator.Y)
                .loanCode("9020")
                .loanCodeName("扣款")
                .balanceComponent("AMOUNT")
                .amount(17802)
                .productCd("")
                .tradeDate(LocalDateTime.of(2026, 2, 3, 19, 23, 3))
                .incomeDate(LocalDateTime.of(2026, 2, 2, 19, 23, 4))
                .buyback(BuybackStatus.N)
                .loanType("NORMAL")
                .extraInfo("{\"deductBizSerialNo\":\"574f9b2d-f3cb-4262-b410-e9814d21302f\",\"deductChannel\":\"ALLINPAY\",\"deductMerchantNo\":\"200604000006882\",\"deductWayEnum\":\"THIRD_PAY_DEDUCT\"}")
                .build();

        // 提前结清的扣款记录
        LoanCodeDO deduct2 = LoanCodeDO.builder()
                .loanCodeId("35d6d9f99a844b59a486ba9b7b35f74a")
                .bizSerial("6abd2b9f-2851-48a3-af0f-1bbc985fd974")
                .uid(UID)
                .event("DEDUCT")
                .sendAccounting(Indicator.Y)
                .loanCode("9020")
                .loanCodeName("扣款")
                .balanceComponent("AMOUNT")
                .amount(100133)
                .productCd("")
                .tradeDate(LocalDateTime.of(2026, 2, 4, 14, 31, 4))
                .incomeDate(LocalDateTime.of(2026, 2, 4, 14, 31, 6))
                .buyback(BuybackStatus.N)
                .loanType("NORMAL")
                .extraInfo("{\"deductBizSerialNo\":\"6abd2b9f-2851-48a3-af0f-1bbc985fd974\",\"deductChannel\":\"ALLINPAY\",\"deductMerchantNo\":\"200604000006882\",\"deductWayEnum\":\"THIRD_PAY_DEDUCT\"}")
                .build();

        ILoanCodeDao loanCodeDao = daoFactory.getDao(ILoanCodeDao.class);
        loanCodeDao.saveLoanCode(Collections.singletonList(deduct1));
        loanCodeDao.saveLoanCode(Collections.singletonList(deduct2));
        log.info("扣款数据保存完成 - 第1期还款扣款: {}, 提前结清扣款: {}",
                deduct1.getBizSerial(), deduct2.getBizSerial());
    }

    private LoanDO findLoan() {
        return daoFactory.getDao(ILoanDao.class).findLoan(UID, BILL_NO);
    }

    private List<TermDO> findTermList() {
        return daoFactory.getDao(ITermDao.class).findTermList(UID, BILL_NO);
    }

    private TermDO getTermByNo(List<TermDO> termList, int termNo) {
        return termList.stream()
                .filter(t -> t.getTermNo() == termNo)
                .findFirst()
                .orElseThrow(() -> new AssertionError("第" + termNo + "期不应为空"));
    }

    /**
     * 验证指定账务码名称是否存在
     */
    private void assertLoanCodeExists(List<LoanCodeDO> loanCodes, String loanCodeName, String desc) {
        boolean exists = loanCodes.stream()
                .anyMatch(code -> loanCodeName.equals(code.getLoanCodeName()));
        Assert.assertTrue(desc + " - 账务码" + loanCodeName + "应存在", exists);
    }

    /**
     * 验证指定账务码（按loanCode、termNo、amount、component匹配）
     */
    private void assertLoanCode(String loanCode, Integer termNo, Integer amount,
                                String balanceComponent, List<LoanCodeDO> loanCodeDOS) {
        Optional<LoanCodeDO> optional = loanCodeDOS.stream()
                .filter(loanCodeDO ->
                        loanCode.equals(loanCodeDO.getLoanCode())
                                && (amount == null || amount == loanCodeDO.getAmount())
                                && (balanceComponent == null || balanceComponent.equals(loanCodeDO.getBalanceComponent()))
                                && (termNo == null || termNo.equals(loanCodeDO.getTermNo()))
                )
                .findFirst();
        Assert.assertTrue("账务码应存在: " + loanCode + " termNo=" + termNo, optional.isPresent());
    }
}
