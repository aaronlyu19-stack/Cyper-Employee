package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.common.repository.BaseRepository;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsSubTermEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 子分期数据库操作接口
 * @author zfl
 * @date 2025/5/13 18:11
 */
@Repository
public interface SubTermRepository extends BaseRepository<ClsSubTermEntity, Long> {

    /**
     * 根据主单号查询子借据列表
     * @param uid 用户uid
     * @param mainBillNo 主借据号
     * @return 子借据列表
     */
    @Query("select t from ClsSubTermEntity t where t.uid =?1 and t.mainBillNo =?2")
    List<ClsSubTermEntity> findSubTermListByMainBillNo(String uid, String mainBillNo);

    /**
     * 根据子借据号查询子借据列表
     * @param uid 用户uid
     * @param subBillNo 子借据号
     * @return 子借据列表
     */
    @Query("select t from ClsSubTermEntity t where t.uid =?1 and t.subBillNo =?2")
    List<ClsSubTermEntity> findSubTermListBySubBillNo(String uid, String subBillNo);

    /**
     * 根据主借据号列表查询子借据列表
     * @param uid 用户uid
     * @param mainBillNoList 主借据列表
     * @return 子借据列表
     */
    @Query("select t from ClsSubTermEntity t where t.uid =?1 and t.mainBillNo in?2")
    List<ClsSubTermEntity> findSubTermListByMainBillNos(String uid, List<String> mainBillNoList);

    /**
     * 根据子借据号列表查询子借据列表
     * @param uid 用户uid
     * @param subBillNoList 子借据列表
     * @return 子借据列表
     */
    @Query("select t from ClsSubTermEntity t where t.uid =?1 and t.subBillNo in?2")
    List<ClsSubTermEntity> findSubTermListBySubBillNos(String uid, List<String> subBillNoList);

    /**
     * 根据子借据号查询子借据列表
     * @param uid 用户uid
     * @param termId 子借据号
     * @return 子借据列表
     */
    @Query("select t from ClsSubTermEntity t where t.uid =?1 and t.termId =?2")
    ClsSubTermEntity findSubTermListByTermId(String uid, String termId);

    /**
     * 根据子借据号列表查询子借据列表
     * @param uid 用户uid
     * @param termIdList 子借据列表
     * @return 子借据列表
     */
    @Query("select t from ClsSubTermEntity t where t.uid =?1 and t.termId in?2")
    List<ClsSubTermEntity> findSubTermListByTermIdList(String uid, List<String> termIdList);


}
