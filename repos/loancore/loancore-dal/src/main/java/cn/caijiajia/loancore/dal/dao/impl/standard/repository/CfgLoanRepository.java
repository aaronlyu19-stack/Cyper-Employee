package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.dao.impl.standard.entity.CfgLoanEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface CfgLoanRepository extends JpaRepository<CfgLoanEntity, Long> {

  Optional<CfgLoanEntity> findByProductCodeAndAssetIdAndChannel(String productCode,
                                                                String assetId,
                                                                String channel);
}