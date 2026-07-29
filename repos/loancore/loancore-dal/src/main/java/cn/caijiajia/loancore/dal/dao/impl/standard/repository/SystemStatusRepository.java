package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.dao.impl.standard.entity.KbSystemStatusEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;


@Repository
public interface SystemStatusRepository extends JpaRepository<KbSystemStatusEntity, Long> {

    @Query("select t from KbSystemStatusEntity t where t.org =?1")
    KbSystemStatusEntity findByOrg(String org);
}