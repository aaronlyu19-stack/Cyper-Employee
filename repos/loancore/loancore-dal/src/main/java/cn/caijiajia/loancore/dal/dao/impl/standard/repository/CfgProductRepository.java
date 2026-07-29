package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.common.repository.BaseRepository;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.CfgParameterEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.CfgProductEntity;
import org.checkerframework.checker.nullness.Opt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CfgProductRepository extends JpaRepository<CfgProductEntity, Long> {

  Optional<CfgProductEntity> findByProductCode(String productCode);
}