package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.dal.dao.IAccountDao;
import cn.caijiajia.loancore.dal.dao.domain.AccountDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.AccountEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.AccountRepository;
import cn.caijiajia.loancore.dal.dao.mapper.AccountMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/9/2.
 */
@Component
public class AccountDaoImpl implements IAccountDao {

    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    private AccountRepository accountRepository;

    @Override
    public void save(AccountDO account) {
        final AccountEntity accountEntity = AccountMapper.INSTANCE.convertAccount(account);
        if (accountEntity.getId() != null) {
            accountRepository.updateEntity(em, accountEntity, AccountEntity.class);
        } else {
            accountRepository.save(accountEntity);
        }
    }

    @Override
    public List<AccountDO> findAccountList(String uid) {
        final List<AccountEntity> accountEntityList = accountRepository.findByUid(uid);
        return AccountMapper.INSTANCE.convertAccountDomain(accountEntityList);
    }

    @Override
    public AccountDO findAccountByLoanAcctNo(String uid, String loanAcctNo) {
        final AccountEntity accountEntity = accountRepository.findByUidAndAccountNo(uid, loanAcctNo);
        return AccountMapper.INSTANCE.convertAccountDomain(accountEntity);
    }

    @Override
    public AccountDO findAccountByAccountId(String uid, String accountId) {
        final AccountEntity accountEntity = accountRepository.findByUidAndAccountId(uid, accountId);
        return AccountMapper.INSTANCE.convertAccountDomain(accountEntity);
    }

    @Override
    public List<AccountDO> findAccountList(String uid, String customerNo) {
        final List<AccountEntity> accountEntityList = accountRepository.findByUidAndCustomerNo(uid, customerNo);
        return AccountMapper.INSTANCE.convertAccountDomain(accountEntityList);
    }

    @Override
    public void deleteAccount(AccountDO accountDO) {
        throw new UnsupportedOperationException();
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }
}
