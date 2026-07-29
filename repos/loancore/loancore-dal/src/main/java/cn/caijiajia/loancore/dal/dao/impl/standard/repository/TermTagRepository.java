package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.common.repository.BaseRepository;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsTermTagEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author wangtaotao
 */
@Repository
public interface TermTagRepository extends BaseRepository<ClsTermTagEntity, Long> {

    /**
     * 根据uid和billNo查询
     *
     * @param uid
     * @param billNo
     * @return
     */
    List<ClsTermTagEntity> findAllByUidAndBillNo(String uid, String billNo);

    /**
     * 根据uid和billNoList查询
     *
     * @param uid
     * @param billNoList
     * @return
     */
    List<ClsTermTagEntity> findAllByUidAndBillNoIn(String uid, List<String> billNoList);

    /**
     * 根据uid和termId查询
     *
     * @param uid
     * @param termId
     * @return
     */
    ClsTermTagEntity findByUidAndTermId(String uid, String termId);

    /**
     * 根据uid和termId查询
     *
     * @param uid 用户uid
     * @param termIds 分期id
     * @return 分期tag
     */
    @Query("select t from ClsTermTagEntity t where t.uid =?1 and t.termId in ?2")
    List<ClsTermTagEntity> findByUidAndTermIds(String uid, List<String> termIds);
}