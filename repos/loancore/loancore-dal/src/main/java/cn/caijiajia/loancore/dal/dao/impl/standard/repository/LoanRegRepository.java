package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.common.repository.BaseRepository;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsLoanRegEntity;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author wangtaotao
 */
@Repository
public interface LoanRegRepository extends BaseRepository<ClsLoanRegEntity, Long> {

    /**
     * 根据外部业务订单ID查找贷款记录
     *
     * @param uid          用户id
     * @param exBizOrderId 外部业务订单ID
     * @return ClsLoanRegEntity
     */
    ClsLoanRegEntity findByUidAndExBizOrderId(String uid, String exBizOrderId);

    /**
     * 根据用户ID、账单号、贷款动作查找贷款记录
     *
     * @param uid
     * @param billNo
     * @param loanAction
     * @return
     */
    ClsLoanRegEntity findByUidAndBillNoAndLoanAction(String uid, String billNo, String loanAction);

    /**
     * 根据用户ID、账单号列表、外部业务订单ID列表查找贷款记录
     * @param uid
     * @param billNoList
     * @param exBizOrderIdList
     * @return
     */
    List<ClsLoanRegEntity> findAllByUidAndBillNoInAndExBizOrderIdInOrderByIdDesc(String uid, List<String> billNoList, List<String> exBizOrderIdList);
}