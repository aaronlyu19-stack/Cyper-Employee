package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.common.repository.BaseRepository;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.CfgChangeRecordEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.CfgProductEntity;
import org.checkerframework.checker.nullness.Opt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import javax.swing.text.html.Option;
import java.util.Optional;

@Repository
public interface CfgChangeRecordRepository extends JpaRepository<CfgChangeRecordEntity, Long> {
  Optional<CfgChangeRecordEntity> findByChangeNo(String changeNo);
}