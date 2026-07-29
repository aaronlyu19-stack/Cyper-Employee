package cn.caijiajia.xd.logincome;

import cn.caijiajia.ConfigMockUtil;
import cn.caijiajia.DataFileUtil;
import cn.caijiajia.LoanCheckData;
import cn.caijiajia.LoanCodeCheck;
import cn.caijiajia.loancore.common.dto.TermLogDTO;
import cn.caijiajia.loancore.common.req.LendIncomeReq;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.loancore.common.type.TermStatus;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.processor.account.AccountConfigProcessor;
import cn.caijiajia.loancore.component.processor.lend.LendConfigProcessor;
import cn.caijiajia.loancore.component.service.LoanSyncService;
import cn.caijiajia.loancore.dal.dao.ILoanCodeDao;
import cn.caijiajia.loancore.dal.dao.ITermDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanLogSyncTaskDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.xd.XdBaseTest;
import cn.caijiajia.xd.XdDaoTestExtService;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 小贷LoanLog入账测试
 *
 * @author wangzhicheng
 **/
public class XdLoanLogIncomeServiceTest extends XdBaseTest {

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
        Mockito.when(parameterGatewayProxy.getAccountConfig(Mockito.any())).thenAnswer(it -> ConfigMockUtil.buildAccountConfig(Indicator.N));
        Mockito.when(parameterGatewayProxy.getLendConfig(Mockito.any())).thenAnswer(it -> ConfigMockUtil.buildLendRechargeWithNoGuarantee());
        Mockito.when(parameterGatewayProxy.getRepayConfig(Mockito.any())).thenAnswer(it -> ConfigMockUtil.buildRepayConfig());
        lendConfigProcessor.setParameterGatewayProxy(parameterGatewayProxy);
        accountConfigProcessor.setParameterGatewayProxy(parameterGatewayProxy);
    }

    /**
     * 账务流水同步——放款入账
     * 常规场景：无优惠券使用、无优惠券返现
     */
    @Test
    public void logLendIncome() {
        LoanLogSyncTaskDO syncTask = DataFileUtil.readFile("logincome/lend/lend.json", LoanLogSyncTaskDO.class);
        this.initAndClean(
                syncTask.getUid(),
                "XDP20251212000001",
                syncTask.getLoanLog().getAssetId(),
                syncTask.getLoanLog().getChannel(),
                syncTask.getLoanLog().getProductCd()
        );
        loanSyncService.logSyncIncome(syncTask);
        Map<Integer, BigDecimal> principalMap = syncTask.getTermLog().stream().collect(Collectors.toMap(TermLogDTO::getTermNo, TermLogDTO::getPostOrigSchdPrin));
        Map<Integer, BigDecimal> interestMap = syncTask.getTermLog().stream().collect(Collectors.toMap(TermLogDTO::getTermNo, TermLogDTO::getPostOrigSchdInt));
        Map<Integer, BigDecimal> origInterestMap = syncTask.getTermLog().stream().collect(Collectors.toMap(TermLogDTO::getTermNo, TermLogDTO::getPostOrigSchdInt));
        // 通用Assert
        assertLoanData(
                syncTask.getUid(),
                syncTask.getBillNo(),
                syncTask.getLoanLog().getProductCd(),
                syncTask.getLoanLog().getBank(),
                syncTask.getLoanLog().getAssetId(),
                syncTask.getLoanLog().getChannel(),
                syncTask.getLoanLog().getLoanPrin(),
                syncTask.getLoanLog().getLoanTerm(),
                syncTask.getLoanLog().getIntRate(),
                syncTask.getAdjustId(),
                principalMap,
                interestMap,
                origInterestMap
        );
    }

    /**
     * 账务流水同步——放款入账
     * 优惠券应返现
     */
    @Test
    public void logLendIncome2(){
        LoanLogSyncTaskDO syncTask = DataFileUtil.readFile("logincome/lend/lend2.json", LoanLogSyncTaskDO.class);
        this.initAndClean(
                syncTask.getUid(),
                "XDP20251212000001",
                syncTask.getLoanLog().getAssetId(),
                syncTask.getLoanLog().getChannel(),
                syncTask.getLoanLog().getProductCd()
        );
        loanSyncService.logSyncIncome(syncTask);
        Map<Integer, BigDecimal> principalMap = syncTask.getTermLog().stream().collect(Collectors.toMap(TermLogDTO::getTermNo, TermLogDTO::getPostOrigSchdPrin));
        Map<Integer, BigDecimal> interestMap = syncTask.getTermLog().stream().collect(Collectors.toMap(TermLogDTO::getTermNo, TermLogDTO::getPostOrigSchdInt));
        Map<Integer, BigDecimal> origInterestMap = syncTask.getTermLog().stream().collect(Collectors.toMap(TermLogDTO::getTermNo, TermLogDTO::getPostOrigSchdInt));
        assertLoanData(
                syncTask.getUid(),
                syncTask.getBillNo(),
                syncTask.getLoanLog().getProductCd(),
                syncTask.getLoanLog().getBank(),
                syncTask.getLoanLog().getAssetId(),
                syncTask.getLoanLog().getChannel(),
                syncTask.getLoanLog().getLoanPrin(),
                syncTask.getLoanLog().getLoanTerm(),
                syncTask.getLoanLog().getIntRate(),
                syncTask.getAdjustId(),
                principalMap,
                interestMap,
                origInterestMap
        );
        List<LoanCodeDO> loanCodeDOS = daoFactory.getDao(ILoanCodeDao.class).findByUidBizSerial(syncTask.getUid(), syncTask.getLoanLog().getAdjustId());
        assertLoanCode("3200", null, 5028, "AMOUNT", loanCodeDOS);
        assertLoanCode("3206", 1,2999, "LEGAL_INTEREST", loanCodeDOS);
        assertLoanCode("3206", 2,2029, "LEGAL_INTEREST", loanCodeDOS);
    }

    /**
     * 账务流水同步——放款入账
     * 优惠券利息减免
     */
    @Test
    public void logLendIncome3(){
        LoanLogSyncTaskDO syncTask = DataFileUtil.readFile("logincome/lend/lend3.json", LoanLogSyncTaskDO.class);
        this.initAndClean(
                syncTask.getUid(),
                "XDP20251212000001",
                syncTask.getLoanLog().getAssetId(),
                syncTask.getLoanLog().getChannel(),
                syncTask.getLoanLog().getProductCd()
        );
        loanSyncService.logSyncIncome(syncTask);
        Map<Integer, BigDecimal> principalMap = syncTask.getTermLog().stream().collect(Collectors.toMap(TermLogDTO::getTermNo, TermLogDTO::getPostSchdTotalPrin));
        Map<Integer, BigDecimal> interestMap = syncTask.getTermLog().stream().collect(Collectors.toMap(TermLogDTO::getTermNo, TermLogDTO::getPostSchdTotalInt));
        Map<Integer, BigDecimal> origInterestMap = syncTask.getTermLog().stream().collect(Collectors.toMap(TermLogDTO::getTermNo, TermLogDTO::getPostOrigSchdInt));
        // 通用Assert
        assertLoanData(
                syncTask.getUid(),
                syncTask.getBillNo(),
                syncTask.getLoanLog().getProductCd(),
                syncTask.getLoanLog().getBank(),
                syncTask.getLoanLog().getAssetId(),
                syncTask.getLoanLog().getChannel(),
                syncTask.getLoanLog().getLoanPrin(),
                syncTask.getLoanLog().getLoanTerm(),
                syncTask.getLoanLog().getIntRate(),
                syncTask.getAdjustId(),
                principalMap,
                interestMap,
                origInterestMap
        );
        // 检查TC
        List<LoanCodeDO> loanCodeDOS = daoFactory.getDao(ILoanCodeDao.class).findByUidBizSerial(syncTask.getUid(), syncTask.getLoanLog().getAdjustId());
        assertLoanCode("3200", null, 100, "AMOUNT", loanCodeDOS);
        assertLoanCode("3201", 1,100, "LEGAL_INTEREST", loanCodeDOS);
    }

    /**
     * 逾期结转事件入账
     */
    @Test
    public void shiftExceedStatusTest(){
        LoanLogSyncTaskDO syncTask = DataFileUtil.readFile("logincome/lend/lend2.json", LoanLogSyncTaskDO.class);
        this.initAndClean(
                syncTask.getUid(),
                "XDP20251212000001",
                syncTask.getLoanLog().getAssetId(),
                syncTask.getLoanLog().getChannel(),
                syncTask.getLoanLog().getProductCd()
        );
        loanSyncService.logSyncIncome(syncTask);
        LoanLogSyncTaskDO syncTask1 = DataFileUtil.readFile("logincome/shift_exceed_status/shiftExceedStatus.json", LoanLogSyncTaskDO.class);
        loanSyncService.logSyncIncome(syncTask1);
    }

    /**
     * 出息出费事件入账
     */
    @Test
    public void interestAndLateFeeTest(){
        LoanLogSyncTaskDO syncTask = DataFileUtil.readFile("logincome/lend/lend2.json", LoanLogSyncTaskDO.class);
        this.initAndClean(
                syncTask.getUid(),
                "XDP20251212000001",
                syncTask.getLoanLog().getAssetId(),
                syncTask.getLoanLog().getChannel(),
                syncTask.getLoanLog().getProductCd()
        );
        loanSyncService.logSyncIncome(syncTask);
        LoanLogSyncTaskDO syncTask1 = DataFileUtil.readFile("logincome/lend/interestAndLateFee.json", LoanLogSyncTaskDO.class);
        loanSyncService.logSyncIncome(syncTask1);
        // check LoanCode
        List<LoanCodeDO> loanCodeDOS = daoFactory.getDao(ILoanCodeDao.class).findByUidBizSerial(syncTask.getUid(), syncTask1.getLoanLog().getAdjustId());
        assertLoanCode("2010", 1,100, "PENALTY", loanCodeDOS);
        ITermDao termDao = daoFactory.getDao(ITermDao.class);
        TermDO term = termDao.findTerm(syncTask1.getUid(), "XDCH2026010310000080300");
        Assert.assertNotNull(term);
        Assert.assertEquals("100", String.valueOf(term.getOrigSchdPen()));
        Assert.assertEquals("100", String.valueOf(term.getSchdTotalPen()));
        Assert.assertEquals("100", String.valueOf(term.getUnpaidPen()));
    }

    /**
     * 放款冲销事件入账
     * 优惠券应返现场景
     */
    @Test
    public void orderLendReverseTest(){
        // 先执行放款入账
        LoanLogSyncTaskDO syncTask = DataFileUtil.readFile("logincome/lend/lend2.json", LoanLogSyncTaskDO.class);
        this.initAndClean(
                syncTask.getUid(),
                "XDP20251212000001",
                syncTask.getLoanLog().getAssetId(),
                syncTask.getLoanLog().getChannel(),
                syncTask.getLoanLog().getProductCd()
        );
        loanSyncService.logSyncIncome(syncTask);
        // 执行放款冲销
        LoanLogSyncTaskDO reverseSyncTask = DataFileUtil.readFile("logincome/lend/orderLendReverse.json", LoanLogSyncTaskDO.class);
        loanSyncService.logSyncIncome(reverseSyncTask);
        // 校验每期 term 数据：termStatus=R，应还和未还成分后值为0
        LoanCheckData loanCheckData = daoTestExtService.findLoanCheckData(syncTask.getUid());
        String billNo = syncTask.getBillNo();
        int loanTerm = syncTask.getLoanLog().getLoanTerm();
        for (int termNo = 1; termNo <= loanTerm; termNo++) {
            loanCheckData.checkTerm(
                    billNo,
                    termNo,
                    TermStatus.R,
                    0,  // schdTotalPrin
                    0,  // schdTotalInt
                    0,  // unpaidPrin
                    0,  // unpaidInt
                    0,  // paidPrin
                    0   // paidInt
            );
        }
        // 校验 termLog 冲销数据
        for (TermLogDTO termLog : reverseSyncTask.getTermLog()) {
            loanCheckData.checkTermLog(
                    billNo,
                    termLog.getTermNo(),
                    reverseSyncTask.getAdjustId(),
                    TermStatus.R,
                    0,  // schdTotalPrin
                    0,  // schdTotalInt
                    0,  // unpaidPrin
                    0,  // unpaidInt
                    0,  // paidPrin
                    0   // paidInt
            );
        }
    }

    /**
     * 放款冲销事件入账
     * 优惠券利息减免场景
     */
    @Test
    public void orderLendReverse3Test(){
        // 先执行放款入账
        LoanLogSyncTaskDO syncTask = DataFileUtil.readFile("logincome/lend/lend3.json", LoanLogSyncTaskDO.class);
        this.initAndClean(
                syncTask.getUid(),
                "XDP20251212000001",
                syncTask.getLoanLog().getAssetId(),
                syncTask.getLoanLog().getChannel(),
                syncTask.getLoanLog().getProductCd()
        );
        loanSyncService.logSyncIncome(syncTask);
        // 执行放款冲销
        LoanLogSyncTaskDO reverseSyncTask = DataFileUtil.readFile("logincome/lend/orderLendReverse3.json", LoanLogSyncTaskDO.class);
        loanSyncService.logSyncIncome(reverseSyncTask);
        // 校验每期 term 数据：termStatus=R，应还和未还成分后值为0
        LoanCheckData loanCheckData = daoTestExtService.findLoanCheckData(syncTask.getUid());
        String billNo = syncTask.getBillNo();
        int loanTerm = syncTask.getLoanLog().getLoanTerm();
        for (int termNo = 1; termNo <= loanTerm; termNo++) {
            loanCheckData.checkTerm(
                    billNo,
                    termNo,
                    TermStatus.R,
                    0,  // schdTotalPrin
                    0,  // schdTotalInt
                    0,  // unpaidPrin
                    0,  // unpaidInt
                    0,  // paidPrin
                    0   // paidInt
            );
        }
        // 校验 termLog 冲销数据
        for (TermLogDTO termLog : reverseSyncTask.getTermLog()) {
            loanCheckData.checkTermLog(
                    billNo,
                    termLog.getTermNo(),
                    reverseSyncTask.getAdjustId(),
                    TermStatus.R,
                    0,  // schdTotalPrin
                    0,  // schdTotalInt
                    0,  // unpaidPrin
                    0,  // unpaidInt
                    0,  // paidPrin
                    0   // paidInt
            );
        }
    }

    /**
     * 断言 LoanCode 数据
     *
     * @param loanCode 贷款代码
     * @param termNo 期数，为空则不按期数过滤
     * @param amount 金额
     * @param balanceComponent 余额组件类型
     * @param loanCodeDOS LoanCode 列表
     */
    private void assertLoanCode(String loanCode,
                                Integer termNo,
                                int amount,
                                String balanceComponent,
                                List<LoanCodeDO> loanCodeDOS) {
        Optional<LoanCodeDO> optional = loanCodeDOS
                .stream()
                .filter(loanCodeDO ->
                        loanCode.equals(loanCodeDO.getLoanCode())
                                && amount == loanCodeDO.getAmount()
                                && balanceComponent.equals(loanCodeDO.getBalanceComponent())
                                && (termNo == null || termNo.equals(loanCodeDO.getTermNo()))
                )
                .findFirst();
        Assert.assertTrue(optional.isPresent());
    }

    private void assertLoanData(String uid,
                                String billNo,
                                String productCd,
                                String bank,
                                String assetId,
                                String channel,
                                Integer loanPrincipal,
                                Integer loanTerm,
                                BigDecimal riskIntRate,
                                String adjustId,
                                Map<Integer, BigDecimal> principalMap,
                                Map<Integer, BigDecimal> interestMap,
                                Map<Integer, BigDecimal> origInterestMap
                                ) {
        LoanCheckData loanCheckData = daoTestExtService.findLoanCheckData(uid);
        loanCheckData.checkLoan(
                billNo,
                productCd,
                bank,
                assetId,
                channel,
                loanPrincipal,
                loanTerm,
                riskIntRate,
                null,
                null
        );

        loanCheckData.checkLoanLogXd(
                billNo,
                productCd,
                bank,
                assetId,
                null,
                loanPrincipal,
                loanTerm,
                riskIntRate,
                null
        );

        loanCheckData.checkLoanCode(
                billNo,
                null,
                Lists.newArrayList(
                        new LoanCodeCheck("1000", TermComponentType.PRINCIPAL, loanPrincipal),
                        new LoanCodeCheck("1100", TermComponentType.PRINCIPAL, loanPrincipal))
        );

        for (int termNo = 1; termNo <= loanTerm; termNo++){
            Integer principal = principalMap.get(termNo).intValue();
            Integer interest = interestMap.get(termNo).intValue();
            Integer origInterest = origInterestMap.get(termNo).intValue();
            loanCheckData.checkLoanCode(
                    billNo,
                    termNo,
                    Lists.newArrayList(
                            new LoanCodeCheck("1200", TermComponentType.PRINCIPAL, principal),
                            new LoanCodeCheck("1200", TermComponentType.INTEREST, origInterest))
            );
            loanCheckData.checkTerm(
                    billNo,
                    termNo,
                    TermStatus.U,
                    principal,
                    interest,
                    principal,
                    interest,
                    0,
                    0
            );
            loanCheckData.checkTermLog(
                    billNo,
                    termNo,
                    adjustId,
                    TermStatus.U,
                    principal,
                    interest,
                    principal,
                    interest,
                    0,
                    0
            );
        }
    }

}
