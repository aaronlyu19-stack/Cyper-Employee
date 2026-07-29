package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.common.repository.BaseRepository;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsSubLoanEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 子借据数据库操作接口
 * @author zfl
 * @date 2025/5/13 17:31
 */
@Repository
public interface SubLoanRepository extends BaseRepository<ClsSubLoanEntity, Long> {
    /**
     * 根据主单编号查询
     *
     * @param uid 用户编号
     * @param mainBillNo 主订单号
     * @return 子借据信息
     */
    @Query("select t from ClsSubLoanEntity t where t.uid =?1 and t.mainBillNo =?2")
    List<ClsSubLoanEntity> findByMainBillNo(String uid, String mainBillNo);

    /**
     * 根据主单编号查询
     *
     * @param uid 用户编号
     * @param mainBillNos 主订单号
     * @return 子借据信息
     */
    @Query("select t from ClsSubLoanEntity t where t.uid =?1 and t.mainBillNo in ?2")
    List<ClsSubLoanEntity> findByMainBillNos(String uid, List<String> mainBillNos);

    /**
     * 根据子借据号查询
     *
     * @param uid 用户编号
     * @param subBillNos 子订单号
     * @return 子借据信息
     */
    @Query("select t from ClsSubLoanEntity t where t.uid =?1 and t.subBillNo in ?2")
    List<ClsSubLoanEntity> findBySubBillNos(String uid, List<String> subBillNos);

    /**
     * 根据子单编号查询
     *
     * @param uid 用户编号
     * @param subBillNo 子订单号
     * @return 子借据信息
     */
    @Query("select t from ClsSubLoanEntity t where t.uid =?1 and t.subBillNo =?2")
    ClsSubLoanEntity findBySubBillNo(String uid, String subBillNo);
    
}
