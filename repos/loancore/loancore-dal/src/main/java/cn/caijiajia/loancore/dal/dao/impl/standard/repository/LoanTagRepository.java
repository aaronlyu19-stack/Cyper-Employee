package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.common.repository.BaseRepository;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsLoanTagEntity;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author wangtaotao
 */
@Repository
public interface LoanTagRepository extends BaseRepository<ClsLoanTagEntity, Long> {

    /**
     * 根据uid和billNo查询借据标签
     * @param uid
     * @param billNo
     * @return
     */
    ClsLoanTagEntity findByUidAndBillNo(String uid, String billNo);

    /**
     * 根据uid和billNoList查询借据标签
     * @param uid
     * @param billNoList
     * @return
     */
    List<ClsLoanTagEntity> findAllByUidAndBillNoIn(String uid, List<String> billNoList);
}