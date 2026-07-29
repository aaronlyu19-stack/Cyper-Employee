package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.dal.dao.IAccountDao;
import cn.caijiajia.loancore.dal.dao.domain.AccountDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.AccountConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXAccountMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.AccountPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * 小贷账户dao实现
 *
 * @author zfl
 * @date 2025/3/8 12:58
 */
@Component
public class ZHXAccountDaoImpl extends CommonBaseMapper<ZHXAccountMapper, AccountPo> implements IAccountDao {

    @Autowired
    private ZHXAccountMapper zhxAccountMapper;

    @Override
    public void save(AccountDO account) {
        if (Objects.isNull(account)) {
            return;
        }
        AccountPo accountPo = AccountConvert.INSTANCE.convertAccount(account);
        saveOrUpdate(accountPo);
    }

    @Override
    public List<AccountDO> findAccountList(String uid) {
        Condition<AccountPo> condition = new Condition<>(AccountPo.class);
        condition.and()
                .andEqual(AccountPo::getUid, uid);
        return AccountConvert.INSTANCE.convertAccountDomain(zhxAccountMapper.findAllByCondition(condition));
    }

    @Override
    public AccountDO findAccountByLoanAcctNo(String uid, String loanAcctNo) {
        Condition<AccountPo> condition = new Condition<>(AccountPo.class);
        condition.and()
                .andEqual(AccountPo::getUid, uid)
                .andEqual(AccountPo::getAccountNo, loanAcctNo);
        return AccountConvert.INSTANCE.convertAccountDomain(zhxAccountMapper.findOne(condition));
    }

    @Override
    public AccountDO findAccountByAccountId(String uid, String accountType) {
        Condition<AccountPo> condition = new Condition<>(AccountPo.class);
        condition.and()
                .andEqual(AccountPo::getUid, uid)
                .andEqual(AccountPo::getAccountType, accountType);
        return AccountConvert.INSTANCE.convertAccountDomain(zhxAccountMapper.findOne(condition));
    }

    @Override
    public List<AccountDO> findAccountList(String uid, String customerNo) {
        Condition<AccountPo> condition = new Condition<>(AccountPo.class);
        condition.and()
                .andEqual(AccountPo::getUid, uid)
                .andEqual(AccountPo::getCustomerNo, customerNo);
        return AccountConvert.INSTANCE.convertAccountDomain(zhxAccountMapper.findAllByCondition(condition));
    }

    @Override
    public void deleteAccount(AccountDO accountDO) {
        Condition<AccountPo> condition = new Condition<>(AccountPo.class);
        condition.and()
                .andEqual(AccountPo::getUid, accountDO.getUid())
                .andEqual(AccountPo::getId, accountDO.getId());
        zhxAccountMapper.delete(condition);

    }


    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }
}
