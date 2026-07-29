
package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.common.repository.BaseRepository;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsLedgerSeqEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author wangtaotao
 */
@Repository
public interface LedgerSeqRepository extends BaseRepository<ClsLedgerSeqEntity, Long> {


    /**
     * 根据uid和billNo查询
     *
     * @param uid    用户id
     * @param billNo 订单号
     * @return 台账序列
     */
    ClsLedgerSeqEntity findByUidAndBillNo(String uid, String billNo);

    @Query("select t from ClsLedgerSeqEntity t where t.uid =?1 and t.billNo in ?2")
    List<ClsLedgerSeqEntity> findByUidAndBillNos(String uid, List<String> billNos);

}