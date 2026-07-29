package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.common.repository.BaseRepository;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsLoanEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author wangtaotao
 */
@Repository
public interface LoanRepository extends BaseRepository<ClsLoanEntity, Long> {

    /**
     * 根据订单号查找借据
     *
     * @param uid    用户id
     * @param billNo 借据号
     * @return 借据
     */
    @Query("select t from ClsLoanEntity t where t.uid =?1 and t.billNo =?2")
    ClsLoanEntity findByBillNo(String uid, String billNo);

    /**
     * 根据id查找借据
     *
     * @param uid 用户id
     * @param id  id
     * @return 借据
     */
    @Query("select t from ClsLoanEntity t where t.uid =?1 and t.id =?2")
    ClsLoanEntity findById(String uid, Long id);


    /**
     * 根据用户ID和主键ID删除数据
     *
     * @param uid
     * @param billNo
     * @return
     */
    int deleteByUidAndBillNo(String uid, String billNo);

    /**
     * 根据用户ID删除数据
     *
     * @param uid
     * @return
     */
    int deleteByUid(String uid);

    /**
     * 根据信贷账户号和状态查找借据
     *
     * @param uid
     * @param loanAcctNo
     * @param loanStatusList
     * @return
     */
    @Query("select t from ClsLoanEntity t where t.uid =?1 and t.loanAcctNo =?2 and t.loanStatus in ?3")
    List<ClsLoanEntity> findByLoanAcctNoAndStatus(String uid, String loanAcctNo, List<String> loanStatusList);

    /**
     * 根据订单号列表查找借据
     *
     * @param uid
     * @param billNoList
     * @return
     */
    @Query("select t from ClsLoanEntity t where t.uid =?1 and t.billNo in ?2")
    List<ClsLoanEntity> findByBillNos(String uid, List<String> billNoList);

    /**
     * 根据外部订单号查找借据
     *
     * @param uid          用户id
     * @param exBizOrderId 外部业务流水号
     * @return ClsLoanEntity
     */
    @Query("select t from ClsLoanEntity t where t.uid =?1 and t.exBizOrderId = ?2")
    ClsLoanEntity findLoanByUidAndExtBizOrderId(String uid, String exBizOrderId);

    /**
     * 根据外部订单号查找借据
     *
     * @param uid        用户id
     * @param loanAcctNo 账户号
     * @return ClsLoanEntity
     */
    @Query("select t from ClsLoanEntity t where t.uid =?1 and t.loanAcctNo = ?2")
    List<ClsLoanEntity> findLoanByUidAndLoanAcctNo(String uid, String loanAcctNo);


//    Page<ClsLoanEntity> findByUid(String uid, Pageable pageable);

}