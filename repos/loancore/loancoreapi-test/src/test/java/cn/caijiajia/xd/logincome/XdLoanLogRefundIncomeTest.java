package cn.caijiajia.xd.logincome;

import cn.caijiajia.ConfigMockUtil;
import cn.caijiajia.DataFileUtil;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.processor.account.AccountConfigProcessor;
import cn.caijiajia.loancore.component.processor.lend.LendConfigProcessor;
import cn.caijiajia.loancore.component.service.LoanSyncService;
import cn.caijiajia.loancore.dal.dao.ILoanCodeDao;
import cn.caijiajia.loancore.dal.dao.ILoanDao;
import cn.caijiajia.loancore.dal.dao.ILoanLogDao;
import cn.caijiajia.loancore.dal.dao.ITermExtDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanLogDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanLogSyncTaskDO;
import cn.caijiajia.loancore.dal.dao.domain.TermExtDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.xd.XdBaseTest;
import cn.caijiajia.xd.XdDaoTestExtService;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.List;
import java.util.Optional;

/**
 * 小贷LoanLog应退入账测试
 *
 * @author wangzhicheng
 **/
public class XdLoanLogRefundIncomeTest extends XdBaseTest {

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
     * 账务流水同步——应退事件入账
     */
    @Test
    public void refundLogIncome(){
        // 放款入账
        LoanLogSyncTaskDO syncTask = DataFileUtil.readFile("logincome/lend/lend3.json", LoanLogSyncTaskDO.class);
        this.initAndClean(
                syncTask.getUid(),
                "XDP20251212000001",
                syncTask.getLoanLog().getAssetId(),
                syncTask.getLoanLog().getChannel(),
                syncTask.getLoanLog().getProductCd()
        );
        loanSyncService.logSyncIncome(syncTask);
        // 应退
        LoanLogSyncTaskDO syncTask1 = DataFileUtil.readFile("logincome/refund/refund.json", LoanLogSyncTaskDO.class);
        loanSyncService.logSyncIncome(syncTask1);

        String uid = syncTask1.getUid();
        String billNo = syncTask1.getBillNo();
        String expectedRefundedAmount = String.valueOf(syncTask1.getLoanLog().getRefundedAmount());

        LoanDO loan = daoFactory.getDao(ILoanDao.class).findLoan(uid, billNo);
        Assert.assertNotNull(loan);
        Assert.assertEquals(expectedRefundedAmount, loan.getSchRefundAmt().toString());

        LoanLogDO loanLog = daoFactory.getDao(ILoanLogDao.class)
                .findLoanLog(
                        syncTask1.getUid(),
                        syncTask1.getBillNo(),
                        syncTask1.getAdjustId()
                );
        Assert.assertNotNull(loanLog);
        Assert.assertEquals(String.valueOf(syncTask1.getLoanLog().getRefundedAmount()), String.valueOf(loanLog.getRefundedAmount()));

        // 检查TC
        List<LoanCodeDO> loanCodeDOS = daoFactory.getDao(ILoanCodeDao.class).findByUidBizSerial(syncTask.getUid(), syncTask1.getLoanLog().getAdjustId());
        assertLoanCode("9100", null, 133, "REFUND", loanCodeDOS);
    }

    /**
     * 账务流水同步——实退事件入账
     */
    @Test
    public void refundedLogIncome(){
        // 放款入账
        LoanLogSyncTaskDO syncTask = DataFileUtil.readFile("logincome/lend/lend3.json", LoanLogSyncTaskDO.class);
        this.initAndClean(
                syncTask.getUid(),
                "XDP20251212000001",
                syncTask.getLoanLog().getAssetId(),
                syncTask.getLoanLog().getChannel(),
                syncTask.getLoanLog().getProductCd()
        );
        loanSyncService.logSyncIncome(syncTask);
        // 实退
        LoanLogSyncTaskDO syncTask1 = DataFileUtil.readFile("logincome/refund/refunded.json", LoanLogSyncTaskDO.class);
        loanSyncService.logSyncIncome(syncTask1);

        String uid = syncTask1.getUid();
        String billNo = syncTask1.getBillNo();
        String expectedRefundedAmount = String.valueOf(syncTask1.getLoanLog().getRefundedAmount());

        LoanDO loan = daoFactory.getDao(ILoanDao.class).findLoan(uid, billNo);
        Assert.assertNotNull(loan);
        Assert.assertEquals(expectedRefundedAmount, loan.getTotRefundAmt().toString());

        LoanLogDO loanLog = daoFactory.getDao(ILoanLogDao.class)
                .findLoanLog(
                        uid,
                        billNo,
                        syncTask1.getAdjustId()
                );
        Assert.assertNotNull(loanLog);
        Assert.assertEquals(expectedRefundedAmount, String.valueOf(loanLog.getRefundedAmount()));

        List<LoanCodeDO> loanCodeDOS = daoFactory.getDao(ILoanCodeDao.class).findByUidBizSerial(syncTask.getUid(), syncTask1.getLoanLog().getAdjustId());
        assertLoanCode("9101", null, 133, "REFUNDED", loanCodeDOS);
    }

