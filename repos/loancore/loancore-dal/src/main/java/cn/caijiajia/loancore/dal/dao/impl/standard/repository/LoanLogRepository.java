package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.common.repository.BaseRepository;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsLoanLogEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * @author wangtaotao
 */
@Repository
public interface LoanLogRepository extends BaseRepository<ClsLoanLogEntity, Long> {

    @Query("select t from ClsLoanLogEntity t where t.uid =?1 and t.billNo =?2")
    ClsLoanLogEntity findByBillNo(String uid, String billNo);

    @Query("select t from ClsLoanLogEntity t where t.uid =?1 and t.billNo =?2 AND t.adjustId=?3")
    ClsLoanLogEntity findByBillNoAndAdjustId(String uid, String billNo,String adjustId);

}