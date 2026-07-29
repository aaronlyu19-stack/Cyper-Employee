package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.dao.impl.standard.entity.AccountConfigEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface AccountConfigRepository extends JpaRepository<AccountConfigEntity, Long> {

    AccountConfigEntity findByAccountId(String accountId);

}