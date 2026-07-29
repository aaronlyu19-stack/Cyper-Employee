package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.common.repository.BaseRepository;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.CfgParameterEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.CfgParameterLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CfgParameterLogRepository extends JpaRepository<CfgParameterLogEntity, Long> {


}