    /**
     * 账务流水同步——实退事件入账（含优惠返现利息）
     * 验证 termChangeBOS 中 termComponentChangeBOS 的已返现成分构建
     */
    @Test
    public void refundedRebatedLogIncome(){
        // 步骤1: 放款入账
        LoanLogSyncTaskDO syncTask = DataFileUtil.readFile("logincome/lend/lend3.json", LoanLogSyncTaskDO.class);
        this.initAndClean(
                syncTask.getUid(),
                "XDP20251212000001",
                syncTask.getLoanLog().getAssetId(),
                syncTask.getLoanLog().getChannel(),
                syncTask.getLoanLog().getProductCd()
        );
        loanSyncService.logSyncIncome(syncTask);

        // 步骤2: 实退（含已返现利息）
        LoanLogSyncTaskDO syncTask1 = DataFileUtil.readFile("logincome/refund/refunded_rebated.json", LoanLogSyncTaskDO.class);
        loanSyncService.logSyncIncome(syncTask1);

        String uid = syncTask1.getUid();
        String billNo = syncTask1.getBillNo();

        // 验证借据维度实退金额
        LoanDO loan = daoFactory.getDao(ILoanDao.class).findLoan(uid, billNo);
        Assert.assertNotNull(loan);
        String expectedRefundedAmount = String.valueOf(syncTask1.getLoanLog().getRefundedAmount());
        Assert.assertEquals(expectedRefundedAmount, loan.getTotRefundAmt().toString());

        // 验证借据日志
        LoanLogDO loanLog = daoFactory.getDao(ILoanLogDao.class)
                .findLoanLog(uid, billNo, syncTask1.getAdjustId());
        Assert.assertNotNull(loanLog);
        Assert.assertEquals(expectedRefundedAmount, String.valueOf(loanLog.getRefundedAmount()));

        // 验证分期扩展信息——已返现利息后值
        List<TermExtDO> termExtDOList = daoFactory.getDao(ITermExtDao.class).findTermExtList(uid, billNo);
        Assert.assertNotNull(termExtDOList);
        Assert.assertEquals(3, termExtDOList.size());

        // 第1期: 已返现利息=50
        TermExtDO termExt1 = termExtDOList.stream()
                .filter(t -> "XDCH2026010410000060300".equals(t.getTermId()))
                .findFirst().orElse(null);
        Assert.assertNotNull(termExt1);
        Assert.assertEquals(Integer.valueOf(50), termExt1.getRebatedInt());

        // 第2期: 已返现利息=50
        TermExtDO termExt2 = termExtDOList.stream()
                .filter(t -> "XDCH2026010410000060301".equals(t.getTermId()))
                .findFirst().orElse(null);
        Assert.assertNotNull(termExt2);
        Assert.assertEquals(Integer.valueOf(50), termExt2.getRebatedInt());

        // 第3期: 已返现利息=33
        TermExtDO termExt3 = termExtDOList.stream()
                .filter(t -> "XDCH2026010410000060302".equals(t.getTermId()))
                .findFirst().orElse(null);
        Assert.assertNotNull(termExt3);
        Assert.assertEquals(Integer.valueOf(33), termExt3.getRebatedInt());

        // 验证账务码 - 借据维度实退
        List<LoanCodeDO> loanCodeDOS = daoFactory.getDao(ILoanCodeDao.class)
                .findByUidBizSerial(uid, syncTask1.getLoanLog().getAdjustId());
        assertLoanCode("9101", null, 133, "REFUNDED", loanCodeDOS);
    }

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
}
