package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.dao.impl.standard.entity.CfgLoanLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface CfgLoanLogRepository extends JpaRepository<CfgLoanLogEntity, Long> {


}