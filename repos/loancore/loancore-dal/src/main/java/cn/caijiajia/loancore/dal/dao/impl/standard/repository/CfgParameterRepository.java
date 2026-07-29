package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.dao.impl.standard.entity.CfgParameterEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CfgParameterRepository extends JpaRepository<CfgParameterEntity, Long> {

  Optional<CfgParameterEntity> findByParameterNo(String parameterNo);
}