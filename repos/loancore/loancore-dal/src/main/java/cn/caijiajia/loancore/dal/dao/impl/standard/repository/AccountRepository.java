package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.common.repository.BaseRepository;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.AccountEntity;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface AccountRepository extends BaseRepository<AccountEntity, Long> {

    AccountEntity findByUidAndAccountNo(String uid, String loanAcctNo);

    AccountEntity findByUidAndAccountId(String uid, String accountId);

    List<AccountEntity> findByUidAndCustomerNo(String uid, String customerNo);
}