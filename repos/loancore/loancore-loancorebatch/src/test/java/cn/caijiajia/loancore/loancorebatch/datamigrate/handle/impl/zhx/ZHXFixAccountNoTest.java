package cn.caijiajia.loancore.loancorebatch.datamigrate.handle.impl.zhx;

import cn.caijiajia.BaseTest;
import cn.caijiajia.loancore.dal.dao.IAccountDao;
import cn.caijiajia.loancore.dal.dao.ILoanDao;
import cn.caijiajia.loancore.dal.dao.ITermDao;
import cn.caijiajia.loancore.dal.dao.domain.AccountDO;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * ZHXFixAccountNo 单元测试
 *
 * @author zfl
 * @date 2025-12-04
 */
public class ZHXFixAccountNoTest extends BaseTest {

    @InjectMocks
    private ZHXFixAccountNo zhxFixAccountNo;

    @Mock
    private AccountRepositoryProxy accountRepositoryProxy;

    @Mock
    private DaoFactory daoFactory;

    @Mock
    private IAccountDao accountDao;

    @Mock
    private ILoanDao loanDao;

    @Mock
    private ITermDao termDao;

    private static final String TEST_UID = "test_uid_123";
    private static final String OLD_ACCOUNT_ID = "CREDIT_GURANTEE";
    private static final String NEW_ACCOUNT_ID = "CREDIT_GUARANTEE";

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        // 模拟 DaoFactory 返回各种 DAO
        when(daoFactory.getDao(IAccountDao.class)).thenReturn(accountDao);
        when(daoFactory.getDao(ILoanDao.class)).thenReturn(loanDao);
        when(daoFactory.getDao(ITermDao.class)).thenReturn(termDao);
    }

    /**
     * 测试场景：有两条账户数据
     * - 删除 accountId 为 CREDIT_GURANTEE 的记录
     * - 将 accountId 为 CREDIT_GUARANTEE 的 account_no 后三位替换为 003
     */
    @Test
    public void testHandle_TwoAccounts() {
        // 准备测试数据
        DataMigrateDetailDO dataMigrateDetail = buildDataMigrateDetail();

        AccountDO oldAccount = buildAccount(OLD_ACCOUNT_ID, "ACC_OLD_12345");
        AccountDO newAccount = buildAccount(NEW_ACCOUNT_ID, "ACC_NEW_67890");
        List<AccountDO> accountList = Arrays.asList(oldAccount, newAccount);

        // Mock accountRepositoryProxy
        when(accountRepositoryProxy.findAccountList(TEST_UID)).thenReturn(accountList);

        // Mock loanDao 和 termDao 返回空列表
        when(loanDao.findLoanList(TEST_UID)).thenReturn(Collections.emptyList());
        when(termDao.findTermList(TEST_UID)).thenReturn(Collections.emptyList());

        // 执行测试
        zhxFixAccountNo.handle(dataMigrateDetail);

        // 验证删除旧账户
        verify(accountDao, times(1)).deleteAccount(oldAccount);

        // 验证保存新账户，且 account_no 后三位被修改为 003
        verify(accountDao, times(1)).save(argThat(account ->
            account.getAccountNo().endsWith("003")
        ));
    }

    /**
     * 测试场景：只有一条账户数据
     * - 将 accountId 更改为 CREDIT_GUARANTEE
     * - 将 account_no 后三位替换为 003
     */
    @Test
    public void testHandle_OneAccount() {
        // 准备测试数据
        DataMigrateDetailDO dataMigrateDetail = buildDataMigrateDetail();

        AccountDO account = buildAccount(OLD_ACCOUNT_ID, "ACC_OLD_12345");
        List<AccountDO> accountList = Collections.singletonList(account);

        // Mock accountRepositoryProxy
        when(accountRepositoryProxy.findAccountList(TEST_UID)).thenReturn(accountList);

        // Mock loanDao 和 termDao 返回空列表
        when(loanDao.findLoanList(TEST_UID)).thenReturn(Collections.emptyList());
        when(termDao.findTermList(TEST_UID)).thenReturn(Collections.emptyList());

        // 执行测试
        zhxFixAccountNo.handle(dataMigrateDetail);

        // 验证账户被保存，且 accountId 被修改为 CREDIT_GUARANTEE，account_no 后三位为 003
        verify(accountDao, times(1)).save(argThat(acc ->
            NEW_ACCOUNT_ID.equals(acc.getAccountId()) &&
            acc.getAccountNo().endsWith("003")
        ));

        // 验证没有调用删除方法
        verify(accountDao, never()).deleteAccount(any());
    }

    /**
     * 测试场景：没有匹配的账户数据
     */
    @Test
    public void testHandle_NoMatchingAccounts() {
        // 准备测试数据
        DataMigrateDetailDO dataMigrateDetail = buildDataMigrateDetail();

        // 返回其他类型的账户
        AccountDO otherAccount = buildAccount("OTHER_ACCOUNT_ID", "CUST_003");
        List<AccountDO> accountList = Collections.singletonList(otherAccount);

        // Mock accountRepositoryProxy
        when(accountRepositoryProxy.findAccountList(TEST_UID)).thenReturn(accountList);

        // 执行测试
        zhxFixAccountNo.handle(dataMigrateDetail);

        // 验证没有任何保存或删除操作
        verify(accountDao, never()).save(any());
        verify(accountDao, never()).deleteAccount(any());
        verify(loanDao, never()).findLoanList(anyString());
        verify(termDao, never()).findTermList(anyString());
    }

    /**
     * 测试场景：修复 cls_loan 表的 product_cd 和 product_sub_cd
     */
    @Test
    public void testHandle_FixLoanProductInfo() {
        // 准备测试数据
        DataMigrateDetailDO dataMigrateDetail = buildDataMigrateDetail();

        AccountDO account = buildAccount(NEW_ACCOUNT_ID, "ACC_NEW_12345");
        List<AccountDO> accountList = Collections.singletonList(account);

        // 准备 loan 数据
        LoanDO loan1 = buildLoan("BILL_001", OLD_ACCOUNT_ID, 12);
        LoanDO loan2 = buildLoan("BILL_002", NEW_ACCOUNT_ID, 24);
        List<LoanDO> loanList = Arrays.asList(loan1, loan2);

        // Mock
        when(accountRepositoryProxy.findAccountList(TEST_UID)).thenReturn(accountList);
        when(loanDao.findLoanList(TEST_UID)).thenReturn(loanList);
        when(termDao.findTermList(TEST_UID)).thenReturn(Collections.emptyList());

        // 执行测试
        zhxFixAccountNo.handle(dataMigrateDetail);

        // 验证 loan 被保存
        verify(loanDao, times(1)).saveAll(argThat(loans -> {
            if (loans == null || loans.size() != 2) return false;

            // 验证所有 loan 的 product_cd 都被改为 CREDIT_GUARANTEE
            boolean allProductCdCorrect = loans.stream()
                .allMatch(loan -> NEW_ACCOUNT_ID.equals(loan.getProductCd()));

            // 验证 product_sub_cd 中 OLD_ACCOUNT_ID 被替换为 NEW_ACCOUNT_ID
            boolean allProductSubCdCorrect = loans.stream()
                .allMatch(loan -> {
                    // 原始格式是 "CREDIT_GURANTEE|OLD_SUB_CD" 或 "CREDIT_GUARANTEE|OLD_SUB_CD"
                    // 应该都被替换为 "CREDIT_GUARANTEE|OLD_SUB_CD"
                    return loan.getProductSubCd().startsWith(NEW_ACCOUNT_ID) &&
                           !loan.getProductSubCd().contains(OLD_ACCOUNT_ID);
                });

            return allProductCdCorrect && allProductSubCdCorrect;
        }));
    }

    /**
     * 测试场景：修复 cls_term 表的 product_cd 和 product_sub_cd
     */
    @Test
    public void testHandle_FixTermProductInfo() {
        // 准备测试数据
        DataMigrateDetailDO dataMigrateDetail = buildDataMigrateDetail();

        AccountDO account = buildAccount(NEW_ACCOUNT_ID, "ACC_NEW_12345");
        List<AccountDO> accountList = Collections.singletonList(account);

        // 准备 loan 数据
        LoanDO loan1 = buildLoan("BILL_001", OLD_ACCOUNT_ID, 12);
        List<LoanDO> loanList = Collections.singletonList(loan1);

        // 准备 term 数据
        TermDO term1 = buildTerm("TERM_001", "BILL_001", OLD_ACCOUNT_ID);
        TermDO term2 = buildTerm("TERM_002", "BILL_001", OLD_ACCOUNT_ID);
        List<TermDO> termList = Arrays.asList(term1, term2);

        // Mock
        when(accountRepositoryProxy.findAccountList(TEST_UID)).thenReturn(accountList);
        when(loanDao.findLoanList(TEST_UID)).thenReturn(loanList);
        when(termDao.findTermList(TEST_UID)).thenReturn(termList);

        // 执行测试
        zhxFixAccountNo.handle(dataMigrateDetail);

        // 验证 term 被保存
        verify(termDao, times(1)).saveAll(argThat(terms -> {
            if (terms == null || terms.size() != 2) return false;

            // 验证所有 term 的 product_cd 都被改为 CREDIT_GUARANTEE
            boolean allProductCdCorrect = terms.stream()
                .allMatch(term -> NEW_ACCOUNT_ID.equals(term.getProductCd()));

            // 验证 product_sub_cd 中 OLD_ACCOUNT_ID 被替换为 NEW_ACCOUNT_ID
            boolean allProductSubCdCorrect = terms.stream()
                .allMatch(term -> {
                    return term.getProductSubCd().startsWith(NEW_ACCOUNT_ID) &&
                           !term.getProductSubCd().contains(OLD_ACCOUNT_ID);
                });

            return allProductCdCorrect && allProductSubCdCorrect;
        }));
    }

    /**
     * 测试场景：账户数量超过2条（异常情况）
     */
    @Test
    public void testHandle_MoreThanTwoAccounts() {
        // 准备测试数据
        DataMigrateDetailDO dataMigrateDetail = buildDataMigrateDetail();

        AccountDO account1 = buildAccount(OLD_ACCOUNT_ID, "CUST_001");
        AccountDO account2 = buildAccount(NEW_ACCOUNT_ID, "CUST_002");
        AccountDO account3 = buildAccount(NEW_ACCOUNT_ID, "CUST_003");
        List<AccountDO> accountList = Arrays.asList(account1, account2, account3);

        // Mock
        when(accountRepositoryProxy.findAccountList(TEST_UID)).thenReturn(accountList);
        when(loanDao.findLoanList(TEST_UID)).thenReturn(Collections.emptyList());
        when(termDao.findTermList(TEST_UID)).thenReturn(Collections.emptyList());

        // 执行测试
        zhxFixAccountNo.handle(dataMigrateDetail);

        // 验证没有进行账户修改操作（因为数量异常）
        verify(accountDao, never()).save(any());
        verify(accountDao, never()).deleteAccount(any());
    }

    /**
     * 测试场景：customer_no 长度不足3位的边界情况
     */
    @Test
    public void testHandle_ShortAccountNo() {
        // 准备测试数据
        DataMigrateDetailDO dataMigrateDetail = buildDataMigrateDetail();

        AccountDO account = buildAccount(OLD_ACCOUNT_ID, "AB"); // 只有2位
        List<AccountDO> accountList = Collections.singletonList(account);

        // Mock
        when(accountRepositoryProxy.findAccountList(TEST_UID)).thenReturn(accountList);
        when(loanDao.findLoanList(TEST_UID)).thenReturn(Collections.emptyList());
        when(termDao.findTermList(TEST_UID)).thenReturn(Collections.emptyList());

        // 执行测试
        zhxFixAccountNo.handle(dataMigrateDetail);

        // 验证账户被保存，但 account_no 不应该被修改（因为长度不足3位）
        verify(accountDao, times(1)).save(argThat(acc ->
            NEW_ACCOUNT_ID.equals(acc.getAccountId()) &&
            "AB".equals(acc.getAccountNo()) // account_no 保持不变
        ));
    }

    // ==================== 辅助方法 ====================

    /**
     * 构建测试用的 DataMigrateDetailDO
     */
    private DataMigrateDetailDO buildDataMigrateDetail() {
        DataMigrateDetailDO detail = new DataMigrateDetailDO();
        detail.setUid(TEST_UID);
        return detail;
    }

    /**
     * 构建测试用的 AccountDO
     * @param accountId 账户ID
     * @param accountNo 账户号
     */
    private AccountDO buildAccount(String accountId, String accountNo) {
        AccountDO account = new AccountDO();
        account.setUid(TEST_UID);
        account.setAccountId(accountId);
        account.setAccountNo(accountNo);
        account.setCustomerNo("CUST_" + accountId);
        return account;
    }

    /**
     * 构建测试用的 LoanDO
     */
    private LoanDO buildLoan(String billNo, String productCd, Integer loanTerm) {
        LoanDO loan = new LoanDO();
        loan.setUid(TEST_UID);
        loan.setBillNo(billNo);
        loan.setProductCd(productCd);
        loan.setLoanTerm(loanTerm);
        loan.setProductSubCd(productCd + "|OLD_SUB_CD");
        return loan;
    }

    /**
     * 构建测试用的 TermDO
     */
    private TermDO buildTerm(String termId, String billNo, String productCd) {
        TermDO term = new TermDO();
        term.setUid(TEST_UID);
        term.setTermId(termId);
        term.setBillNo(billNo);
        term.setProductCd(productCd);
        term.setProductSubCd(productCd + "|OLD_SUB_CD");
        return term;
    }
}
