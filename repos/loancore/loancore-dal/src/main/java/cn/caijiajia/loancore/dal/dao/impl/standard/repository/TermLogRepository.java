package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.common.repository.BaseRepository;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsTermLogEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author wangtaotao
 */
@Repository
public interface TermLogRepository extends BaseRepository<ClsTermLogEntity, Long> {

    @Query("select t from ClsTermLogEntity t where t.uid =?1 and t.billNo =?2")
    List<ClsTermLogEntity> findByBillNo(String uid, String billNo);

    @Query("select t from ClsTermLogEntity t where t.uid =?1 and t.termId =?2")
    ClsTermLogEntity findByTermId(String uid, String termId);

    @Query("select t from ClsTermLogEntity t where t.uid =?1 and t.adjustType =?2 and t.adjustId in ?3")
    List<ClsTermLogEntity> findTermLogList(String uid, String adjustType, List<String> adjustId);

    @Query("select t from ClsTermLogEntity t where t.uid =?1 and t.logUnionId =?2")
    List<ClsTermLogEntity> findByLoanUnionId(String uid, String logUnionId);
}