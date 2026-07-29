package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.dao.impl.standard.entity.LoanCodeConfigEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface LoanCodeConfigRepository extends JpaRepository<LoanCodeConfigEntity, Long> {

    List<LoanCodeConfigEntity> findByBizVersion(int bizVersion);
}