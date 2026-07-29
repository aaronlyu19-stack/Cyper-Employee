package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.common.repository.BaseRepository;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsLoanExtEntity;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author wangtaotao
 */
@Repository
public interface LoanExtRepository extends BaseRepository<ClsLoanExtEntity, Long> {

    /**
     * 根据订单号查询借据扩展
     *
     * @param uid    用户id
     * @param billNo 订单号
     * @return 借据扩展
     */
    ClsLoanExtEntity findByUidAndBillNo(String uid, String billNo);

    /**
     * 根据订单号查询借据扩展
     *
     * @param uid
     * @param billNoList
     * @return
     */
    List<ClsLoanExtEntity> findAllByUidAndBillNoIn(String uid, List<String> billNoList);
}