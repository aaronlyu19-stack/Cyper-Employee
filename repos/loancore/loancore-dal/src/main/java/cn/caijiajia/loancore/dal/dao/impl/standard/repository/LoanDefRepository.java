package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.common.repository.BaseRepository;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsLoanDefEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author wangtaotao
 */
@Repository
public interface LoanDefRepository extends BaseRepository<ClsLoanDefEntity, Long> {

    @Query("select t from ClsLoanDefEntity t where t.uid =?1 and t.loanRegId =?2")
    ClsLoanDefEntity findByLoanRegId(String uid, String loanRegId);

    /**
     * 查询借据定义列表
     * @param uid
     * @param billNoList
     * @param loanRegIdList
     * @return
     */
    List<ClsLoanDefEntity> findAllByUidAndBillNoInAndLoanRegIdIn(String uid, List<String> billNoList, List<String> loanRegIdList);
}