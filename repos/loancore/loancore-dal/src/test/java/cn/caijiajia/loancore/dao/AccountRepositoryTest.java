package cn.caijiajia.loancore.dao;

import cn.caijiajia.BaseTest;
import cn.caijiajia.loancore.common.type.AccountStatus;
import cn.caijiajia.loancore.common.type.OverDueStage;
import cn.caijiajia.loancore.dal.dao.IAccountDao;
import cn.caijiajia.loancore.dal.dao.domain.AccountDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import org.apache.shardingsphere.shardingjdbc.jdbc.core.datasource.ShardingDataSource;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.PlatformTransactionManager;

import javax.annotation.Resource;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.time.LocalDate;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/7/19.
 */
public class AccountRepositoryTest extends BaseTest {

    @Autowired
    private DaoFactory daoFactory;
    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Resource(name = "shardingDataSource1")
    private ShardingDataSource ds;
    @Resource(name = "transactionManager")
    private PlatformTransactionManager dstManager;

    @Test
    public void testSaveAccount() {

        final IAccountDao accountDao = daoFactory.getDao(IAccountDao.class);

        final AccountDO accountByLoanAcctNo = accountDao.findAccountByLoanAcctNo("uid333", "customer3331111");

        if (accountByLoanAcctNo == null) {
            AccountDO account = new AccountDO();
            account.setUid("uid333");
            account.setCustomerNo("customer333");
            account.setAccountId("CASH");
            account.setAccountNo("customer3331111");
            account.setAccountStatus(AccountStatus.N);
            account.setOpenDate(LocalDate.now());
            account.setOverdueStage(OverDueStage.M0);
            account.setHstMaxOverdueStage(OverDueStage.M0);
            accountDao.save(account);
        }

        System.out.println(accountByLoanAcctNo);

        accountByLoanAcctNo.setOverdueDays(2);
        accountDao.save(accountByLoanAcctNo);

    }

}
