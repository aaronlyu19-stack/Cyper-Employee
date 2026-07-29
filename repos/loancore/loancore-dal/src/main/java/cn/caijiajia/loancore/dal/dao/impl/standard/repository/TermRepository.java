package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.common.repository.BaseRepository;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsTermEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author wangtaotao
 */
@Repository
public interface TermRepository extends BaseRepository<ClsTermEntity, Long> {

    /**
     * 根据billNo查询
     *
     * @param uid
     * @param billNo
     * @return
     */
    @Query("select t from ClsTermEntity t where t.uid =?1 and t.billNo =?2")
    List<ClsTermEntity> findAllByBillNo(String uid, String billNo);

    /**
     * 根据termId查询
     *
     * @param uid
     * @param termId
     * @return
     */
    @Query("select t from ClsTermEntity t where t.uid =?1 and t.termId =?2")
    ClsTermEntity findByTermId(String uid, String termId);

    /**
     * 根据用户ID和主键ID删除数据
     * @param uid
     * @param billNo
     * @return
     */
    int deleteByUidAndBillNo(String uid,String billNo);

    /**
     * 根据billNoList查询
     *
     * @param uid
     * @param billNoList
     * @return
     */
    @Query("select t from ClsTermEntity t where t.uid =?1 and t.billNo in ?2")
    List<ClsTermEntity> findAllByBillNo(String uid, List<String> billNoList);

    /**
     * 根据billNoList和termIdList查询
     *
     * @param uid
     * @param billNoList
     * @param termIdList
     * @return
     */
    @Query("select t from ClsTermEntity t where t.uid =?1 and t.billNo in ?2 and t.termId in ?3")
    List<ClsTermEntity> findAllByBillNoAndTermId(String uid, List<String> billNoList, List<String> termIdList);


    /**
     * 根据uid和acctNo查询
     *
     * @param uid           用户id
     * @param loanAccountNo 账户号
     * @return
     */
    @Query("select t from ClsTermEntity t where t.uid =?1 and t.loanAcctNo in ?2")
    List<ClsTermEntity> findTermListByAcct(String uid, String loanAccountNo);
}